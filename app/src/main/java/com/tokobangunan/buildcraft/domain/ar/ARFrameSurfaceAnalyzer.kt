package com.tokobangunan.buildcraft.domain.ar

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.tokobangunan.buildcraft.data.model.SurfaceType
import kotlin.math.abs

/**
 * Analyzer CameraX real-time berbasis Computer Vision (Zero-Allocation Luminance & Edge Gradient).
 * Menggabungkan prediksi horizon dari AROrientationTracker dengan deteksi tepi horizontal
 * pada frame kamera langsung untuk menemukan garis pertemuan Tembok & Lantai (skirting/baseboard),
 * sekaligus mengukur pencahayaan area tembok dan lantai secara adaptif.
 */
class ARFrameSurfaceAnalyzer(
    private val orientationTracker: AROrientationTracker,
    private val onSurfaceAnalyzed: (SurfaceAnalysisResult) -> Unit
) : ImageAnalysis.Analyzer {

    data class SurfaceAnalysisResult(
        val horizonYNorm: Float,
        val rollDegrees: Float,
        val yawRad: Float,
        val pitchRad: Float,
        val wallBrightness: Float,
        val floorBrightness: Float,
        val dominantSurface: SurfaceType,
        val planeConfidence: Float
    )

    private var lastEmitTimeMs = 0L
    private var smoothedVisionHorizon = 0.44f

    override fun analyze(image: ImageProxy) {
        try {
            val now = System.currentTimeMillis()
            // Throttle ke ~20 FPS (50ms) agar CPU dingin & UI Compose tetap 60 FPS mulus
            if (now - lastEmitTimeMs < 50L) {
                return
            }
            lastEmitTimeMs = now

            val yPlane = image.planes[0]
            val buffer = yPlane.buffer
            val rowStride = yPlane.rowStride
            val pixelStride = yPlane.pixelStride
            val width = image.width
            val height = image.height

            if (width < 16 || height < 16) return

            val sensorHorizon = orientationTracker.latestHorizonYNorm
            val rollDeg = orientationTracker.latestRollDegrees
            val yawRad = orientationTracker.latestYawRad
            val pitchRad = orientationTracker.latestPitchRad

            // Tentukan apakah buffer landscape atau portrait berdasarkan rotationDegrees
            // Di sebagian besar HP portrait, sensor kamera landscape (width > height, rotation = 90/270)
            val rotDeg = image.imageInfo.rotationDegrees
            val isRotated90or270 = rotDeg == 90 || rotDeg == 270

            val screenRows = if (isRotated90or270) width else height
            val screenCols = if (isRotated90or270) height else width

            val bandCount = 24
            val bandMeans = FloatArray(bandCount)
            val stepCol = (screenCols / 20).coerceAtLeast(2)

            // 1. Hitung rata-rata luminansi per pita horizontal (dari atas layar ke bawah layar)
            for (b in 0 until bandCount) {
                val normY = (b + 0.5f) / bandCount
                val screenY = (normY * (screenRows - 1)).toInt().coerceIn(0, screenRows - 1)

                var sum = 0L
                var count = 0

                var c = 0
                while (c < screenCols) {
                    val bufX: Int
                    val bufY: Int
                    when (rotDeg) {
                        90 -> {
                            bufX = screenY
                            bufY = (height - 1) - c
                        }
                        270 -> {
                            bufX = (width - 1) - screenY
                            bufY = c
                        }
                        180 -> {
                            bufX = (width - 1) - c
                            bufY = (height - 1) - screenY
                        }
                        else -> {
                            bufX = c
                            bufY = screenY
                        }
                    }

                    val idx = bufY * rowStride + bufX * pixelStride
                    if (idx in 0 until buffer.capacity()) {
                        sum += (buffer.get(idx).toInt() and 0xFF)
                        count++
                    }
                    c += stepCol
                }
                bandMeans[b] = if (count > 0) (sum.toFloat() / count) / 255f else 0.5f
            }

            // 2. Cari garis tepi horizontal terkuat di sekitar prediksi sensor (±0.18)
            // sebagai kandidat garis pertemuan tembok & lantai (baseboard)
            var bestEdgeBand = -1
            var bestEdgeScore = 0f

            for (b in 2 until bandCount - 2) {
                val bandNormY = (b + 0.5f) / bandCount
                val distFromSensor = abs(bandNormY - sensorHorizon)
                if (distFromSensor <= 0.18f) {
                    val gradient = abs(bandMeans[b + 1] - bandMeans[b - 1])
                    // Beri bobot sedikit lebih tinggi jika dekat dengan prediksi sensor
                    val weightedScore = gradient * (1.15f - distFromSensor)
                    if (weightedScore > bestEdgeScore) {
                        bestEdgeScore = weightedScore
                        bestEdgeBand = b
                    }
                }
            }

            // Gabungkan Sensor Fusion + Vision Edge Snap
            val targetHorizon = if (bestEdgeBand >= 0 && bestEdgeScore > 0.045f) {
                val visionY = (bestEdgeBand + 0.5f) / bandCount
                // Snap halus: 72% sensor (anti-lompat) + 28% vision edge
                (sensorHorizon * 0.72f + visionY * 0.28f).coerceIn(0.10f, 0.90f)
            } else {
                sensorHorizon
            }

            smoothedVisionHorizon += 0.28f * (targetHorizon - smoothedVisionHorizon)

            // 3. Hitung kecerahan area tembok (di atas horizon) vs area lantai (di bawah horizon)
            val splitBand = (smoothedVisionHorizon * bandCount).toInt().coerceIn(1, bandCount - 1)
            var wallSum = 0f
            for (b in 0 until splitBand) wallSum += bandMeans[b]
            val wallBrightness = (wallSum / splitBand).coerceIn(0.15f, 0.95f)

            var floorSum = 0f
            for (b in splitBand until bandCount) floorSum += bandMeans[b]
            val floorBrightness = (floorSum / (bandCount - splitBand)).coerceIn(0.15f, 0.95f)

            // 4. Tentukan permukaan dominan di layar kamera
            val floorRatio = 1f - smoothedVisionHorizon
            val dominantSurface = if (floorRatio >= 0.48f) SurfaceType.LANTAI else SurfaceType.DINDING

            val confidence = (0.86f + (bestEdgeScore * 0.8f).coerceAtMost(0.12f)).coerceIn(0.85f, 0.98f)

            onSurfaceAnalyzed(
                SurfaceAnalysisResult(
                    horizonYNorm = smoothedVisionHorizon,
                    rollDegrees = rollDeg,
                    yawRad = yawRad,
                    pitchRad = pitchRad,
                    wallBrightness = wallBrightness,
                    floorBrightness = floorBrightness,
                    dominantSurface = dominantSurface,
                    planeConfidence = confidence
                )
            )
        } catch (_: Exception) {
            // Abaikan error frame sesaat agar stream CameraX tidak pernah terhenti
        } finally {
            image.close()
        }
    }
}
