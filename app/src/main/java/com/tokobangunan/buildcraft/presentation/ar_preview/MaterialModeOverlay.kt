package com.tokobangunan.buildcraft.presentation.ar_preview

import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.tokobangunan.buildcraft.presentation.stores.StoreFilter
import com.tokobangunan.buildcraft.presentation.stores.PurchaseLinksSheet
import com.tokobangunan.buildcraft.domain.store.StoreKind
import com.tokobangunan.buildcraft.domain.store.PurchaseLinkBuilder
import com.tokobangunan.buildcraft.domain.store.NearbyStore
import com.tokobangunan.buildcraft.presentation.ar_preview.components.TileArControls
import com.tokobangunan.buildcraft.presentation.ar_preview.components.PaintArControls
import com.tokobangunan.buildcraft.domain.model.ManualWallStep
import com.tokobangunan.buildcraft.domain.ar.SurfaceFinishMath
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.domain.calculator.MaterialEstimatorEngine
import com.tokobangunan.buildcraft.domain.model.ARPreviewState
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ARPaintPanel
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ARRulerPill
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ARSideTools
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ARTilePanel
import com.tokobangunan.buildcraft.presentation.ar_preview.components.CameraHeightButton
import com.tokobangunan.buildcraft.presentation.ar_preview.components.GlassPill
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ManualWallButton
import com.tokobangunan.buildcraft.presentation.components.AppIcons

