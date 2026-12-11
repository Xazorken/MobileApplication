package com.tokobangunan.buildcraft.domain.ar

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Salinan gambar CPU kamera ARCore (YUV 4:2:0): bidang Y penuh, U/V setengah resolusi dengan
 * pixelStride 1 (planar) atau 2 (semi-planar). Disalin di thread frame, dibaca di thread pekerja.
 */
class CameraYuv(
    val width: Int,
    val height: Int,
    val y: ByteArray,
    val yRowStride: Int,
    val u: ByteArray,
    val v: ByteArray,
    val uvRowStride: Int,
    val uvPixelStride: Int,
)

/**
 * Bidang dinding untuk membatasi cat setinggi dinding (hanya dinding ARCore, yang bidangnya akurat).
 * Semua dalam koordinat dunia; kamera = pose kamera ARCore (sensor) saat gambar diambil.
 */
class WallBand(
    /** Titik pada bidang dinding & normal horizontalnya. */
    val px: Float, val py: Float, val pz: Float,
    val nx: Float, val nz: Float,
    /** Rentang tinggi dunia yang boleh dicat (lantai − margin … tinggi dinding + margin). */
    val yMin: Float, val yMax: Float,
)

/** Kamera saat gambar diambil: kamera→dunia (matriks kolom 4×4 ARCore) + intrinsik gambar CPU (piksel). */
class CameraModel(val cameraToWorld: FloatArray, val fx: Float, val fy: Float, val cx: Float, val cy: Float)

/**
 * Permintaan cat untuk satu dinding pada satu frame.
 * @param seeds titik benih dalam piksel gambar CPU (x0, y0, x1, y1, …); benih pertama = titik ketuk.
 * @param paintArgb warna cat (sRGB).
 */
class WallPaintRequest(
    val seeds: FloatArray,
    val paintArgb: Int,
    val band: WallBand?,
)

/** Hasil per dinding. */
enum class WallPaintStatus { OK, FAIL, OUT_OF_VIEW }

/**
 * Warna asli dinding (bukan warna cat) yang diikuti dari frame ke frame: dasar pencarian tepi
 * dinding dan terang rata-rata untuk bayangan cat. Dimiliki pemanggil, satu per dinding.
 */
class WallTrack {
    var hasReference = false
    var refY = 0f
    var refU = 0f
    var refV = 0f
    /** Tekstur dinding asli (energi frekuensi tinggi luma). */
    var refTexture = 0f
    /** Terang median dinding (luma 0–255), dihaluskan antar-frame agar warna cat tidak berkedip. */
    var shadeY = 0f
}

/**
 * "Cat realistis" seperti aplikasi visualizer cat: dinding dicari langsung di gambar kamera, bukan
 * dari bidang ARCore. Dari titik ketuk, area diisi ke piksel tetangga selama warnanya menyambung dan
 * tidak melewati tepi (sudut ruangan, kusen, plafon, perabot, bingkai foto). Warna cat lalu diberi
 * terang-gelap asli dinding (bayangan, cahaya jendela, tekstur), dan tepi area dihaluskan per piksel
 * mengikuti warna asli agar cat berhenti tepat di garis benda.
 *
 * Pipa: [prepare] (gambar kerja ½ resolusi, blur, gradien) → [segment] (isi area per dinding) →
 * [render] (ARGB resolusi keluaran). Buffer dipakai ulang; satu instance untuk satu thread pekerja.
 */
class WallPaintEngine(private val params: Params = Params()) {

    /** Ambang dalam satuan luma/kroma 0–255 pada gambar kerja yang sudah diblur. */
    class Params(
        /** Gradien Sobel maksimum yang boleh dilewati (tepi). */
        val edgeMax: Float = 7f,
        /** Selisih luma antar tetangga maksimum. */
        val stepMax: Float = 3f,
        /** Selisih kroma (|ΔU| + |ΔV|) antar tetangga maksimum. */
        val chromaStepMax: Float = 2.5f,
        /** Rentang terang terhadap warna asli dinding (bayangan & cahaya). */
        val lumaRatioMin: Float = 0.5f,
        val lumaRatioMax: Float = 1.8f,
        /** Selisih kroma maksimum terhadap warna asli dinding. */
        val chromaMax: Float = 14f,
        /** Lubang kecil (derau) di dalam area yang ditutup, piksel kerja. */
        val holeMaxPx: Int = 24,
        /** Area lebih kecil dari ini dianggap gagal (benih di benda kecil). */
        val minRegionPx: Int = 80,
        /** Ambang longgar untuk piksel yang frame sebelumnya sudah dicat (stabil, tidak berkedip). */
        val hysteresis: Float = 1.3f,
        /** Radius pencarian benih pengganti bila benih jatuh di tepi/benda (piksel kerja). */
        val seedSearchPx: Int = 6,
        /**
         * Tekstur maksimum = tekstur dinding × [textureRatio] + [textureFloor]. Kain sofa, kayu, daun jauh
         * lebih bertekstur daripada dinding cat, jadi cat tidak merambat ke sana walau warnanya mirip.
         * Derau kamera menaikkan tekstur dinding & benda bersamaan, jadi batasnya bertambah, bukan berlipat.
         */
        val textureFloor: Float = 1.6f,
        val textureRatio: Float = 1.4f,
        /** Langkah perluasan area sampai tepi benda yang sebenarnya (gradien hasil blur melebar ±2 piksel). */
        val snapPasses: Int = 3,
        /** Selisih luma tanpa blur maksimum saat perluasan ke tepi. */
        val snapStep: Float = 9f,
    )

