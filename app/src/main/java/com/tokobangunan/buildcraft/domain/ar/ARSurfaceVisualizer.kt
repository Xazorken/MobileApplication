package com.tokobangunan.buildcraft.domain.ar

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.tokobangunan.buildcraft.data.model.SurfaceType
import com.tokobangunan.buildcraft.domain.model.ARPreviewState

/**
 * Visualizer & Rendering Engine untuk simulasi Augmented Reality di atas feed kamera.
 * Mendukung simulasi warna cat dengan PorterDuff BlendMode Multiply/Overlay
 * serta rendering grid keramik berpresisi perspektif dengan garis nat semen.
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
        val horizonY = screenHeight * 0.42f // Garis horizon simulasi lantai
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
        val groutStroke = Stroke(width = state.groutWidthMm)

        // Garis horizontal transversal (semakin jauh semakin rapat untuk ilusi perspektif)
        val rows = 12
        for (i in 0..rows) {
            val progress = (i.toFloat() / rows)
            // Kurva non-linear untuk perspektif jarak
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

        // 3. Motif Tekstur Marmer / Granit (Urat halus)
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
     * Render lapisan cat pada bidang dinding dengan mempertahankan tekstur permukaan asli.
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

        // Masking area dinding dengan BlendMode Multiply untuk membaur secara fotorealistis dengan bayangan asli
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

        // Garis pengukur kuning keselamatan
        drawScope.drawLine(
            color = Color(0xFFFFB703),
            start = posA,
            end = posB,
            strokeWidth = 6f
        )

        // Titik Pin A & B
        drawScope.drawCircle(color = Color(0xFFFB8500), radius = 18f, center = posA)
        drawScope.drawCircle(color = Color.White, radius = 9f, center = posA)

        drawScope.drawCircle(color = Color(0xFFFB8500), radius = 18f, center = posB)
        drawScope.drawCircle(color = Color.White, radius = 9f, center = posB)
    }
}
