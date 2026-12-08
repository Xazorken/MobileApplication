package com.tokobangunan.buildcraft.domain.ar

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Kisi nat lantai asli yang terbaca dari kamera, dalam bidang lantai relatif titik awal (ketukan).
 *
 * Sumbu u = (cos [angleRad], sin [angleRad]) pada koordinat dunia (x, z); sumbu v tegak lurus,
 * v = (−sin, cos). Garis nat berjajar tegak lurus u setiap [periodUM] dan tegak lurus v setiap
 * [periodVM]. [lineUM]/[lineVM]: posisi garis nat terdekat ke titik awal sepanjang u/v, jadi
 * perpotongan nat terdekat = awal + u·lineU + v·lineV.
 */
data class FloorGridReading(
    val angleRad: Float,
    val periodUM: Float,
    val periodVM: Float,
    val lineUM: Float,
    val lineVM: Float,
    val strength: Float,
)

/**
 * Membaca garis nat lantai keramik dari gambar kamera ARCore (tanpa OpenCV, tanpa jaringan).
 *
 * 1. [sampleFloor]: gambar kamera (luma) diproyeksikan ke bidang lantai → citra tampak atas metrik
 *    ([SIZE] × [SIZE] sel, [CELL_M] per sel) memakai pose & intrinsik kamera.
 * 2. [detect]: respons "garis tipis" → sudut yang paling menumpuk saat diproyeksikan ke dua sumbu
 *    tegak lurus (dua keluarga garis nat) → profil per sumbu → periode (autokorelasi) & fase (sisir).
 *
 * Murni Kotlin agar bisa diuji di JVM; dipanggil di Dispatchers.Default.
 */
object FloorGridDetector {

    /** 5 mm per sel × 480 sel = jendela 2,4 m × 2,4 m di sekitar titik ketukan. */
    const val CELL_M = 0.005f
    const val SIZE = 480

    private const val MIN_PERIOD_M = 0.15f
    private const val MAX_PERIOD_M = 1.25f
    /** Korelasi diri minimum agar periode dianggap nyata (0 = acak, 1 = sempurna). */
    private const val MIN_STRENGTH = 0.25f
    /** Sudut terbaik harus jelas lebih menumpuk dari rata-rata semua sudut. */
    private const val MIN_ORIENTATION_CONTRAST = 1.3
    private const val MIN_VALID_FRACTION = 0.12

    /**
     * Citra lantai tampak atas dari gambar kamera. Sel (i, j) = titik dunia
     * (originX + (i − c)·cell, originY, originZ + (j − c)·cell) dengan c = (size − 1)/2.
     * Sel yang di belakang kamera, terlalu jauh, atau di luar gambar bernilai NaN.
     *
     * Konvensi ARCore `Camera.getPose()` + `getImageIntrinsics()`: +X kanan, +Y atas, kamera
     * menghadap −Z, relatif urutan baca gambar. [worldToCamera]: matriks 4×4 kolom-mayor.
     */
    fun sampleFloor(
        luma: ByteArray,
        width: Int,
        height: Int,
        rowStride: Int,
        fx: Float,
        fy: Float,
        cx: Float,
        cy: Float,
        worldToCamera: FloatArray,
        originX: Float,
        originY: Float,
        originZ: Float,
        size: Int = SIZE,
        cellM: Float = CELL_M,
        maxDistanceM: Float = 4.5f,
    ): FloatArray {
        val m = worldToCamera
        val out = FloatArray(size * size) { Float.NaN }
        val c = (size - 1) / 2f
        for (j in 0 until size) {
            val z = originZ + (j - c) * cellM
            for (i in 0 until size) {
                val x = originX + (i - c) * cellM
                val xc = m[0] * x + m[4] * originY + m[8] * z + m[12]
                val yc = m[1] * x + m[5] * originY + m[9] * z + m[13]
                val zc = m[2] * x + m[6] * originY + m[10] * z + m[14]
                val d = -zc
                if (d < 0.15f || d > maxDistanceM) continue
                val u = cx + fx * xc / d
                val v = cy - fy * yc / d
                if (u < 1f || v < 1f || u > width - 2f || v > height - 2f) continue
                out[j * size + i] = bilinearLuma(luma, rowStride, u, v)
            }
        }
        return out
    }

    private fun bilinearLuma(luma: ByteArray, rowStride: Int, u: Float, v: Float): Float {
        val x0 = u.toInt()
        val y0 = v.toInt()
        val fx = u - x0
        val fy = v - y0
        val i = y0 * rowStride + x0
        val a = luma[i].toInt() and 0xFF
        val b = luma[i + 1].toInt() and 0xFF
        val c = luma[i + rowStride].toInt() and 0xFF
        val d = luma[i + rowStride + 1].toInt() and 0xFF
        val top = a + (b - a) * fx
        val bottom = c + (d - c) * fx
        return top + (bottom - top) * fy
    }