    var outWidth = 0
        private set
    var outHeight = 0
        private set
    var workWidth = 0
        private set
    var workHeight = 0
        private set
    /** Piksel gambar CPU per piksel keluaran (1 untuk 640×480). */
    var outScale = 1
        private set

    private var lumaOut = ByteArray(0)
    private var yw = FloatArray(0)
    /** Luma kerja sebelum blur (rata-rata warna di tepi area tetap tajam). */
    private var yRaw = FloatArray(0)
    private var uw = FloatArray(0)
    private var vw = FloatArray(0)
    private var uRaw = FloatArray(0)
    private var vRaw = FloatArray(0)
    private var grad = FloatArray(0)
    /** Energi frekuensi tinggi luma (tekstur permukaan). */
    private var texture = FloatArray(0)
    private var tmp = FloatArray(0)
    private var labels = ByteArray(0)
    private var prevLabels = ByteArray(0)
    private var queue = IntArray(0)
    private var visited = ByteArray(0)
    private var bandLabel = ByteArray(0)
    /** Piksel kerja yang tidak boleh dicat (perabot virtual di depan dinding). */
    private var blocked = ByteArray(0)
    private var hasBlocked = false
    private var inside = FloatArray(0)
    private var outside = FloatArray(0)
    private var camera: CameraModel? = null

    /** Label → indeks permintaan (label = indeks + 1). */
    private var lastRequests: List<WallPaintRequest> = emptyList()

    // ---------------------------------------------------------------------------------------------
    // 1. Gambar kerja
    // ---------------------------------------------------------------------------------------------

    /** Salin & siapkan gambar: luma keluaran, lalu gambar kerja ½ resolusi keluaran (blur + gradien). */
    fun prepare(image: CameraYuv, camera: CameraModel?) {
        this.camera = camera
        if (hasBlocked) {
            java.util.Arrays.fill(blocked, 0)
            hasBlocked = false
        }
        val s = max(1, (image.width + MAX_OUT_WIDTH - 1) / MAX_OUT_WIDTH)
        outScale = s
        val ow = image.width / s
        val oh = image.height / s
        val ww = ow / 2
        val wh = oh / 2
        if (ow != outWidth || oh != outHeight) {
            outWidth = ow
            outHeight = oh
            workWidth = ww
            workHeight = wh
            lumaOut = ByteArray(ow * oh)
            val n = ww * wh
            yw = FloatArray(n); yRaw = FloatArray(n); uw = FloatArray(n); vw = FloatArray(n)
            uRaw = FloatArray(n); vRaw = FloatArray(n)
            grad = FloatArray(n); texture = FloatArray(n); tmp = FloatArray(n)
            labels = ByteArray(n); prevLabels = ByteArray(n)
            queue = IntArray(n); visited = ByteArray(n)
            bandLabel = ByteArray(n)
            blocked = ByteArray(n)
            inside = FloatArray(n * 3); outside = FloatArray(n * 3)
        }
        // Luma keluaran (rata-rata blok s×s).
        val y = image.y
        val rs = image.yRowStride
        if (s == 1) {
            for (row in 0 until oh) System.arraycopy(y, row * rs, lumaOut, row * ow, ow)
        } else {
            val area = s * s
            for (oy in 0 until oh) for (ox in 0 until ow) {
                var sum = 0
                for (dy in 0 until s) {
                    val base = (oy * s + dy) * rs + ox * s
                    for (dx in 0 until s) sum += y[base + dx].toInt() and 0xFF
                }
                lumaOut[oy * ow + ox] = (sum / area).toByte()
            }
        }
        // Gambar kerja: luma 2×2 dari luma keluaran, U/V dari bidang kroma di pusat piksel kerja.
        val uvScale = s // 1 piksel kerja = 2s piksel CPU = s piksel kroma
        for (wy in 0 until wh) {
            val o0 = (2 * wy) * ow
            val o1 = o0 + ow
            val cyUv = min(wy * uvScale + uvScale / 2, image.height / 2 - 1)
            for (wx in 0 until ww) {
                val i = wy * ww + wx
                val a = lumaOut[o0 + 2 * wx].toInt() and 0xFF
                val b = lumaOut[o0 + 2 * wx + 1].toInt() and 0xFF
                val c = lumaOut[o1 + 2 * wx].toInt() and 0xFF
                val d = lumaOut[o1 + 2 * wx + 1].toInt() and 0xFF
                yw[i] = (a + b + c + d) * 0.25f
                yRaw[i] = yw[i]
                val cxUv = min(wx * uvScale + uvScale / 2, image.width / 2 - 1)
                val k = cyUv * image.uvRowStride + cxUv * image.uvPixelStride
                val u = (image.u[k].toInt() and 0xFF).toFloat()
                val v = (image.v[k].toInt() and 0xFF).toFloat()
                uRaw[i] = u; vRaw[i] = v
                uw[i] = u; vw[i] = v
            }
        }
        // Blur kotak 3×3 dua kali (≈ Gauss) meredam derau sensor sebelum mencari tepi.
        repeat(2) {
            boxBlur(yw); boxBlur(uw); boxBlur(vw)
        }
        computeGradient()
        // Tekstur: |luma − luma blur|, lalu dirata-rata (blur dua kali).
        val n = ww * wh
        for (i in 0 until n) texture[i] = abs(yRaw[i] - yw[i])
        repeat(2) { boxBlur(texture) }
    }

