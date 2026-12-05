package com.tokobangunan.buildcraft.domain.ar

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.SurfaceType
import com.tokobangunan.buildcraft.domain.model.ARPreviewState
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Visualizer & Rendering Engine untuk simulasi Augmented Reality Adaptif di atas feed kamera.
 * - Secara real-time memisahkan bidang Tembok (atas garis horizon/baseboard) dan Lantai Keramik (bawah).
 * - Mendukung Before/After Split Compare (tirai geser live).
 * - Mendukung Penggaris AR 2-Sisi (Panjang x Lebar) dengan label live.
 * - Merender siluet 3D perabotan IKEA sesuai kategori (Sofa/Kursi, Meja, Rak, Tempat Tidur).
 */
object ARSurfaceVisualizer {

    fun renderAROverlay(
        drawScope: DrawScope,
        state: ARPreviewState,
        smoothedHorizonYNorm: Float = state.adaptiveHorizonYNorm,
        smoothedRollDegrees: Float = state.rollDegrees
    ) {
        if (!state.isSimulationActive) return

        val width = drawScope.size.width
        val height = drawScope.size.height
        val horizonY = (smoothedHorizonYNorm.coerceIn(0.08f, 0.92f)) * height

        val clipLeft = if (state.isSplitCompareActive) {
            (state.splitPositionNorm.coerceIn(0.08f, 0.92f)) * width
        } else {
            0f
        }

        // Render permukaan AR (dibatasi clipRect jika Before/After Split aktif)
        drawScope.clipRect(left = clipLeft, top = 0f, right = width, bottom = height) {
            renderSurfaces(this, state, width, height, horizonY, smoothedRollDegrees)

            if (state.isFurniturePlacementActive && state.selectedFurniture != null) {
                renderVirtualFurniture3D(this, state, width, height, horizonY)
            }
        }

        // Garis pemisah Before / After di atas seluruh layer
        if (state.isSplitCompareActive) {
            renderSplitCompareDivider(drawScope, clipLeft, height)
        }

        // Render Penggaris AR 2-Sisi (Panjang & Lebar)
        renderARRuler(drawScope, state, width, height)
    }

    private fun renderSurfaces(
        drawScope: DrawScope,
        state: ARPreviewState,
        width: Float,
        height: Float,
        horizonY: Float,
        smoothedRollDegrees: Float
    ) {
        drawScope.withTransform({
            rotate(degrees = smoothedRollDegrees, pivot = Offset(width / 2f, horizonY))
        }) {
            if (state.isAdaptiveDualMode) {
                renderWallPaintSimulation(
                    drawScope = this,
                    colorHex = state.wallColorHex,
                    baseOpacity = state.opacity,
                    brightness = state.wallBrightness,
                    screenWidth = width,
                    screenHeight = height,
                    wallBottom = horizonY
                )
                renderFloorTileSimulation(
                    drawScope = this,
                    state = state,
                    colorHex = state.floorColorHex,
                    brightness = state.floorBrightness,
                    screenWidth = width,
                    screenHeight = height,
                    horizonY = horizonY
                )
            } else {
                when (state.surfaceType) {
                    SurfaceType.LANTAI -> renderFloorTileSimulation(
                        drawScope = this,
                        state = state,
                        colorHex = state.colorHex,
                        brightness = state.floorBrightness,
                        screenWidth = width,
                        screenHeight = height,
                        horizonY = horizonY
                    )
                    SurfaceType.DINDING -> renderWallPaintSimulation(
                        drawScope = this,
                        colorHex = state.colorHex,
                        baseOpacity = state.opacity,
                        brightness = state.wallBrightness,
                        screenWidth = width,
                        screenHeight = height,
                        wallBottom = horizonY
                    )
                }
            }

            renderAdaptiveHorizonGuide(
                drawScope = this,
                screenWidth = width,
                horizonY = horizonY,
                isTrackingLive = state.isTrackingLive,
                isLocked = state.isPlaneLocked
            )
        }
    }