    /** Kisi nat dari citra lantai tampak atas [lum] (NaN = tidak terlihat); null bila tidak terbaca. */
    fun detect(lum: FloatArray, size: Int = SIZE, cellM: Float = CELL_M): FloorGridReading? {
        val n = size
        require(lum.size == n * n)
        val valid = lum.count { !it.isNaN() }
        if (valid < n * n * MIN_VALID_FRACTION) return null

        // Respons garis tipis (tak bergantung arah): rata-rata cincin radius 1 cm − titik tengah.
        // Positif = garis lebih gelap dari sekitarnya (nat gelap); negatif = nat terang.
        val raw = lineResponse(lum, n, radius = 0.01f / cellM)
        // Coba kedua polaritas; tepi benda (kaki, kabel) kontrasnya jauh lebih tinggi dari nat, jadi
        // tiap titik kuat diberi bobot sama (dipotong) agar garis panjang lurus yang menang.
        val threshold = noiseThreshold(raw)
        val candidates = listOf(1f, -1f).mapNotNull { sign ->
            val response = clippedResponse(raw, sign, cap = 3f * threshold)
            dominantAngleDeg(response, n, threshold)?.let { Triple(response, it.first, it.second) }
        }
        val (response, angleDeg, _) = candidates.maxByOrNull { it.third } ?: return null
        val angle = Math.toRadians(angleDeg).toFloat()
        val cu = cos(angle)
        val su = sin(angle)

        // Profil rata-rata respons sepanjang u dan v.
        val half = (n - 1) / 2f
        val m = ceil(n * sqrt(2f)).toInt() + 4
        val mid = m / 2
        val sumU = DoubleArray(m)
        val cntU = IntArray(m)
        val sumV = DoubleArray(m)
        val cntV = IntArray(m)
        for (j in 0 until n) {
            for (i in 0 until n) {
                val r = response[j * n + i]
                if (r.isNaN()) continue
                val xi = i - half
                val zj = j - half
                val ku = (xi * cu + zj * su).roundToInt() + mid
                val kv = (-xi * su + zj * cu).roundToInt() + mid
                if (ku in 0 until m) {
                    sumU[ku] += r.toDouble()
                    cntU[ku]++
                }
                if (kv in 0 until m) {
                    sumV[kv] += r.toDouble()
                    cntV[kv]++
                }
            }
        }
        val minLag = (MIN_PERIOD_M / cellM).roundToInt()
        val maxLag = (MAX_PERIOD_M / cellM).roundToInt()
        val axisU = analyseAxis(profile(sumU, cntU), minLag, maxLag)
        val axisV = analyseAxis(profile(sumV, cntV), minLag, maxLag)
        // Dua keluarga garis harus terbaca: satu arah saja terlalu mudah tertukar dengan tepi benda.
        if (axisU == null || axisV == null) return null

        fun nearestLine(axis: AxisResult): Float {
            val k = Math.round((mid - axis.phaseBins) / axis.periodBins).toDouble()
            return ((axis.phaseBins + k * axis.periodBins - mid) * cellM).toFloat()
        }
        return FloorGridReading(
            angleRad = angle,
            periodUM = (axisU.periodBins * cellM).toFloat(),
            periodVM = (axisV.periodBins * cellM).toFloat(),
            lineUM = nearestLine(axisU),
            lineVM = nearestLine(axisV),
            strength = minOf(axisU.strength, axisV.strength),
        )
    }

    /** Rata-rata 8 titik pada cincin [radius] sel dikurangi titik tengah; NaN bila ada yang tak terlihat. */
    internal fun lineResponse(lum: FloatArray, n: Int, radius: Float): FloatArray {
        val d = radius * 0.70710677f
        val ox = floatArrayOf(radius, -radius, 0f, 0f, d, d, -d, -d)
        val oy = floatArrayOf(0f, 0f, radius, -radius, d, -d, d, -d)
        val out = FloatArray(n * n) { Float.NaN }
        for (j in 0 until n) {
            for (i in 0 until n) {
                val c = lum[j * n + i]
                if (c.isNaN()) continue
                var sum = 0f
                var ok = true
                for (k in 0 until 8) {
                    val v = bilinear(lum, n, i + ox[k], j + oy[k])
                    if (v.isNaN()) {
                        ok = false
                        break
                    }
                    sum += v
                }
                if (ok) out[j * n + i] = (sum / 8f - c).coerceIn(-40f, 40f)
            }
        }
        return out
    }