    private fun boxBlur(ch: FloatArray) {
        val w = workWidth
        val h = workHeight
        // Horizontal → tmp
        for (y in 0 until h) {
            val r = y * w
            for (x in 0 until w) {
                val l = ch[r + max(0, x - 1)]
                val c = ch[r + x]
                val rr = ch[r + min(w - 1, x + 1)]
                tmp[r + x] = (l + c + rr) * (1f / 3f)
            }
        }
        // Vertikal → ch
        for (y in 0 until h) {
            val up = max(0, y - 1) * w
            val r = y * w
            val dn = min(h - 1, y + 1) * w
            for (x in 0 until w) ch[r + x] = (tmp[up + x] + tmp[r + x] + tmp[dn + x]) * (1f / 3f)
        }
    }

    /** Gradien Sobel luma + gradien kroma (dalam satuan luma). */
    private fun computeGradient() {
        val w = workWidth
        val h = workHeight
        for (y in 0 until h) {
            val ym = max(0, y - 1) * w
            val y0 = y * w
            val yp = min(h - 1, y + 1) * w
            for (x in 0 until w) {
                val xm = max(0, x - 1)
                val xp = min(w - 1, x + 1)
                val gx = (yw[ym + xp] + 2f * yw[y0 + xp] + yw[yp + xp]) - (yw[ym + xm] + 2f * yw[y0 + xm] + yw[yp + xm])
                val gy = (yw[yp + xm] + 2f * yw[yp + x] + yw[yp + xp]) - (yw[ym + xm] + 2f * yw[ym + x] + yw[ym + xp])
                val gc = abs(uw[y0 + xp] - uw[y0 + xm]) + abs(uw[yp + x] - uw[ym + x]) +
                    abs(vw[y0 + xp] - vw[y0 + xm]) + abs(vw[yp + x] - vw[ym + x])
                grad[y0 + x] = (abs(gx) + abs(gy)) * 0.125f + gc * 0.5f
            }
        }
    }

    // ---------------------------------------------------------------------------------------------
    // 2. Isi area dinding
    // ---------------------------------------------------------------------------------------------

