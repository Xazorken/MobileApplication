package com.tokobangunan.buildcraft.domain.ar

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.tokobangunan.buildcraft.data.model.SurfaceType
import com.tokobangunan.buildcraft.domain.model.ARPreviewState
import kotlin.math.cos
import kotlin.math.sin

/**
 * Visualizer & Rendering Engine untuk simulasi Augmented Reality di atas feed kamera.
 * Mendukung simulasi warna cat dengan PorterDuff BlendMode Multiply/Overlay,
 * rendering grid keramik berpresisi perspektif dengan garis nat semen,
 * serta proyeksi perabotan 3D virtual dari dataset perabotan IKEA (votiakov/ikea-products-sample).
 */
object ARSurfaceVisualizer {

    fun renderAROverlay(
        drawScope: DrawScope,
        state: ARPreviewState
    ) {
        if (!state.isSimulationActive) return

        val width = drawScope.size.width
        val height = drawScope.size.height

        when (state.surfaceType) {
            SurfaceType.LANTAI -> renderFloorTileSimulation(drawScope, state, width, height)
            SurfaceType.DINDING -> renderWallPaintSimulation(drawScope, state, width, height)
        }

        // Render penempatan perabotan virtual 3D IKEA jika aktif
        if (state.isFurniturePlacementActive && state.selectedFurniture != null) {
            renderVirtualFurniture3D(drawScope, state, width, height)
        }

        // Render AR Virtual Ruler jika ada titik yang dipilih
        renderARRuler(drawScope, state, width, height)
    }

    /**
     * Render grid keping keramik dengan efek proyeksi perspektif pada bidang lantai.
     */
    private fun renderFloorTileSimulation(
        drawScope: DrawScope,
        state: ARPreviewState,
        screenWidth: Float,
        screenHeight: Float
    ) {
        val horizonY = screenHeight * 0.42f
        val floorBottom = screenHeight

        val baseColor = try {
            Color(android.graphics.Color.parseColor(state.colorHex))
        } catch (_: Exception) {
            Color(0xFFE2D9C8)
        }

        // 1. Gambar bidang dasar lantai dengan transparansi dan BlendMode
        val floorPath = Path().apply {
            moveTo(0f, horizonY)
            lineTo(screenWidth, horizonY)
            lineTo(screenWidth, floorBottom)
            lineTo(0f, floorBottom)
            close()
        }

        drawScope.drawPath(
            path = floorPath,
            color = baseColor.copy(alpha = state.opacity * 0.75f),
            blendMode = BlendMode.Multiply
        )

        // 2. Garis Grid Perspektif Keramik (Grout Joint Lines)
        val groutColor = Color(0xFFD4D4D4).copy(alpha = 0.85f)

        val rows = 12
        for (i in 0..rows) {
            val progress = (i.toFloat() / rows)
            val perspectiveFactor = progress * progress
            val y = horizonY + (floorBottom - horizonY) * perspectiveFactor

            drawScope.drawLine(
                color = groutColor,
                start = Offset(0f, y),
                end = Offset(screenWidth, y),
                strokeWidth = state.groutWidthMm * (0.5f + perspectiveFactor * 0.8f)
            )
        }

        // Garis vertikal radial (mengarah ke vanishing point tengah horizon)
        val cols = 8
        val vanishingPointX = screenWidth / 2f
        for (i in 0..cols) {
            val bottomX = (screenWidth / cols) * i
            drawScope.drawLine(
                color = groutColor,
                start = Offset(vanishingPointX, horizonY),
                end = Offset(bottomX, floorBottom),
                strokeWidth = state.groutWidthMm * 0.75f
            )
        }

        // 3. Motif Tekstur Marmer / Granit
        if (state.texturePattern.contains("Marble", ignoreCase = true)) {
            val veinColor = Color(0xFF888888).copy(alpha = 0.20f)
            val veinPath = Path().apply {
                moveTo(screenWidth * 0.2f, horizonY + (floorBottom - horizonY) * 0.3f)
                quadraticBezierTo(
                    screenWidth * 0.4f,
                    horizonY + (floorBottom - horizonY) * 0.5f,
                    screenWidth * 0.7f,
                    floorBottom * 0.9f
                )
            }
            drawScope.drawPath(
                path = veinPath,
                color = veinColor,
                style = Stroke(width = 3f)
            )
        }
    }