    private fun renderSplitCompareDivider(
        drawScope: DrawScope,
        splitX: Float,
        screenHeight: Float
    ) {
        // Garis putih tegas pemisah Before / After
        drawScope.drawLine(
            color = Color.White,
            start = Offset(splitX, 0f),
            end = Offset(splitX, screenHeight),
            strokeWidth = 4f
        )

        // Handle lingkaran geser di tengah
        val handleY = screenHeight * 0.48f
        drawScope.drawCircle(
            color = Color(0xFF0F172A),
            radius = 32f,
            center = Offset(splitX, handleY)
        )
        drawScope.drawCircle(
            color = Color(0xFFFA5A2A),
            radius = 32f,
            center = Offset(splitX, handleY),
            style = Stroke(width = 3.5f)
        )

        val paint = android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 24f
            isAntiAlias = true
            isFakeBoldText = true
            textAlign = android.graphics.Paint.Align.CENTER
        }
        drawScope.drawContext.canvas.nativeCanvas.drawText("◀ ▶", splitX, handleY + 8f, paint)

        // Label ASLI (kiri) & AR (kanan)
        val badgePaint = android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 22f
            isAntiAlias = true
            isFakeBoldText = true
            textAlign = android.graphics.Paint.Align.CENTER
        }
        if (splitX > 95f) {
            drawScope.drawRoundRect(
                color = Color(0xCC0F172A),
                topLeft = Offset(splitX - 92f, handleY - 76f),
                size = Size(76f, 32f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawScope.drawContext.canvas.nativeCanvas.drawText("ASLI", splitX - 54f, handleY - 53f, badgePaint)
        }
        if (drawScope.size.width - splitX > 95f) {
            drawScope.drawRoundRect(
                color = Color(0xCCFA5A2A),
                topLeft = Offset(splitX + 16f, handleY - 76f),
                size = Size(64f, 32f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawScope.drawContext.canvas.nativeCanvas.drawText("AR", splitX + 48f, handleY - 53f, badgePaint)
        }
    }

    private fun renderFloorTileSimulation(
        drawScope: DrawScope,
        state: ARPreviewState,
        colorHex: String,
        brightness: Float,
        screenWidth: Float,
        screenHeight: Float,
        horizonY: Float
    ) {
        val extraW = screenWidth * 0.45f
        val leftX = -extraW
        val rightX = screenWidth + extraW
        val floorBottom = screenHeight * 1.45f
        val floorHeight = (floorBottom - horizonY).coerceAtLeast(40f)

        val baseColor = try {
            Color(android.graphics.Color.parseColor(colorHex))
        } catch (_: Exception) {
            Color(0xFFE2D9C8)
        }

        val adaptiveAlpha = (state.opacity * (0.62f + brightness * 0.28f)).coerceIn(0.35f, 0.88f)

        val floorPath = Path().apply {
            moveTo(leftX, horizonY)
            lineTo(rightX, horizonY)
            lineTo(rightX, floorBottom)
            lineTo(leftX, floorBottom)
            close()
        }

        drawScope.drawPath(
            path = floorPath,
            color = baseColor.copy(alpha = adaptiveAlpha),
            blendMode = BlendMode.Multiply
        )

        val groutColor = Color(0xFFD4D4D4).copy(alpha = 0.80f)
        val tileScaleFactor = (60f / state.tileLengthCm.coerceIn(20, 120))
        val rows = (12 * tileScaleFactor).toInt().coerceIn(8, 22)

        for (i in 1..rows) {
            val progress = i.toFloat() / rows
            val perspectiveFactor = progress * progress
            val y = horizonY + floorHeight * perspectiveFactor
            if (y > screenHeight * 1.35f) break

            drawScope.drawLine(
                color = groutColor,
                start = Offset(leftX, y),
                end = Offset(rightX, y),
                strokeWidth = state.groutWidthMm * (0.45f + perspectiveFactor * 0.85f)
            )
        }

        val widthScaleFactor = (60f / state.tileWidthCm.coerceIn(15, 120))
        val cols = (10 * widthScaleFactor).toInt().coerceIn(6, 18)
        val vanishingPointX = screenWidth / 2f
        val totalSpan = rightX - leftX

        for (i in 0..cols) {
            val bottomX = leftX + (totalSpan / cols) * i
            drawScope.drawLine(
                color = groutColor,
                start = Offset(vanishingPointX, horizonY),
                end = Offset(bottomX, floorBottom),
                strokeWidth = state.groutWidthMm * 0.75f
            )
        }

        if (state.texturePattern.contains("Marble", ignoreCase = true)) {
            val veinColor = Color(0xFF888888).copy(alpha = 0.22f)
            val veinPath = Path().apply {
                moveTo(screenWidth * 0.15f, horizonY + floorHeight * 0.22f)
                quadraticBezierTo(
                    screenWidth * 0.42f,
                    horizonY + floorHeight * 0.40f,
                    screenWidth * 0.78f,
                    horizonY + floorHeight * 0.65f
                )
            }
            drawScope.drawPath(
                path = veinPath,
                color = veinColor,
                style = Stroke(width = 3f)
            )
        }
    }

    private fun renderWallPaintSimulation(
        drawScope: DrawScope,
        colorHex: String,
        baseOpacity: Float,
        brightness: Float,
        screenWidth: Float,
        screenHeight: Float,
        wallBottom: Float
    ) {
        val extraW = screenWidth * 0.45f
        val topY = -screenHeight * 0.45f

        val paintColor = try {
            Color(android.graphics.Color.parseColor(colorHex))
        } catch (_: Exception) {
            Color(0xFFE8EEF2)
        }

        val adaptiveAlpha = (baseOpacity * (0.65f + brightness * 0.25f)).coerceIn(0.35f, 0.88f)

        val wallPath = Path().apply {
            moveTo(-extraW, topY)
            lineTo(screenWidth + extraW, topY)
            lineTo(screenWidth + extraW, wallBottom)
            lineTo(-extraW, wallBottom)
            close()
        }

        drawScope.drawPath(
            path = wallPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    paintColor.copy(alpha = adaptiveAlpha),
                    paintColor.copy(alpha = (adaptiveAlpha * 0.92f).coerceAtLeast(0.3f))
                ),
                startY = 0f,
                endY = wallBottom.coerceAtLeast(1f)
            ),
            blendMode = BlendMode.Multiply
        )
    }

    private fun renderAdaptiveHorizonGuide(
        drawScope: DrawScope,
        screenWidth: Float,
        horizonY: Float,
        isTrackingLive: Boolean,
        isLocked: Boolean
    ) {
        val guideColor = when {
            isLocked -> Color(0xFFFA5A2A)
            isTrackingLive -> Color(0xFF06D6A0)
            else -> Color(0xFFFFB703)
        }

        drawScope.drawLine(
            color = guideColor.copy(alpha = 0.75f),
            start = Offset(-screenWidth * 0.3f, horizonY),
            end = Offset(screenWidth * 1.3f, horizonY),
            strokeWidth = if (isLocked) 3f else 2.5f,
            pathEffect = if (isLocked) null else PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
        )

        val centerX = screenWidth / 2f
        drawScope.drawCircle(
            color = guideColor.copy(alpha = 0.90f),
            radius = 7f,
            center = Offset(centerX, horizonY)
        )
        drawScope.drawCircle(
            color = Color.White,
            radius = 3f,
            center = Offset(centerX, horizonY)
        )
    }

    /**
     * Render Proyeksi Perabotan Virtual 3D IKEA di atas lantai dengan siluet sesuai kategori.
     */
    private fun renderVirtualFurniture3D(
        drawScope: DrawScope,
        state: ARPreviewState,
        screenWidth: Float,
        screenHeight: Float,
        horizonY: Float
    ) {
        val item = state.selectedFurniture ?: return

        val centerX = state.furniturePlacementOffsetNorm.first * screenWidth
        val rawY = state.furniturePlacementOffsetNorm.second * screenHeight
        val centerY = rawY.coerceAtLeast(horizonY + 28f)

        val floorDepthRatio = ((centerY - horizonY) / (screenHeight - horizonY).coerceAtLeast(100f)).coerceIn(0.15f, 1.0f)
        val depthScale = 0.55f + floorDepthRatio * 0.65f

        val pixelPerCm = 1.35f * depthScale
        val projWidth = (item.widthCm * pixelPerCm).coerceIn(72f, screenWidth * 0.76f)
        val projDepth = (item.depthCm * pixelPerCm * 0.55f).coerceIn(44f, screenHeight * 0.38f)
        val projHeight = (item.heightCm * pixelPerCm * 0.65f).coerceIn(46f, screenHeight * 0.34f)

        val rotationRad = Math.toRadians(state.furnitureRotationDegrees.toDouble()).toFloat()
        val cosR = cos(rotationRad)
        val sinR = sin(rotationRad)
        val halfW = (projWidth / 2f) * (0.75f + 0.25f * abs(cosR))
        val halfD = (projDepth / 2f) * (0.75f + 0.25f * abs(sinR) + 0.15f)

        val primaryColor = try {
            Color(android.graphics.Color.parseColor(item.colorHex))
        } catch (_: Exception) {
            Color(0xFFE5E7EB)
        }

        // 1. Bayangan Lantai (Ambient Contact Shadow)
        drawScope.drawOval(
            color = Color.Black.copy(alpha = 0.38f),
            topLeft = Offset(centerX - halfW * 1.15f, centerY - halfD * 0.75f),
            size = Size(halfW * 2.3f, halfD * 1.55f)
        )

        // 2. Siluet 3D Sesuai Kategori Produk IKEA
        val kind = classifyFurnitureKind(item)
        when (kind) {
            "SOFA_CHAIR" -> drawSofaOrChair3D(drawScope, centerX, centerY, halfW, halfD, projHeight, primaryColor)
            "TABLE_DESK" -> drawTableOrDesk3D(drawScope, centerX, centerY, halfW, halfD, projHeight, primaryColor)
            "BED" -> drawBed3D(drawScope, centerX, centerY, halfW, halfD, projHeight, primaryColor)
            else -> drawShelfOrBox3D(drawScope, centerX, centerY, halfW, halfD, projHeight, primaryColor, isShelf = kind == "SHELF")
        }

        // 3. Label Dimensi & Nama Produk AR
        val badgeCenterY = centerY + halfD - projHeight - 26f
        drawScope.drawRoundRect(
            color = Color(0xE60F172A),
            topLeft = Offset(centerX - 110f, badgeCenterY - 18f),
            size = Size(220f, 36f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        drawScope.drawRoundRect(
            color = Color(0xFFFA5A2A),
            topLeft = Offset(centerX - 110f, badgeCenterY - 18f),
            size = Size(220f, 36f),
            cornerRadius = CornerRadius(10f, 10f),
            style = Stroke(2f)
        )
        val badgePaint = android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 20f
            isAntiAlias = true
            isFakeBoldText = true
            textAlign = android.graphics.Paint.Align.CENTER
        }
        drawScope.drawContext.canvas.nativeCanvas.drawText(
            "${item.name} • ${item.widthCm}×${item.depthCm}cm",
            centerX,
            badgeCenterY + 6f,
            badgePaint
        )

        // 4. Garis Acuan Footprint Lantai
        val footprintPath = Path().apply {
            moveTo(centerX - halfW, centerY + halfD)
            lineTo(centerX + halfW, centerY + halfD)
            lineTo(centerX, centerY - halfD)
            close()
        }
        drawScope.drawPath(
            path = footprintPath,
            color = Color(0xFF06D6A0),
            style = Stroke(width = 2.5f)
        )
    }

    private fun classifyFurnitureKind(item: FurnitureItem): String {
        val text = "${item.name} ${item.type}".lowercase()
        return when {
            text.contains("sofa") || text.contains("chair") || text.contains("kursi") || text.contains("armchair") || text.contains("bench") -> "SOFA_CHAIR"
            text.contains("table") || text.contains("desk") || text.contains("meja") -> "TABLE_DESK"
            text.contains("bed") || text.contains("kasur") || text.contains("ranjang") -> "BED"
            text.contains("shelv") || text.contains("rak") || text.contains("bookcase") || text.contains("kallax") || text.contains("billy") -> "SHELF"
            else -> "BOX"
        }
    }

    private fun drawSofaOrChair3D(
        drawScope: DrawScope,
        cx: Float,
        cy: Float,
        halfW: Float,
        halfD: Float,
        totalH: Float,
        baseColor: Color
    ) {
        val seatH = totalH * 0.45f
        val backH = totalH * 0.95f
        val legH = totalH * 0.14f
        val baseY = cy + halfD - legH

        // Kaki depan kiri & kanan
        drawScope.drawLine(Color(0xFF3E2723), Offset(cx - halfW * 0.85f, baseY), Offset(cx - halfW * 0.85f, cy + halfD), strokeWidth = 6f)
        drawScope.drawLine(Color(0xFF3E2723), Offset(cx + halfW * 0.85f, baseY), Offset(cx + halfW * 0.85f, cy + halfD), strokeWidth = 6f)

        // Sandaran Belakang
        val backPath = Path().apply {
            moveTo(cx - halfW, baseY - seatH)
            lineTo(cx + halfW, baseY - seatH)
            lineTo(cx + halfW, baseY - backH)
            lineTo(cx - halfW, baseY - backH)
            close()
        }
        drawScope.drawPath(backPath, baseColor.copy(alpha = 0.88f))
        drawScope.drawPath(backPath, Color.White.copy(alpha = 0.4f), style = Stroke(2f))

        // Dudukan Depan
        val seatFront = Path().apply {
            moveTo(cx - halfW, baseY)
            lineTo(cx + halfW, baseY)
            lineTo(cx + halfW, baseY - seatH)
            lineTo(cx - halfW, baseY - seatH)
            close()
        }
        drawScope.drawPath(seatFront, baseColor.copy(alpha = 0.78f))
        drawScope.drawPath(seatFront, Color.White.copy(alpha = 0.3f), style = Stroke(2f))

        // Sandaran Tangan Kiri & Kanan
        val armW = (halfW * 0.22f).coerceAtLeast(10f)
        val armH = seatH * 1.45f
        drawScope.drawRect(baseColor.copy(alpha = 0.95f), Offset(cx - halfW, baseY - armH), Size(armW, armH))
        drawScope.drawRect(baseColor.copy(alpha = 0.95f), Offset(cx + halfW - armW, baseY - armH), Size(armW, armH))
    }

    private fun drawTableOrDesk3D(
        drawScope: DrawScope,
        cx: Float,
        cy: Float,
        halfW: Float,
        halfD: Float,
        totalH: Float,
        baseColor: Color
    ) {
        val topY = cy + halfD - totalH
        val slabH = (totalH * 0.16f).coerceIn(8f, 18f)
        val legColor = baseColor.copy(alpha = 0.85f)

        // 4 Kaki Meja
        drawScope.drawLine(legColor, Offset(cx - halfW * 0.85f, topY + slabH), Offset(cx - halfW * 0.85f, cy + halfD), strokeWidth = 7f)
        drawScope.drawLine(legColor, Offset(cx + halfW * 0.85f, topY + slabH), Offset(cx + halfW * 0.85f, cy + halfD), strokeWidth = 7f)
        drawScope.drawLine(legColor.copy(alpha = 0.65f), Offset(cx - halfW * 0.65f, topY + slabH - halfD * 0.6f), Offset(cx - halfW * 0.65f, cy - halfD * 0.3f), strokeWidth = 5f)
        drawScope.drawLine(legColor.copy(alpha = 0.65f), Offset(cx + halfW * 0.65f, topY + slabH - halfD * 0.6f), Offset(cx + halfW * 0.65f, cy - halfD * 0.3f), strokeWidth = 5f)

        // Daun Meja Perspektif
        val topSurface = Path().apply {
            moveTo(cx - halfW, topY)
            lineTo(cx - halfW * 0.72f, topY - halfD)
            lineTo(cx + halfW * 0.72f, topY - halfD)
            lineTo(cx + halfW, topY)
            close()
        }
        drawScope.drawPath(topSurface, baseColor.copy(alpha = 0.95f))
        drawScope.drawPath(topSurface, Color.White.copy(alpha = 0.45f), style = Stroke(2f))

        // Ketebalan Sisi Depan Daun Meja
        drawScope.drawRect(
            color = baseColor.copy(alpha = 0.78f),
            topLeft = Offset(cx - halfW, topY),
            size = Size(halfW * 2f, slabH)
        )
    }

    private fun drawBed3D(
        drawScope: DrawScope,
        cx: Float,
        cy: Float,
        halfW: Float,
        halfD: Float,
        totalH: Float,
        baseColor: Color
    ) {
        val mattressH = totalH * 0.50f
        val headH = totalH * 0.95f
        val baseY = cy + halfD

        // Headboard belakang
        drawScope.drawRect(
            color = baseColor.copy(alpha = 0.92f),
            topLeft = Offset(cx - halfW, baseY - headH),
            size = Size(halfW * 2f, headH - mattressH)
        )

        // Kasur Putih / Sprei lembut
        drawScope.drawRect(
            color = Color(0xFFF8FAFC).copy(alpha = 0.90f),
            topLeft = Offset(cx - halfW * 0.96f, baseY - mattressH),
            size = Size(halfW * 1.92f, mattressH * 0.70f)
        )

        // Rangka Bawah Kayu
        drawScope.drawRect(
            color = baseColor.copy(alpha = 0.85f),
            topLeft = Offset(cx - halfW, baseY - mattressH * 0.32f),
            size = Size(halfW * 2f, mattressH * 0.32f)
        )

        // 2 Bantal
        val pillowW = halfW * 0.65f
        val pillowH = mattressH * 0.32f
        drawScope.drawRoundRect(
            color = Color.White,
            topLeft = Offset(cx - halfW * 0.82f, baseY - mattressH - pillowH * 0.4f),
            size = Size(pillowW, pillowH),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawScope.drawRoundRect(
            color = Color.White,
            topLeft = Offset(cx + halfW * 0.17f, baseY - mattressH - pillowH * 0.4f),
            size = Size(pillowW, pillowH),
            cornerRadius = CornerRadius(8f, 8f)
        )
    }

    private fun drawShelfOrBox3D(
        drawScope: DrawScope,
        cx: Float,
        cy: Float,
        halfW: Float,
        halfD: Float,
        projHeight: Float,
        primaryColor: Color,
        isShelf: Boolean
    ) {
        val frontPath = Path().apply {
            moveTo(cx - halfW, cy + halfD)
            lineTo(cx + halfW, cy + halfD)
            lineTo(cx + halfW, cy + halfD - projHeight)
            lineTo(cx - halfW, cy + halfD - projHeight)
            close()
        }
        drawScope.drawPath(frontPath, primaryColor.copy(alpha = 0.82f))
        drawScope.drawPath(frontPath, Color.White.copy(alpha = 0.35f), style = Stroke(2f))

        val topPath = Path().apply {
            moveTo(cx - halfW, cy + halfD - projHeight)
            lineTo(cx - halfW * 0.75f, cy - halfD - projHeight)
            lineTo(cx + halfW * 0.75f, cy - halfD - projHeight)
            lineTo(cx + halfW, cy + halfD - projHeight)
            close()
        }
        drawScope.drawPath(topPath, primaryColor.copy(alpha = 0.94f))
        drawScope.drawPath(topPath, Color.White.copy(alpha = 0.5f), style = Stroke(2f))

        if (isShelf) {
            // Sekat kotak-kotak rak KALLAX/BILLY
            for (c in 1..2) {
                val xLine = (cx - halfW) + (halfW * 2f / 3f) * c
                drawScope.drawLine(
                    color = Color.Black.copy(alpha = 0.35f),
                    start = Offset(xLine, cy + halfD),
                    end = Offset(xLine, cy + halfD - projHeight),
                    strokeWidth = 3f
                )
            }
            for (r in 1..2) {
                val yLine = (cy + halfD) - (projHeight / 3f) * r
                drawScope.drawLine(
                    color = Color.Black.copy(alpha = 0.35f),
                    start = Offset(cx - halfW, yLine),
                    end = Offset(cx + halfW, yLine),
                    strokeWidth = 3f
                )
            }
        }
    }

    /**
     * Render Penggaris AR 2-Sisi (Sisi 1: Panjang Oranye, Sisi 2: Lebar Teal)
     * lengkap dengan crosshair presisi dan label jarak live.
     */
    private fun renderARRuler(
        drawScope: DrawScope,
        state: ARPreviewState,
        screenWidth: Float,
        screenHeight: Float
    ) {
        // Sisi 1: Panjang (Oranye #FA5A2A)
        renderSingleAxisRuler(
            drawScope = drawScope,
            pA = state.rulerPointA,
            pB = state.rulerPointB,
            distanceM = state.measuredDistanceM,
            prefix = "P",
            axisColor = Color(0xFFFA5A2A),
            screenWidth = screenWidth,
            screenHeight = screenHeight
        )

        // Sisi 2: Lebar (Teal #06D6A0)
        renderSingleAxisRuler(
            drawScope = drawScope,
            pA = state.rulerWidthPointA,
            pB = state.rulerWidthPointB,
            distanceM = state.measuredWidthM,
            prefix = "L",
            axisColor = Color(0xFF06D6A0),
            screenWidth = screenWidth,
            screenHeight = screenHeight
        )
    }

    private fun renderSingleAxisRuler(
        drawScope: DrawScope,
        pA: Pair<Float, Float>?,
        pB: Pair<Float, Float>?,
        distanceM: Double?,
        prefix: String,
        axisColor: Color,
        screenWidth: Float,
        screenHeight: Float
    ) {
        if (pA == null) return
        val posA = Offset(pA.first * screenWidth, pA.second * screenHeight)

        if (pB != null) {
            val posB = Offset(pB.first * screenWidth, pB.second * screenHeight)

            drawScope.drawLine(
                color = Color.Black.copy(alpha = 0.55f),
                start = posA,
                end = posB,
                strokeWidth = 10f
            )
            drawScope.drawLine(
                color = axisColor,
                start = posA,
                end = posB,
                strokeWidth = 5f
            )

            if (distanceM != null && distanceM > 0.0) {
                val midX = (posA.x + posB.x) / 2f
                val midY = (posA.y + posB.y) / 2f - 26f
                val label = "$prefix: $distanceM m"

                drawScope.drawRoundRect(
                    color = Color(0xE60F172A),
                    topLeft = Offset(midX - 72f, midY - 22f),
                    size = Size(144f, 40f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawScope.drawRoundRect(
                    color = axisColor,
                    topLeft = Offset(midX - 72f, midY - 22f),
                    size = Size(144f, 40f),
                    cornerRadius = CornerRadius(14f, 14f),
                    style = Stroke(width = 2.5f)
                )

                val paint = android.graphics.Paint().apply {
                    color = android.graphics.Color.WHITE
                    textSize = 26f
                    isAntiAlias = true
                    isFakeBoldText = true
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                drawScope.drawContext.canvas.nativeCanvas.drawText(
                    label,
                    midX,
                    midY + 8f,
                    paint
                )
            }

            drawPrecisionRulerPin(drawScope, posB, axisColor)
        }

        drawPrecisionRulerPin(drawScope, posA, axisColor)
    }

    private fun drawPrecisionRulerPin(drawScope: DrawScope, center: Offset, pinColor: Color) {
        drawScope.drawCircle(
            color = pinColor.copy(alpha = 0.25f),
            radius = 34f,
            center = center
        )
        drawScope.drawCircle(
            color = Color.White,
            radius = 22f,
            center = center,
            style = Stroke(width = 3f)
        )
        drawScope.drawCircle(
            color = pinColor,
            radius = 14f,
            center = center
        )
        drawScope.drawCircle(
            color = Color.White,
            radius = 4.5f,
            center = center
        )
    }
}