    /**
     * Area yang tidak boleh dicat pada frame ini: poligon cembung dalam piksel gambar CPU (x0, y0, x1, y1, …),
     * mis. siluet kotak perabot virtual yang berdiri di depan dinding. Panggil setelah [prepare].
     */
    fun setBlockedPolygons(polygons: List<FloatArray>) {
        java.util.Arrays.fill(blocked, 0)
        hasBlocked = false
        val toWork = 1f / (2 * outScale)
        for (poly in polygons) {
            val n = poly.size / 2
            if (n < 3) continue
            var minX = Float.MAX_VALUE; var maxX = -Float.MAX_VALUE
            var minY = Float.MAX_VALUE; var maxY = -Float.MAX_VALUE
            val px = FloatArray(n) { poly[2 * it] * toWork }
            val py = FloatArray(n) { poly[2 * it + 1] * toWork }
            for (k in 0 until n) {
                minX = min(minX, px[k]); maxX = max(maxX, px[k])
                minY = min(minY, py[k]); maxY = max(maxY, py[k])
            }
            // Arah lilitan poligon (tanda luas) agar uji "di dalam" berlaku untuk kedua arah.
            var area = 0f
            for (k in 0 until n) {
                val k2 = (k + 1) % n
                area += px[k] * py[k2] - px[k2] * py[k]
            }
            val sign = if (area >= 0f) 1f else -1f
            val x0 = max(0, minX.toInt()); val x1 = min(workWidth - 1, maxX.toInt() + 1)
            val y0 = max(0, minY.toInt()); val y1 = min(workHeight - 1, maxY.toInt() + 1)
            for (y in y0..y1) for (x in x0..x1) {
                val cx = x + 0.5f
                val cy = y + 0.5f
                var inside = true
                for (k in 0 until n) {
                    val k2 = (k + 1) % n
                    val cross = (px[k2] - px[k]) * (cy - py[k]) - (py[k2] - py[k]) * (cx - px[k])
                    if (cross * sign < 0f) {
                        inside = false
                        break
                    }
                }
                if (inside) {
                    blocked[y * workWidth + x] = 1
                    hasBlocked = true
                }
            }
        }
    }

    /**
     * Isi area untuk tiap dinding. [tracks] sejajar [requests]; warna asli dinding diambil dari benih
     * pertama pada frame pertama, lalu mengikuti perubahan eksposur kamera perlahan.
     */
    fun segment(requests: List<WallPaintRequest>, tracks: List<WallTrack>): List<WallPaintStatus> {
        require(requests.size == tracks.size)
        val n = workWidth * workHeight
        System.arraycopy(labels, 0, prevLabels, 0, n)
        java.util.Arrays.fill(labels, 0)
        lastRequests = requests
        val toWork = 1f / (2 * outScale)
        return requests.mapIndexed { index, request ->
            if (index >= MAX_WALLS) return@mapIndexed WallPaintStatus.FAIL
            val label = (index + 1).toByte()
            val track = tracks[index]
            // Benih dalam piksel kerja (yang masih di dalam gambar).
            val seeds = ArrayList<Int>()
            var primaryInView = false
            for (k in 0 until request.seeds.size / 2) {
                val x = (request.seeds[2 * k] * toWork).toInt()
                val y = (request.seeds[2 * k + 1] * toWork).toInt()
                if (x < 1 || y < 1 || x >= workWidth - 1 || y >= workHeight - 1) continue
                if (k == 0) primaryInView = true
                seeds += y * workWidth + x
            }
            if (seeds.isEmpty()) return@mapIndexed WallPaintStatus.OUT_OF_VIEW
            if (!track.hasReference) {
                if (!primaryInView) return@mapIndexed WallPaintStatus.OUT_OF_VIEW
                captureReference(seeds[0], track)
            }
            // Titik ketuk dulu; benih cadangan (sekitar titik ketuk) hanya bila titik ketuk tak terpakai.
            val primary = if (primaryInView) findSeed(seeds[0], track, label) else -1
            val starts = if (primary >= 0) {
                intArrayOf(primary)
            } else {
                seeds.drop(if (primaryInView) 1 else 0).map { findSeed(it, track, label) }.filter { it >= 0 }.toIntArray()
            }
            if (starts.isEmpty()) return@mapIndexed WallPaintStatus.FAIL
            val count = grow(starts, track, label, request.band)
            if (count < params.minRegionPx) {
                clearLabel(label)
                return@mapIndexed WallPaintStatus.FAIL
            }
            fillHoles(label)
            updateTrack(label, track)
            WallPaintStatus.OK
        }
    }

    private fun captureReference(seed: Int, track: WallTrack) {
        val w = workWidth
        val sx = seed % w
        val sy = seed / w
        val ys = ArrayList<Float>()
        val us = ArrayList<Float>()
        val vs = ArrayList<Float>()
        val ts = ArrayList<Float>()
        for (dy in -3..3) for (dx in -3..3) {
            val x = sx + dx
            val y = sy + dy
            if (x < 0 || y < 0 || x >= w || y >= workHeight) continue
            val i = y * w + x
            ys += yw[i]; us += uw[i]; vs += vw[i]; ts += texture[i]
        }
        track.refTexture = ts.sorted()[ts.size / 2]
        track.refY = max(8f, ys.sorted()[ys.size / 2])
        track.refU = us.sorted()[us.size / 2]
        track.refV = vs.sorted()[vs.size / 2]
        track.shadeY = track.refY
        track.hasReference = true
    }