    /**
     * Render lapisan cat pada bidang dinding.
     */
    private fun renderWallPaintSimulation(
        drawScope: DrawScope,
        state: ARPreviewState,
        screenWidth: Float,
        screenHeight: Float
    ) {
        val wallBottom = screenHeight * 0.88f

        val paintColor = try {
            Color(android.graphics.Color.parseColor(state.colorHex))
        } catch (_: Exception) {
            Color(0xFFF8F9FA)
        }

        val wallPath = Path().apply {
            moveTo(0f, 0f)
            lineTo(screenWidth, 0f)
            lineTo(screenWidth, wallBottom)
            lineTo(0f, wallBottom)
            close()
        }

        drawScope.drawPath(
            path = wallPath,
            color = paintColor.copy(alpha = state.opacity * 0.82f),
            blendMode = BlendMode.Multiply
        )
    }

    /**
     * Render Proyeksi Perabotan Virtual 3D IKEA di atas bidang lantai AR.
     * Menggunakan ukuran fisik sebenarnya (W x D x H dalam cm) yang diproyeksikan secara isometrik.
     */
    private fun renderVirtualFurniture3D(
        drawScope: DrawScope,
        state: ARPreviewState,
        screenWidth: Float,
        screenHeight: Float
    ) {
        val item = state.selectedFurniture ?: return

        val centerX = state.furniturePlacementOffsetNorm.first * screenWidth
        val centerY = state.furniturePlacementOffsetNorm.second * screenHeight

        // Faktor skala proyeksi perspektif berdasarkan kedalaman Y di layar
        val depthScale = (centerY / screenHeight).coerceIn(0.5f, 1.2f)

        // Konversi cm ke piksel layar (misal 100cm ~ 140px pada skala 1.0)
        val pixelPerCm = 1.35f * depthScale
        val projWidth = (item.widthCm * pixelPerCm).coerceIn(60f, screenWidth * 0.75f)
        val projDepth = (item.depthCm * pixelPerCm * 0.55f).coerceIn(40f, screenHeight * 0.40f)
        val projHeight = (item.heightCm * pixelPerCm * 0.65f).coerceIn(40f, screenHeight * 0.35f)

        val rotationRad = Math.toRadians(state.furnitureRotationDegrees.toDouble()).toFloat()
        val cosR = cos(rotationRad)
        val sinR = sin(rotationRad)

        val halfW = projWidth / 2f
        val halfD = projDepth / 2f

        // 1. Gambar Bayangan Lantai (Ambient Contact Shadow)
        drawScope.drawOval(
            color = Color.Black.copy(alpha = 0.38f),
            topLeft = Offset(centerX - halfW * 1.15f, centerY - halfD * 0.8f),
            size = Size(projWidth * 1.3f, projDepth * 1.6f)
        )

        // Warna material produk IKEA
        val primaryColor = try {
            Color(android.graphics.Color.parseColor(item.colorHex))
        } catch (_: Exception) {
            Color(0xFFE5E7EB)
        }

        val topColor = primaryColor.copy(alpha = 0.92f)
        val frontColor = primaryColor.copy(alpha = 0.80f)
        val sideColor = primaryColor.copy(alpha = 0.65f)

        // 2. Gambar Balok Isometrik 3D Perabotan
        // Sisi Depan
        val frontPath = Path().apply {
            moveTo(centerX - halfW, centerY + halfD)
            lineTo(centerX + halfW, centerY + halfD)
            lineTo(centerX + halfW, centerY + halfD - projHeight)
            lineTo(centerX - halfW, centerY + halfD - projHeight)
            close()
        }
        drawScope.drawPath(frontPath, frontColor)
        drawScope.drawPath(frontPath, Color.White.copy(alpha = 0.3f), style = Stroke(2f))

        // Sisi Atas (Top Plane)
        val topPath = Path().apply {
            moveTo(centerX - halfW, centerY + halfD - projHeight)
            lineTo(centerX, centerY - halfD - projHeight)
            lineTo(centerX + halfW, centerY - halfD - projHeight + (halfD * 0.5f))
            lineTo(centerX + halfW, centerY + halfD - projHeight)
            close()
        }
        drawScope.drawPath(topPath, topColor)
        drawScope.drawPath(topPath, Color.White.copy(alpha = 0.5f), style = Stroke(2f))

        // Detail Garis Pembagi / Rak IKEA
        if (item.type.contains("shelv", ignoreCase = true) || item.type.contains("rak", ignoreCase = true)) {
            // Garis sekat vertikal & horizontal
            drawScope.drawLine(
                color = Color.Black.copy(alpha = 0.35f),
                start = Offset(centerX, centerY + halfD),
                end = Offset(centerX, centerY + halfD - projHeight),
                strokeWidth = 3f
            )
            drawScope.drawLine(
                color = Color.Black.copy(alpha = 0.35f),
                start = Offset(centerX - halfW, centerY + halfD - (projHeight * 0.5f)),
                end = Offset(centerX + halfW, centerY + halfD - (projHeight * 0.5f)),
                strokeWidth = 3f
            )
        }

        // 3. Label Dimensi AR (Floating Badge di atas perabotan)
        val badgeCenterY = centerY + halfD - projHeight - 24f
        drawScope.drawRoundRect(
            color = Color(0xFF0F172A).copy(alpha = 0.90f),
            topLeft = Offset(centerX - 100f, badgeCenterY - 18f),
            size = Size(200f, 36f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        drawScope.drawRoundRect(
            color = Color(0xFFFFB703),
            topLeft = Offset(centerX - 100f, badgeCenterY - 18f),
            size = Size(200f, 36f),
            cornerRadius = CornerRadius(10f, 10f),
            style = Stroke(2f)
        )

        // 4. Garis Acuan Bounding Box Lantai (Footprint Target)
        val footprintPath = Path().apply {
            moveTo(centerX - halfW, centerY + halfD)
            lineTo(centerX + halfW, centerY + halfD)
            lineTo(centerX, centerY - halfD)
            lineTo(centerX - halfW, centerY + halfD)
            close()
        }
        drawScope.drawPath(
            path = footprintPath,
            color = Color(0xFF06D6A0),
            style = Stroke(width = 3f)
        )
    }

    /**
     * Render penggaris AR (Virtual Ruler) dengan pin dan garis meter.
     */
    private fun renderARRuler(
        drawScope: DrawScope,
        state: ARPreviewState,
        screenWidth: Float,
        screenHeight: Float
    ) {
        val pA = state.rulerPointA ?: return
        val pB = state.rulerPointB ?: return

        val posA = Offset(pA.first * screenWidth, pA.second * screenHeight)
        val posB = Offset(pB.first * screenWidth, pB.second * screenHeight)

        drawScope.drawLine(
            color = Color(0xFFFFB703),
            start = posA,
            end = posB,
            strokeWidth = 6f
        )

        drawScope.drawCircle(color = Color(0xFFFB8500), radius = 18f, center = posA)
        drawScope.drawCircle(color = Color.White, radius = 9f, center = posA)

        drawScope.drawCircle(color = Color(0xFFFB8500), radius = 18f, center = posB)
        drawScope.drawCircle(color = Color.White, radius = 9f, center = posB)
    }
}