// Fase 7: dipisah dari ARVisualizerScreen.kt (panel Cat & Keramik: PaintPanel/TilePanel + kontrol AR).
/** Mode Cat & Keramik: alat samping, badge keramik, penggaris, dan bottom sheet material. */
@Composable
internal fun BoxScope.MaterialModeOverlay(
    mode: ARMode,
    state: ARPreviewState,
    viewModel: ARVisualizerViewModel,
    paints: List<Product>,
    tiles: List<Product>,
    tilePattern: TilePattern,
    onTilePatternChange: (TilePattern) -> Unit,
    sheetExpanded: Boolean,
    onToggleSheet: () -> Unit,
    onOpenCatalog: () -> Unit,
    onAddToDesign: (Product, Double, Double, Double) -> Unit,
    onTransferToEstimator: (Product, Double, Double) -> Unit,
    arCore: Boolean,
    onHeightChanged: (Int) -> Unit,
    surfaceFinish: SurfaceFinishController,
    onTransferArArea: (Product, Double, String, Double?) -> Unit,
    onAddArDesign: (List<Pair<Product, Double>>, Double?, String) -> Unit,
    nearbyStores: List<NearbyStore>,
    onNeedStores: (StoreKind) -> Unit,
    onOpenStores: (StoreFilter) -> Unit,
) {
    val lengthM = state.measuredDistanceM?.takeIf { it > 0 } ?: DEFAULT_LENGTH_M
    val widthM = state.measuredWidthM?.takeIf { it > 0 } ?: DEFAULT_WIDTH_M
    val isMeasured = (state.measuredDistanceM ?: 0.0) > 0 && (state.measuredWidthM ?: 0.0) > 0
    val selected = state.selectedProduct?.takeIf { if (mode == ARMode.CAT) it.isPaint else it.isTile }
    var buyProduct by remember { mutableStateOf<Product?>(null) }
    val haptic = LocalHapticFeedback.current
    val onBuy: () -> Unit = {
        selected?.let {
            buyProduct = it
            onNeedStores(StoreKind.BAHAN)
        }
    }

    // Luas terukur ARCore: dinding yang dicat dengan warna terpilih / lantai yang dipasangi keramik.
    val manualWallArea = if (state.arSession.manualWallStep == ManualWallStep.DONE) {
        (state.arSession.manualWallWidthM ?: 0f) * surfaceFinish.wallHeightM
    } else 0f
    val paintedAreas = if (arCore) surfaceFinish.paintedAreaByProduct(manualWallArea) else emptyMap()
    val wallsForSelected = surfaceFinish.wallPaint.count { it.value == selected?.id }
    val arArea: Double? = when {
        !arCore || selected == null -> null
        mode == ARMode.CAT -> paintedAreas[selected.id]?.toDouble()?.takeIf { it >= MIN_AR_AREA_M2 }
        else -> surfaceFinish.floorAreaM2.toDouble().takeIf { surfaceFinish.tileAnchor != null && it >= MIN_AR_AREA_M2 }
    }
    val arAreaLabel = if (mode == ARMode.CAT) "$wallsForSelected dinding dicat di AR" else "lantai terdeteksi AR"
    // Keramik persegi tidak bisa herringbone → kembali ke pola lurus.
    LaunchedEffect(selected?.id, tilePattern) {
        if (mode == ARMode.KERAMIK && tilePattern == TilePattern.HERRINGBONE && selected != null &&
            !SurfaceFinishMath.supportsHerringbone(selected.tileDimensionWidthCm ?: 0, selected.tileDimensionLengthCm ?: 0)
        ) onTilePatternChange(TilePattern.LURUS)
    }

    // Estimasi: luas AR bila ada (liter/keping dari data resmi), selain itu ukuran ruangan.
    val estimate = remember(selected, lengthM, widthM, tilePattern, mode, arArea) {
        selected?.let {
            if (arArea != null) {
                if (mode == ARMode.CAT) {
                    MaterialEstimatorEngine.calculatePaintForArea(it, arArea, areaSource = arAreaLabel)
                } else {
                    MaterialEstimatorEngine.calculateTileForArea(it, arArea, tilePattern.wastePercent, areaSource = arAreaLabel)
                }
            } else if (mode == ARMode.CAT) {
                MaterialEstimatorEngine.calculatePaint(it, lengthM, widthM, DEFAULT_WALL_HEIGHT_M)
            } else {
                MaterialEstimatorEngine.calculateTile(it, lengthM, widthM, wastePercentage = tilePattern.wastePercent)
            }
        }
    }

    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .onSizeChanged { onHeightChanged(it.height) },
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Badge keramik (kiri) + alat kamera (kanan), ditumpuk di atas sheet agar tidak bertabrakan
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            if (mode == ARMode.KERAMIK) {
                GlassPill(
                    text = "${selected?.tileSizeLabel ?: "${state.tileWidthCm}×${state.tileLengthCm}"} cm • " +
                        "Pola ${tilePattern.label.lowercase()} • " +
                        "Nat ${state.groutWidthMm.toDouble().fmt1().removeSuffix(",0")} mm" +
                        if (selected != null && selected.textureAsset == null) " • tekstur ilustrasi" else "",
                    icon = AppIcons.Tiles,
                    modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (arCore && mode == ARMode.CAT) {
                    ManualWallButton(
                        step = state.arSession.manualWallStep,
                        onStart = viewModel::startManualWall,
                        onRemove = viewModel::cancelManualWall,
                    )
                    // Tanpa lantai terdeteksi, kaki dinding dihitung dari tinggi HP ini.
                    CameraHeightButton(
                        cameraHeightM = state.cameraHeightM,
                        onClick = viewModel::cycleCameraHeight,
                    )
                }
                EngineSwitch(state, viewModel)
                // Alat lama (before/after, kunci bidang, tinggi HP) bekerja pada overlay Canvas,
                // jadi hanya tampil di mode klasik.
                if (!arCore) {
                    ARSideTools(
                        splitActive = state.isSplitCompareActive,
                        onToggleSplit = viewModel::toggleSplitCompare,
                        planeLocked = state.isPlaneLocked,
                        onTogglePlaneLock = viewModel::togglePlaneLock,
                        cameraHeightM = state.cameraHeightM,
                        onCycleCameraHeight = viewModel::cycleCameraHeight,
                    )
                }
            }
        }
        // Penggaris seret di layar memakai overlay Canvas → hanya di mode klasik.
        if (!arCore) {
            ARRulerPill(
                lengthM = state.measuredDistanceM,
                widthM = state.measuredWidthM,
                activeAxis = state.activeRulerAxis,
                onToggleAxis = { viewModel.setActiveRulerAxis(if (state.activeRulerAxis == 1) 2 else 1) },
                onReset = viewModel::resetRuler,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        Spacer(Modifier.height(4.dp))

        val waste = if (mode == ARMode.KERAMIK) tilePattern.wastePercent else null
        val openEstimator = {
            selected?.let { p ->
                if (arArea != null) onTransferArArea(p, arArea, arAreaLabel, waste) else onTransferToEstimator(p, widthM, lengthM)
            } ?: Unit
        }
        val addToDesign = {
            selected?.let { p ->
                when {
                    arCore && mode == ARMode.CAT && paintedAreas.isNotEmpty() -> {
                        // Semua dinding yang dicat (accent wall = warna berbeda) masuk sebagai baris terpisah.
                        val lines = paintedAreas.mapNotNull { (id, area) ->
                            paints.firstOrNull { it.id == id }?.let { it to area.toDouble() }
                        }
                        onAddArDesign(lines, null, "${surfaceFinish.wallPaint.size} dinding dicat di AR")
                    }
                    arArea != null -> onAddArDesign(listOf(p to arArea), waste, arAreaLabel)
                    else -> onAddToDesign(p, lengthM, widthM, tilePattern.wastePercent)
                }
            } ?: Unit
        }
        if (mode == ARMode.CAT) {
            val selectedWall = surfaceFinish.selectedWall
            val selectedWallLabel = selectedWall?.let { key ->
                val product = paints.firstOrNull { it.id == surfaceFinish.wallPaint[key] }
                val area = if (key == MANUAL_WALL_KEY) manualWallArea else surfaceFinish.wallAreas[key] ?: 0f
                val size = surfaceFinish.wallSizes[key]?.let { (w, h) -> "${w.toDouble().fmt1()} × ${h.toDouble().fmt1()} m = " } ?: ""
                product?.let { "${it.paintColourName()} • $size${area.toDouble().fmt1()} m²" + if (key == MANUAL_WALL_KEY) " (manual)" else "" }
            }
            ARPaintPanel(
                paints = paints,
                selected = selected,
                onSelect = { p ->
                    viewModel.selectProduct(p)
                    // Dinding terpilih ikut berganti warna (accent wall).
                    if (arCore) surfaceFinish.selectedWall?.let {
                        surfaceFinish.assignPaint(it, p.id)
                        // Fase 7: haptic saat material diterapkan ke dinding terpilih.
                        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    }
                },
                finishPreview = if (arCore) surfaceFinish.finishPreview else null,
                onFinishPreview = if (arCore) ({ surfaceFinish.finishPreview = it }) else null,
                arControls = if (arCore) {
                    {
                        PaintArControls(
                            paintedWalls = surfaceFinish.wallPaint.size,
                            selectedWallLabel = selectedWallLabel,
                            onRemoveSelectedWall = { selectedWall?.let(surfaceFinish::removePaint) },
                            onClearAll = surfaceFinish::clearPaint,
                            opacity = state.opacity,
                            onOpacityChange = viewModel::setOpacity,
                            onComparingChange = { surfaceFinish.comparing = it },
                            // Dinding manual juga mengikuti tinggi ini (mis. dinding booth ±2,5 m).
                            showWallHeight = surfaceFinish.wallPaint.isNotEmpty(),
                            wallHeightM = surfaceFinish.wallHeightM,
                            onWallHeightChange = { surfaceFinish.wallHeightM = it },
                            realistic = surfaceFinish.realisticPaint,
                            onRealisticChange = { surfaceFinish.realisticPaint = it },
                        )
                    }
                } else null,
                estimate = estimate,
                isMeasured = isMeasured,
                expanded = sheetExpanded,
                onToggleExpanded = onToggleSheet,
                onSeeAll = onOpenCatalog,
                onOpenEstimator = openEstimator,
                onAddToDesign = addToDesign,
                onBuy = onBuy,
            )
        } else {
            ARTilePanel(
                tiles = tiles,
                selected = selected,
                onSelect = viewModel::selectProduct,
                arControls = if (arCore) {
                    {
                        TileArControls(
                            hasOrigin = surfaceFinish.tileAnchor != null,
                            gridMessage = gridMessageFor(surfaceFinish, selected),
                            groutMm = state.groutWidthMm,
                            onGroutChange = viewModel::setGroutWidth,
                            groutColor = surfaceFinish.groutColor,
                            onGroutColorChange = { surfaceFinish.groutColor = it },
                            onResetOrigin = surfaceFinish::clearTiles,
                            onComparingChange = { surfaceFinish.comparing = it },
                        )
                    }
                } else null,
                pattern = tilePattern,
                onPatternChange = onTilePatternChange,
                groutMm = state.groutWidthMm,
                estimate = estimate,
                isMeasured = isMeasured,
                expanded = sheetExpanded,
                onToggleExpanded = onToggleSheet,
                onOpenCatalog = onOpenCatalog,
                onOpenEstimator = openEstimator,
                onAddToDesign = addToDesign,
                onBuy = onBuy,
            )
        }
    }

    buyProduct?.let { product ->
        PurchaseLinksSheet(
            productName = product.name,
            links = PurchaseLinkBuilder.rank(PurchaseLinkBuilder.forProduct(product), nearbyStores),
            hasNearbyData = nearbyStores.any { it.chain != null },
            onOpenStores = { onOpenStores(StoreFilter.BAHAN) },
            onDismiss = { buyProduct = null },
        )
    }
}