    /** Benih yang cocok dengan warna dinding (bukan tepi, bukan benda), dicari spiral di sekitar [seed]. */
    private fun findSeed(seed: Int, track: WallTrack, label: Byte): Int {
        val w = workWidth
        val sx = seed % w
        val sy = seed / w
        var best = -1
        var bestScore = Float.MAX_VALUE
        val r = params.seedSearchPx
        for (dy in -r..r) for (dx in -r..r) {
            val x = sx + dx
            val y = sy + dy
            if (x < 1 || y < 1 || x >= w - 1 || y >= workHeight - 1) continue
            val i = y * w + x
            if (labels[i].toInt() != 0 || blocked[i].toInt() != 0) continue
            if (grad[i] > params.edgeMax * 0.8f) continue
            val ratio = yw[i] / track.refY
            if (ratio < SEED_RATIO_MIN || ratio > SEED_RATIO_MAX) continue
            val chroma = abs(uw[i] - track.refU) + abs(vw[i] - track.refV)
            if (chroma > params.chromaMax * 0.75f) continue
            if (texture[i] > textureLimit(track)) continue
            val score = (dx * dx + dy * dy) + chroma * 2f + abs(1f - ratio) * 40f
            if (score < bestScore) {
                bestScore = score
                best = i
            }
        }
        return best
    }

    private fun textureLimit(track: WallTrack): Float = track.refTexture * params.textureRatio + params.textureFloor

    private fun grow(starts: IntArray, track: WallTrack, label: Byte, band: WallBand?): Int {
        val w = workWidth
        val h = workHeight
        val p = params
        val bandCheck = band?.let { BandCheck(it) }
        var head = 0
        var tail = 0
        var count = 0
        for (s in starts) {
            if (labels[s].toInt() != 0 || blocked[s].toInt() != 0) continue
            labels[s] = label
            queue[tail++] = s
            count++
        }
        val loRatio = p.lumaRatioMin * track.refY
        val hiRatio = p.lumaRatioMax * track.refY
        val textureMax = textureLimit(track)
        while (head < tail) {
            val i = queue[head++]
            val x = i % w
            val y = i / w
            for (dir in 0 until 4) {
                val j = when (dir) {
                    0 -> if (x > 0) i - 1 else -1
                    1 -> if (x < w - 1) i + 1 else -1
                    2 -> if (y > 0) i - w else -1
                    else -> if (y < h - 1) i + w else -1
                }
                if (j < 0 || labels[j].toInt() != 0 || blocked[j].toInt() != 0) continue
                val relax = if (prevLabels[j] == label) p.hysteresis else 1f
                if (grad[j] > p.edgeMax * relax) continue
                if (abs(yw[j] - yw[i]) > p.stepMax * relax) continue
                if (abs(uw[j] - uw[i]) + abs(vw[j] - vw[i]) > p.chromaStepMax * relax) continue
                val yj = yw[j]
                if (yj < loRatio / relax || yj > hiRatio * relax) continue
                if (abs(uw[j] - track.refU) + abs(vw[j] - track.refV) > p.chromaMax * relax) continue
                if (texture[j] > textureMax * relax) continue
                if (bandCheck != null && !bandCheck.accepts(j % w, j / w)) continue
                labels[j] = label
                queue[tail++] = j
                count++
            }
        }
        return count + snapEdges(label, track, bandCheck)
    }

    /**
     * Blur & Sobel membuat tepi benda "melebar" ±2 piksel, jadi isian berhenti sebelum tepi sebenarnya
     * (garis dinding asli tersisa di sekeliling bingkai/perabot). Area diperluas beberapa langkah
     * memakai warna TANPA blur: berhenti tepat di lompatan warna benda.
     */
    private fun snapEdges(label: Byte, track: WallTrack, bandCheck: BandCheck?): Int {
        val w = workWidth
        val h = workHeight
        val p = params
        val loRatio = p.lumaRatioMin * track.refY
        val hiRatio = p.lumaRatioMax * track.refY
        var added = 0
        repeat(p.snapPasses) {
            var n = 0
            for (y in 0 until h) {
                val r = y * w
                for (x in 0 until w) {
                    val i = r + x
                    if (labels[i].toInt() != 0 || blocked[i].toInt() != 0) continue
                    val j = when {
                        x > 0 && labels[i - 1] == label -> i - 1
                        x < w - 1 && labels[i + 1] == label -> i + 1
                        y > 0 && labels[i - w] == label -> i - w
                        y < h - 1 && labels[i + w] == label -> i + w
                        else -> -1
                    }
                    if (j < 0) continue
                    if (abs(yRaw[i] - yRaw[j]) > p.snapStep) continue
                    val yi = yRaw[i]
                    if (yi < loRatio || yi > hiRatio) continue
                    if (abs(uRaw[i] - track.refU) + abs(vRaw[i] - track.refV) > p.chromaMax) continue
                    if (bandCheck != null && !bandCheck.accepts(x, y)) continue
                    queue[n++] = i
                }
            }
            for (k in 0 until n) labels[queue[k]] = label
            added += n
        }
        return added
    }

