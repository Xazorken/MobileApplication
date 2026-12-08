package com.tokobangunan.buildcraft.presentation.ar_preview

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.content.res.AssetManager
import com.tokobangunan.buildcraft.domain.ar.SurfaceFinishMath
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Spesifikasi tekstur lantai keramik di AR. Satu ulangan tekstur = satu keping (lurus/diagonal)
 * atau persegi 2L × 2L (herringbone), sehingga UV dalam meter memberi ukuran fisik yang benar.
 *
 * @param textureAsset foto keping ASLI di assets/textures/ (izin merek/toko atau foto sampel milik
 *   sendiri yang sudah dikalibrasi). null → isian warna polos [illustrationColor] = ilustrasi,
 *   bukan produk asli.
 */
internal data class TileTextureSpec(
    val widthCm: Int,
    val lengthCm: Int,
    val groutMm: Float,
    val groutColor: Int,
    val illustrationColor: Int,
    val herringbone: Boolean,
    val textureAsset: String?,
)

/** Pembuat bitmap tekstur keramik + nat. Dipanggil di luar main thread (Dispatchers.Default). */
internal object TileTextureFactory {

    /** Sisi terpanjang bitmap; 1024 px cukup tajam untuk lantai beberapa meter di depan kamera. */
    private const val MAX_SIDE_PX = 1024

    fun render(spec: TileTextureSpec, assets: AssetManager): Bitmap {
        val sample = spec.textureAsset?.let { path ->
            runCatching { assets.open(path).use { BitmapFactory.decodeStream(it) } }.getOrNull()
        }
        return try {
            if (spec.herringbone) renderHerringbone(spec, sample) else renderSingle(spec, sample)
        } finally {
            sample?.recycle()
        }
    }

    /** Satu keping lebar × panjang; setengah nat di tiap tepi → nat penuh di antara dua keping. */
    private fun renderSingle(spec: TileTextureSpec, sample: Bitmap?): Bitmap {
        val pxPerCm = MAX_SIDE_PX.toFloat() / max(spec.widthCm, spec.lengthCm)
        val w = max(8, (spec.widthCm * pxPerCm).roundToInt())
        val h = max(8, (spec.lengthCm * pxPerCm).roundToInt())
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(spec.groutColor)
        val half = groutPx(spec, pxPerCm) / 2f
        drawPlank(canvas, RectF(half, half, w - half, h - half), spec, sample, rotated = false, shade = 0)
        return bitmap
    }

    /** Persegi periode 2L berisi bilah horizontal & vertikal (lihat [SurfaceFinishMath.herringbonePlanks]). */
    private fun renderHerringbone(spec: TileTextureSpec, sample: Bitmap?): Bitmap {
        val longCm = max(spec.widthCm, spec.lengthCm).toFloat()
        val shortCm = minOf(spec.widthCm, spec.lengthCm).toFloat()
        val periodCm = 2f * longCm
        val pxPerCm = MAX_SIDE_PX / periodCm
        val size = (periodCm * pxPerCm).roundToInt()
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(spec.groutColor)
        val half = groutPx(spec, pxPerCm) / 2f
        SurfaceFinishMath.herringbonePlanks(longCm, shortCm).forEach { r ->
            val rect = RectF(
                r.x * pxPerCm + half,
                r.y * pxPerCm + half,
                (r.x + r.w) * pxPerCm - half,
                (r.y + r.h) * pxPerCm - half,
            )
            // Variasi ±4% per bilah agar susunan terbaca; bukan serat kayu produk.
            val shade = (SurfaceFinishMath.plankSeed(r) and 7) - 3
            drawPlank(canvas, rect, spec, sample, rotated = r.h > r.w, shade = shade)
        }
        return bitmap
    }

    private fun groutPx(spec: TileTextureSpec, pxPerCm: Float): Float =
        max(1f, spec.groutMm / 10f * pxPerCm)

    private fun drawPlank(canvas: Canvas, rect: RectF, spec: TileTextureSpec, sample: Bitmap?, rotated: Boolean, shade: Int) {
        if (sample == null) {
            canvas.drawRect(rect, Paint().apply { color = shadeColor(spec.illustrationColor, shade * 0.013f) })
            return
        }
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        if (!rotated) {
            canvas.drawBitmap(sample, Rect(0, 0, sample.width, sample.height), rect, paint)
        } else {
            // Bilah vertikal: foto keping (memanjang horizontal) diputar 90°.
            val m = Matrix()
            m.postRotate(90f)
            m.postScale(rect.width() / sample.height, rect.height() / sample.width)
            m.postTranslate(rect.right, rect.top)
            canvas.save()
            canvas.clipRect(rect)
            canvas.drawBitmap(sample, m, paint)
            canvas.restore()
        }
    }

    private fun shadeColor(argb: Int, delta: Float): Int {
        fun ch(shift: Int): Int = (((argb shr shift) and 0xFF) * (1f + delta)).roundToInt().coerceIn(0, 255)
        return (0xFF shl 24) or (ch(16) shl 16) or (ch(8) shl 8) or ch(0)
    }
}