    /**
     * Ambang "garis nyata": 4σ derau, σ dari median |respons| (robust terhadap garis & tepi benda).
     */
    internal fun noiseThreshold(raw: FloatArray): Float {
        val hist = IntArray(401) // 0,1 per bin, 0–40
        var count = 0
        for (r in raw) if (!r.isNaN()) {
            hist[(abs(r) * 10f).toInt().coerceIn(0, 400)]++
            count++
        }
        if (count == 0) return 1f
        var acc = 0
        var median = 0f
        for (k in hist.indices) {
            acc += hist[k]
            if (acc * 2 >= count) {
                median = (k + 0.5f) / 10f
                break
            }
        }
        return (4f * 1.4826f * median).coerceAtLeast(1f)
    }

    /**
     * Respons satu polaritas, dipotong ke [0, cap]: nat tipis yang samar & tepi benda yang tajam
     * berbobot setara per titik, jadi garis panjang lurus yang menentukan.
     */
    internal fun clippedResponse(raw: FloatArray, sign: Float, cap: Float): FloatArray =
        FloatArray(raw.size) { k ->
            val r = raw[k]
            if (r.isNaN()) Float.NaN else (r * sign).coerceIn(0f, cap)
        }

    /**
     * Sudut (0–90°) yang membuat respons garis paling menumpuk saat diproyeksikan ke dua sumbu
     * tegak lurus (proyeksi Radon). Hanya titik respons kuat yang dipakai agar cepat.
     */
    internal fun dominantAngleDeg(response: FloatArray, n: Int, threshold: Float): Pair<Double, Double>? {
        val half = (n - 1) / 2f
        val xs = ArrayList<Float>()
        val zs = ArrayList<Float>()
        val ws = ArrayList<Float>()
        for (j in 0 until n) for (i in 0 until n) {
            val r = response[j * n + i]
            if (!r.isNaN() && abs(r) > threshold) {
                xs += i - half
                zs += j - half
                ws += r
            }
        }
        if (ws.size < 200) return null
        val px = xs.toFloatArray()
        val pz = zs.toFloatArray()
        val pw = ws.toFloatArray()
        val m = ceil(n * sqrt(2f)).toInt() + 4
        val mid = m / 2
        val bu = DoubleArray(m)
        val bv = DoubleArray(m)
        fun score(deg: Double): Double {
            val a = Math.toRadians(deg)
            val c = cos(a).toFloat()
            val s = sin(a).toFloat()
            bu.fill(0.0)
            bv.fill(0.0)
            for (k in pw.indices) {
                val ku = (px[k] * c + pz[k] * s).roundToInt() + mid
                val kv = (-px[k] * s + pz[k] * c).roundToInt() + mid
                if (ku in 0 until m) bu[ku] += pw[k].toDouble()
                if (kv in 0 until m) bv[kv] += pw[k].toDouble()
            }
            var total = 0.0
            for (k in 0 until m) total += bu[k] * bu[k] + bv[k] * bv[k]
            return total
        }
        val coarse = DoubleArray(180) { score(it * 0.5) }
        val mean = coarse.average()
        val best = coarse.indices.maxBy { coarse[it] }
        val contrast = if (mean > 0.0) coarse[best] / mean else 0.0
        if (contrast < MIN_ORIENTATION_CONTRAST) return null
        var bestDeg = best * 0.5
        var bestScore = coarse[best]
        var d = bestDeg - 0.5
        while (d <= bestDeg + 0.5 + 1e-9) {
            val sc = score(d)
            if (sc > bestScore) {
                bestScore = sc
                bestDeg = d
            }
            d += 0.05
        }
        // Sudut fine-search bisa lewat 0/90; normalkan ke [0, 90).
        bestDeg %= 90.0
        if (bestDeg < 0) bestDeg += 90.0
        return bestDeg to contrast
    }

    private fun profile(sum: DoubleArray, count: IntArray): DoubleArray =
        // |rata-rata|: nat gelap di keramik terang (positif) maupun nat terang di keramik gelap.
        DoubleArray(sum.size) { k -> if (count[k] >= 12) abs(sum[k] / count[k]) else Double.NaN }

    internal class AxisResult(val periodBins: Double, val phaseBins: Double, val strength: Float)