    /** Batas tinggi dinding: sinar piksel → titik di bidang dinding → tinggi dunia harus di dalam pita. */
    private inner class BandCheck(private val band: WallBand) {
        private val m = camera?.cameraToWorld
        private val scale = (2 * outScale).toFloat()
        // Normal dinding dalam ruang kamera & jarak bidang dari kamera.
        private val ncx: Float
        private val ncy: Float
        private val ncz: Float
        private val dist: Float

        init {
            val mm = m ?: FloatArray(16)
            ncx = mm[0] * band.nx + mm[2] * band.nz
            ncy = mm[4] * band.nx + mm[6] * band.nz
            ncz = mm[8] * band.nx + mm[10] * band.nz
            dist = (band.px - mm[12]) * band.nx + (band.pz - mm[14]) * band.nz
        }

        fun accepts(wx: Int, wy: Int): Boolean {
            val mm = m ?: return true
            val cam = camera ?: return true
            val u = (wx + 0.5f) * scale
            val v = (wy + 0.5f) * scale
            val rx = (u - cam.cx) / cam.fx
            val ry = -(v - cam.cy) / cam.fy
            val rz = -1f
            val denom = ncx * rx + ncy * ry + ncz * rz
            if (abs(denom) < 1e-4f) return false
            val t = dist / denom
            if (t <= 0.05f || t > BAND_MAX_DEPTH_M) return false
            val worldY = mm[13] + t * (mm[1] * rx + mm[5] * ry + mm[9] * rz)
            return worldY >= band.yMin && worldY <= band.yMax
        }
    }

    private fun clearLabel(label: Byte) {
        for (i in labels.indices) if (labels[i] == label) labels[i] = 0
    }

    /** Lubang kecil (derau, bintik) yang seluruhnya dikelilingi [label] ikut dicat. */
    private fun fillHoles(label: Byte) {
        val w = workWidth
        val h = workHeight
        java.util.Arrays.fill(visited, 0)
        val maxHole = params.holeMaxPx
        val component = IntArray(maxHole + 1)
        for (start in labels.indices) {
            if (labels[start].toInt() != 0 || visited[start].toInt() != 0) continue
            var head = 0
            var tail = 0
            queue[tail++] = start
            visited[start] = 1
            var size = 0
            var enclosed = true
            while (head < tail) {
                val i = queue[head++]
                if (size <= maxHole) component[size] = i
                size++
                val x = i % w
                val y = i / w
                if (x == 0 || y == 0 || x == w - 1 || y == h - 1) enclosed = false
                for (dir in 0 until 4) {
                    val j = when (dir) {
                        0 -> if (x > 0) i - 1 else -1
                        1 -> if (x < w - 1) i + 1 else -1
                        2 -> if (y > 0) i - w else -1
                        else -> if (y < h - 1) i + w else -1
                    }
                    if (j < 0) continue
                    val lj = labels[j]
                    if (lj.toInt() == 0) {
                        if (visited[j].toInt() == 0) {
                            visited[j] = 1
                            queue[tail++] = j
                        }
                    } else if (lj != label) {
                        enclosed = false
                    }
                }
            }
            if (enclosed && size <= maxHole) for (k in 0 until size) labels[component[k]] = label
        }
    }

    /** Warna asli & terang median area → acuan frame berikutnya (mengikuti eksposur kamera). */
    private fun updateTrack(label: Byte, track: WallTrack) {
        val hist = IntArray(256)
        var n = 0
        var su = 0f
        var sv = 0f
        for (i in labels.indices) {
            if (labels[i] != label) continue
            hist[yw[i].toInt().coerceIn(0, 255)]++
            su += uw[i]
            sv += vw[i]
            n++
        }
        if (n == 0) return
        var acc = 0
        var median = 0
        for (b in 0 until 256) {
            acc += hist[b]
            if (acc * 2 >= n) {
                median = b
                break
            }
        }
        val m = max(8f, median.toFloat())
        track.shadeY += (m - track.shadeY) * SHADE_SMOOTHING
        if (n >= REFERENCE_UPDATE_MIN_PX) {
            track.refY += (m - track.refY) * REF_LUMA_RATE
            track.refU += (su / n - track.refU) * REF_CHROMA_RATE
            track.refV += (sv / n - track.refV) * REF_CHROMA_RATE
        }
    }

    /** Label kerja (0 = tidak dicat, k = dinding ke-k). Untuk uji. */
    fun labelAt(wx: Int, wy: Int): Int = labels[wy * workWidth + wx].toInt()

