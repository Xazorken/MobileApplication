package com.tokobangunan.buildcraft.domain.ar

/**
 * Cat realistis dihitung dari frame kamera beberapa milidetik lalu. Saat ponsel diputar, gambar cat
 * digeser memakai homografi rotasi H = K · R_kiniᵀ · R_ambil · K⁻¹ agar tetap menempel di dinding
 * (translasi kecil antar-frame diabaikan; dinding cukup jauh). Matriks 3×3 baris-utama.
 *
 * Proyeksi gambar CPU ARCore: u = cx + fx·x/d, v = cy − fy·y/d, d = −z (kamera menghadap −z).
 */
object PaintReprojection {

    /** Matriks rotasi kamera→dunia 3×3 baris-utama dari matriks pose 4×4 kolom-utama ARCore. */
    fun rotationOf(poseMatrix: FloatArray): FloatArray = floatArrayOf(
        poseMatrix[0], poseMatrix[4], poseMatrix[8],
        poseMatrix[1], poseMatrix[5], poseMatrix[9],
        poseMatrix[2], poseMatrix[6], poseMatrix[10],
    )

    /** Piksel gambar saat diambil → piksel gambar pada rotasi kamera kini. */
    fun rotationHomography(
        captureRotation: FloatArray,
        currentRotation: FloatArray,
        fx: Float,
        fy: Float,
        cx: Float,
        cy: Float,
    ): FloatArray {
        val k = floatArrayOf(fx, 0f, -cx, 0f, -fy, -cy, 0f, 0f, -1f)
        val kInv = floatArrayOf(1f / fx, 0f, -cx / fx, 0f, -1f / fy, cy / fy, 0f, 0f, -1f)
        val relative = multiply(transpose(currentRotation), captureRotation)
        return multiply(multiply(k, relative), kInv)
    }

    fun multiply(a: FloatArray, b: FloatArray): FloatArray {
        val out = FloatArray(9)
        for (r in 0 until 3) for (c in 0 until 3) {
            var s = 0f
            for (k in 0 until 3) s += a[r * 3 + k] * b[k * 3 + c]
            out[r * 3 + c] = s
        }
        return out
    }

    fun transpose(a: FloatArray): FloatArray = floatArrayOf(a[0], a[3], a[6], a[1], a[4], a[7], a[2], a[5], a[8])

    /** Afine gambar CPU → layar dari tiga titik: layar sudut (0,0), (W,0), (0,H). */
    fun affineFromCorners(view: FloatArray, width: Float, height: Float): FloatArray = floatArrayOf(
        (view[2] - view[0]) / width, (view[4] - view[0]) / height, view[0],
        (view[3] - view[1]) / width, (view[5] - view[1]) / height, view[1],
        0f, 0f, 1f,
    )

    fun scale(s: Float): FloatArray = floatArrayOf(s, 0f, 0f, 0f, s, 0f, 0f, 0f, 1f)

    /** Terapkan [m] pada titik (x, y). */
    fun apply(m: FloatArray, x: Float, y: Float): FloatArray {
        val w = m[6] * x + m[7] * y + m[8]
        return floatArrayOf((m[0] * x + m[1] * y + m[2]) / w, (m[3] * x + m[4] * y + m[5]) / w)
    }
}