    /** Periode (autokorelasi, harmonik dasar) dan fase (sisir) garis pada satu profil. */
    internal fun analyseAxis(p: DoubleArray, minLag: Int, maxLag: Int): AxisResult? {
        val validIdx = p.indices.filter { !p[it].isNaN() }
        if (validIdx.size < minLag * 2.5) return null
        val mean = validIdx.sumOf { p[it] } / validIdx.size
        val variance = validIdx.sumOf { (p[it] - mean) * (p[it] - mean) } / validIdx.size
        if (variance <= 1e-9) return null
        val span = validIdx.last() - validIdx.first()
        val upper = min(maxLag, (span * 0.6).toInt())
        if (upper <= minLag + 2) return null
        val ac = DoubleArray(upper + 2) { Double.NaN }
        for (lag in minLag - 1..upper + 1) {
            var s = 0.0
            var c = 0
            for (k in 0 until p.size - lag) {
                val a = p[k]
                val b = p[k + lag]
                if (a.isNaN() || b.isNaN()) continue
                s += (a - mean) * (b - mean)
                c++
            }
            if (c >= minLag) ac[lag] = s / c / variance
        }
        val maxima = (minLag..upper).filter { l ->
            !ac[l].isNaN() && !ac[l - 1].isNaN() && !ac[l + 1].isNaN() && ac[l] >= ac[l - 1] && ac[l] >= ac[l + 1]
        }
        val best = maxima.maxOfOrNull { ac[it] } ?: return null
        if (best < MIN_STRENGTH) return null
        // Harmonik dasar: lag terkecil yang hampir setinggi puncak tertinggi (2P, 3P juga berkorelasi).
        val lag = maxima.first { ac[it] >= best * 0.65 }
        val a = ac[lag - 1]
        val b = ac[lag]
        val c = ac[lag + 1]
        val denom = a - 2 * b + c
        val period = lag + if (denom != 0.0) (0.5 * (a - c) / denom).coerceIn(-0.5, 0.5) else 0.0

        var bestPhase = 0.0
        var bestScore = Double.NEGATIVE_INFINITY
        var o = 0.0
        while (o < period) {
            var s = 0.0
            var c2 = 0
            var t = o
            while (t < p.size - 1) {
                val v = interp(p, t)
                if (!v.isNaN()) {
                    s += v
                    c2++
                }
                t += period
            }
            if (c2 >= 2 && s / c2 > bestScore) {
                bestScore = s / c2
                bestPhase = o
            }
            o += 0.25
        }
        return AxisResult(period, bestPhase, b.toFloat())
    }

    private fun interp(p: DoubleArray, t: Double): Double {
        val k = floor(t).toInt()
        if (k < 0 || k + 1 >= p.size) return Double.NaN
        val f = t - k
        return p[k] + (p[k + 1] - p[k]) * f
    }

    private fun bilinear(lum: FloatArray, n: Int, x: Float, y: Float): Float {
        if (x < 0f || y < 0f || x > n - 1.001f || y > n - 1.001f) return Float.NaN
        val x0 = x.toInt()
        val y0 = y.toInt()
        val fx = x - x0
        val fy = y - y0
        val a = lum[y0 * n + x0]
        val b = lum[y0 * n + x0 + 1]
        val c = lum[(y0 + 1) * n + x0]
        val d = lum[(y0 + 1) * n + x0 + 1]
        val top = a + (b - a) * fx
        val bottom = c + (d - c) * fx
        return top + (bottom - top) * fy
    }
}

/**
 * Lebar dinding dari titik kedalaman (Depth API) yang menempel di bidang dinding: rentang
 * [lo, hi] (meter sepanjang dinding) diperluas selama titik-titiknya bersambung.
 */
object WallExtentMath {

    /**
     * @param along posisi titik sepanjang dinding (meter), [count] pertama yang dipakai.
     * @param maxGapBins celah (bin tanpa titik) yang masih dilompati, mis. tertutup perabot.
     */
    fun grow(
        along: FloatArray,
        count: Int,
        lo: Float,
        hi: Float,
        binM: Float = 0.1f,
        minPerBin: Int = 3,
        maxGapBins: Int = 3,
        maxWidthM: Float = 12f,
    ): Pair<Float, Float> {
        if (count == 0 || hi < lo) return lo to hi
        val reach = maxWidthM
        val base = lo - reach
        val bins = ((hi - lo + 2 * reach) / binM).toInt() + 2
        val hist = IntArray(bins)
        for (k in 0 until count) {
            val b = floor((along[k] - base) / binM).toInt()
            if (b in 0 until bins) hist[b]++
        }
        var newHi = hi
        var gap = 0
        var b = floor((hi - base) / binM).toInt() + 1
        while (b < bins && gap <= maxGapBins && (base + (b + 1) * binM) - lo <= maxWidthM) {
            if (hist[b] >= minPerBin) {
                newHi = base + (b + 1) * binM
                gap = 0
            } else {
                gap++
            }
            b++
        }
        var newLo = lo
        gap = 0
        b = floor((lo - base) / binM).toInt() - 1
        while (b >= 0 && gap <= maxGapBins && newHi - (base + b * binM) <= maxWidthM) {
            if (hist[b] >= minPerBin) {
                newLo = base + b * binM
                gap = 0
            } else {
                gap++
            }
            b--
        }
        return newLo to newHi
    }
}