    /** Jumlah piksel kerja berlabel [label]. Untuk uji. */
    fun regionSize(label: Int): Int = labels.count { it.toInt() == label }

    // ---------------------------------------------------------------------------------------------
    // 3. Gambar keluaran
    // ---------------------------------------------------------------------------------------------

    /**
     * ARGB resolusi keluaran ([outWidth] × [outHeight]): warna cat × terang asli, transparan di luar
     * dinding. [opacity] 0–1. [out] minimal outWidth × outHeight.
     */
    fun render(tracks: List<WallTrack>, opacity: Float, out: IntArray) {
        val requests = lastRequests
        val luts = Array(min(requests.size, MAX_WALLS)) { k ->
            shadeLut(requests[k].paintArgb, tracks[k].shadeY)
        }
        computeBand()
        val ow = outWidth
        val oh = outHeight
        val ww = workWidth
        val alphaScale = (opacity.coerceIn(0f, 1f) * 255f)
        for (oy in 0 until oh) {
            val wy = min(oy / 2, workHeight - 1)
            for (ox in 0 until ow) {
                val wx = min(ox / 2, ww - 1)
                val wi = wy * ww + wx
                val oi = oy * ow + ox
                val b = bandLabel[wi].toInt()
                val label: Int
                var alpha: Float
                if (b == 0) {
                    label = labels[wi].toInt()
                    alpha = if (label == 0) 0f else 1f
                } else {
                    // Tepi area: matting dua warna lokal (dalam vs luar) dengan luma tajam resolusi keluaran.
                    label = b
                    val yv = (lumaOut[oi].toInt() and 0xFF).toFloat()
                    val uv = uRaw[wi]
                    val vv = vRaw[wi]
                    val k3 = wi * 3
                    val dIn = abs(yv - inside[k3]) + 2f * (abs(uv - inside[k3 + 1]) + abs(vv - inside[k3 + 2]))
                    val dOut = abs(yv - outside[k3]) + 2f * (abs(uv - outside[k3 + 1]) + abs(vv - outside[k3 + 2]))
                    val a = dOut / (dIn + dOut + 1e-3f)
                    alpha = smoothstep(0.3f, 0.7f, a)
                }
                if (label == 0 || label > luts.size || alpha <= 0.004f || (hasBlocked && blocked[wi].toInt() != 0)) {
                    out[oi] = 0
                    continue
                }
                val rgb = luts[label - 1][lumaOut[oi].toInt() and 0xFF]
                val a8 = (alpha * alphaScale).roundToInt().coerceIn(0, 255)
                out[oi] = (a8 shl 24) or rgb
            }
        }
    }

    /**
     * Pita tepi: piksel kerja ≤ 2 piksel dari batas label. Untuk tiap piksel pita disimpan label
     * dominan, warna rata-rata di dalam label itu, dan di luarnya (jendela 5×5).
     */
    private fun computeBand() {
        val w = workWidth
        val h = workHeight
        java.util.Arrays.fill(bandLabel, 0)
        val counts = IntArray(MAX_WALLS + 1)
        for (y in 0 until h) {
            for (x in 0 until w) {
                val i = y * w + x
                val l0 = labels[i]
                var boundary = false
                loop@ for (dy in -2..2) {
                    val yy = y + dy
                    if (yy < 0 || yy >= h) continue
                    for (dx in -2..2) {
                        val xx = x + dx
                        if (xx < 0 || xx >= w) continue
                        if (labels[yy * w + xx] != l0) {
                            boundary = true
                            break@loop
                        }
                    }
                }
                if (!boundary) continue
                java.util.Arrays.fill(counts, 0)
                for (dy in -2..2) {
                    val yy = y + dy
                    if (yy < 0 || yy >= h) continue
                    for (dx in -2..2) {
                        val xx = x + dx
                        if (xx < 0 || xx >= w) continue
                        val l = labels[yy * w + xx].toInt()
                        if (l in 1..MAX_WALLS) counts[l]++
                    }
                }
                var dominant = 0
                for (l in 1..MAX_WALLS) if (counts[l] > counts[dominant] || (dominant == 0 && counts[l] > 0)) dominant = l
                if (dominant == 0) continue
                var ni = 0; var yi = 0f; var ui = 0f; var vi = 0f
                var no = 0; var yo = 0f; var uo = 0f; var vo = 0f
                for (dy in -2..2) {
                    val yy = y + dy
                    if (yy < 0 || yy >= h) continue
                    for (dx in -2..2) {
                        val xx = x + dx
                        if (xx < 0 || xx >= w) continue
                        val j = yy * w + xx
                        if (labels[j].toInt() == dominant) {
                            ni++; yi += yRaw[j]; ui += uRaw[j]; vi += vRaw[j]
                        } else {
                            no++; yo += yRaw[j]; uo += uRaw[j]; vo += vRaw[j]
                        }
                    }
                }
                if (ni == 0 || no == 0) continue
                bandLabel[i] = dominant.toByte()
                val k3 = i * 3
                inside[k3] = yi / ni; inside[k3 + 1] = ui / ni; inside[k3 + 2] = vi / ni
                outside[k3] = yo / no; outside[k3 + 1] = uo / no; outside[k3 + 2] = vo / no
            }
        }
    }

