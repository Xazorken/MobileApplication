package com.tokobangunan.buildcraft.domain.ar

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

/**
 * Geometri cat dinding & keramik lantai (Fase 4–5), tanpa objek ARCore/Android supaya bisa diuji unit.
 *
 * Konvensi: poligon plane ARCore berupa pasangan (x, z) di ruang `centerPose` plane. ShapeNode
 * SceneView menggambar poligon di bidang XY lokal, jadi titik (x, z) dikirim sebagai (x, −z) lalu
 * node diputar −90° pada sumbu X: (x, y, 0) → (x, 0, −y) = (x, 0, z), normal +Z → +Y.
 */
object SurfaceFinishMath {

    /** Luas poligon (rumus shoelace) dari pasangan berurutan [x0, z0, x1, z1, …]; selalu positif. */
    fun polygonArea(xz: FloatArray): Float {
        val n = xz.size / 2
        if (n < 3) return 0f
        var sum = 0.0
        for (i in 0 until n) {
            val j = (i + 1) % n
            sum += xz[2 * i].toDouble() * xz[2 * j + 1] - xz[2 * j].toDouble() * xz[2 * i + 1]
        }
        return (abs(sum) / 2.0).toFloat()
    }

    /** Pasangan (x, z) → jalur ShapeNode (x, −z) (lihat konvensi di atas). */
    fun toShapePath(xz: FloatArray): FloatArray = FloatArray(xz.size) { i -> if (i % 2 == 0) xz[i] else -xz[i] }

    /**
     * Rentang cat sepanjang dinding [lo, hi] (meter) dilebarkan menjadi minimal [minWidthM] di sekitar
     * titik ketuk [center], dengan rentang lama tetap tercakup. ARCore sering hanya mengenali sepotong
     * kecil dinding polos; tanpa ini cat tampil sebagai strip sempit, bukan satu dinding.
     */
    fun ensureMinSpan(lo: Float, hi: Float, center: Float, minWidthM: Float): Pair<Float, Float> {
        if (hi - lo >= minWidthM) return lo to hi
        val half = minWidthM / 2f
        var a = center - half
        var b = center + half
        if (a > lo) {
            b -= a - lo
            a = lo
        }
        if (b < hi) {
            a += hi - b
            b = hi
        }
        return a to b
    }

    /**
     * Petak keramik pengganti: persegi sisi [sizeM] berpusat di titik awal kisi, pasangan (x, z).
     * Dipakai bila lantai di ketinggian titik awal belum terdeteksi, agar ketukan selalu memunculkan keramik.
     */
    fun fallbackFloorSquare(sizeM: Float): FloatArray {
        val h = sizeM / 2f
        return floatArrayOf(-h, -h, h, -h, h, h, -h, h)
    }

    /**
     * Periode tekstur pola (meter): satu keping (lurus/diagonal) atau persegi 2L × 2L untuk
     * herringbone bilah L × W. UV ShapeNode = jalur × (1/periodeX, 1/periodeY), sehingga satu ulangan
     * tekstur sama dengan ukuran fisiknya di ARCore — bukan piksel.
     */
    fun texturePeriodM(widthCm: Int, lengthCm: Int, herringbone: Boolean): Pair<Float, Float> {
        val w = widthCm / 100f
        val l = lengthCm / 100f
        if (!herringbone) return w to l
        val p = 2f * maxOf(w, l)
        return p to p
    }

    /** Herringbone hanya bermakna untuk bilah persegi panjang (sisi panjang ≥ 2× sisi pendek). */
    fun supportsHerringbone(widthCm: Int, lengthCm: Int): Boolean {
        val long = maxOf(widthCm, lengthCm)
        val short = minOf(widthCm, lengthCm)
        return short > 0 && long >= 2 * short && long % short == 0
    }

    /** Persegi panjang sumbu-sejajar (cm) di dalam tekstur. */
    data class Rect(val x: Float, val y: Float, val w: Float, val h: Float) {
        fun contains(px: Float, py: Float): Boolean = px > x && px < x + w && py > y && py < y + h
    }

    /**
     * Bilah herringbone 90° (panjang [longCm], lebar [shortCm]) yang menyentuh persegi periode
     * [0, P)², P = 2 × panjang. Rantai bilah: horizontal H_k = [kW, kW+L] × [kW, kW+W] dan vertikal
     * V_k = [kW+L, kW+L+W] × [kW+W−L, kW+W]; rantai diulang setiap (L, −L). Kisi ulangannya memuat
     * (2L, 0) dan (0, 2L), jadi tekstur persegi 2L dapat di-REPEAT tanpa sambungan.
     */
    fun herringbonePlanks(longCm: Float, shortCm: Float): List<Rect> {
        val l = longCm
        val w = shortCm
        val p = 2f * l
        val out = ArrayList<Rect>()
        val kRange = ceil((3f * p + 2f * l) / w).toInt()
        val jRange = ceil(3f * p / l).toInt()
        for (j in -jRange..jRange) {
            for (k in -kRange..kRange) {
                val ox = k * w + j * l
                val oy = k * w - j * l
                val horizontal = Rect(ox, oy, l, w)
                val vertical = Rect(ox + l, oy + w - l, w, l)
                if (horizontal.intersects(p)) out += horizontal
                if (vertical.intersects(p)) out += vertical
            }
        }
        return out
    }

    private fun Rect.intersects(p: Float): Boolean = x < p && x + w > 0f && y < p && y + h > 0f

    /** Indeks bilah (untuk variasi warna ilustrasi) — deterministik dari posisinya. */
    fun plankSeed(rect: Rect): Int = (floor(rect.x * 7.3f).toInt() * 31) xor floor(rect.y * 3.1f).toInt()
}