    companion object {
        /** Lebar keluaran maksimum (gambar CPU yang lebih besar diperkecil dulu). */
        const val MAX_OUT_WIDTH = 720
        const val MAX_WALLS = 8
        private const val SEED_RATIO_MIN = 0.45f
        private const val SEED_RATIO_MAX = 2.0f
        private const val SHADE_SMOOTHING = 0.35f
        private const val REF_LUMA_RATE = 0.15f
        private const val REF_CHROMA_RATE = 0.05f
        private const val REFERENCE_UPDATE_MIN_PX = 400
        private const val BAND_MAX_DEPTH_M = 15f

        private val SRGB_TO_LINEAR = FloatArray(256) { i ->
            val c = i / 255f
            if (c <= 0.04045f) c / 12.92f else ((c + 0.055f) / 1.055f).pow(2.4f)
        }
        private const val LINEAR_STEPS = 4096
        private val LINEAR_TO_SRGB = IntArray(LINEAR_STEPS + 1) { i ->
            val c = i / LINEAR_STEPS.toFloat()
            val s = if (c <= 0.0031308f) c * 12.92f else 1.055f * c.pow(1f / 2.4f) - 0.055f
            (s * 255f).roundToInt().coerceIn(0, 255)
        }

        private fun toSrgb(linear: Float): Int =
            LINEAR_TO_SRGB[(linear.coerceIn(0f, 1f) * LINEAR_STEPS).toInt()]

        /**
         * Tabel luma kamera → warna cat (RGB tanpa alfa). Terang median dinding ([shadeY]) = warna cat
         * persis seperti di kartu warna; bagian lebih gelap/terang mengikuti perbandingan cahaya linear,
         * jadi bayangan, sinar jendela, dan tekstur dinding tetap terlihat.
         */
        fun shadeLut(paintArgb: Int, shadeY: Float): IntArray {
            val pr = SRGB_TO_LINEAR[(paintArgb shr 16) and 0xFF]
            val pg = SRGB_TO_LINEAR[(paintArgb shr 8) and 0xFF]
            val pb = SRGB_TO_LINEAR[paintArgb and 0xFF]
            val refLinear = SRGB_TO_LINEAR[shadeY.roundToInt().coerceIn(1, 255)]
            return IntArray(256) { yv ->
                val ratio = (SRGB_TO_LINEAR[yv] / refLinear).coerceIn(0f, MAX_SHADE_RATIO)
                (toSrgb(pr * ratio) shl 16) or (toSrgb(pg * ratio) shl 8) or toSrgb(pb * ratio)
            }
        }

        private const val MAX_SHADE_RATIO = 3f

        /** Selubung cembung titik 2D (x0, y0, x1, y1, …), berlawanan arah jarum jam (monotone chain). */
        fun convexHull(points: FloatArray): FloatArray {
            val n = points.size / 2
            if (n < 3) return points.copyOf()
            val idx = (0 until n).sortedWith(compareBy({ points[2 * it] }, { points[2 * it + 1] }))
            fun cross(o: Int, a: Int, b: Int): Float =
                (points[2 * a] - points[2 * o]) * (points[2 * b + 1] - points[2 * o + 1]) -
                    (points[2 * a + 1] - points[2 * o + 1]) * (points[2 * b] - points[2 * o])
            val hull = IntArray(2 * n)
            var k = 0
            for (i in idx) {
                while (k >= 2 && cross(hull[k - 2], hull[k - 1], i) <= 0f) k--
                hull[k++] = i
            }
            val lower = k + 1
            for (t in idx.indices.reversed().drop(1)) {
                val i = idx[t]
                while (k >= lower && cross(hull[k - 2], hull[k - 1], i) <= 0f) k--
                hull[k++] = i
            }
            val count = k - 1
            return FloatArray(count * 2) { j -> points[2 * hull[j / 2] + (j % 2)] }
        }

        private fun smoothstep(e0: Float, e1: Float, x: Float): Float {
            val t = ((x - e0) / (e1 - e0)).coerceIn(0f, 1f)
            return t * t * (3f - 2f * t)
        }
    }
}
