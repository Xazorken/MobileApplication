package com.tokobangunan.buildcraft.presentation.ar_preview

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.SurfaceType
import com.tokobangunan.buildcraft.domain.calculator.MaterialEstimatorEngine
import com.tokobangunan.buildcraft.domain.model.ARPreviewState
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ARPaintPanel
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ARRulerPill
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ARScrim
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ARSideTools
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ARTilePanel
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ARTopBar
import com.tokobangunan.buildcraft.presentation.ar_preview.components.DetectionPill
import com.tokobangunan.buildcraft.presentation.ar_preview.components.FurnitureActionBar
import com.tokobangunan.buildcraft.presentation.ar_preview.components.FurnitureControlArc
import com.tokobangunan.buildcraft.presentation.ar_preview.components.FurnitureHint
import com.tokobangunan.buildcraft.presentation.ar_preview.components.FurnitureLabelCard
import com.tokobangunan.buildcraft.presentation.ar_preview.components.FurnitureStrip
import com.tokobangunan.buildcraft.presentation.ar_preview.components.GlassPill
import com.tokobangunan.buildcraft.presentation.ar_preview.components.RoomSelectorRow
import com.tokobangunan.buildcraft.presentation.components.AppIcons

/** Ukuran ruang default bila penggaris AR belum dipakai (sama dengan versi lama: 4 × 3 m). */
private const val DEFAULT_LENGTH_M = 4.0
private const val DEFAULT_WIDTH_M = 3.0
private const val DEFAULT_WALL_HEIGHT_M = 3.0

/**
 * Layar AR — Figma 03 (Perabotan) / 04 (Cat Dinding) / 05 (Keramik).
 * Satu layar dengan mode switcher; lapisan kamera + Canvas lama ada di [ARCameraLayer].
 *
 * @param mode mode aktif, di-hoist ke navigasi agar Beranda/Katalog bisa membuka mode tertentu.
 * @param products katalog produk (sumber swatch cat & keramik).
 * @param onAddToDesign simpan material + ukuran ke Desain Ruangan (via Estimator yang sudah ada).
 */
@Composable
fun ARVisualizerScreen(
    viewModel: ARVisualizerViewModel,
    products: List<Product>,
    mode: ARMode,
    onModeChange: (ARMode) -> Unit,
    onBack: () -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenFurniture: (FurnitureItem) -> Unit,
    onAddToDesign: (product: Product, lengthM: Double, widthM: Double, wastePercent: Double) -> Unit,
    onTransferToEstimator: (Product, Double, Double) -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val paints = remember(products) { products.filter { it.isPaint } }
    val tiles = remember(products) { products.filter { it.isTile } }

    // Selaraskan ViewModel dengan mode yang dipilih (memakai fungsi ViewModel yang sudah ada).
    LaunchedEffect(mode, paints.isNotEmpty(), tiles.isNotEmpty(), state.recommendedFurniture.isNotEmpty()) {
        val current = viewModel.uiState.value
        when (mode) {
            ARMode.CAT, ARMode.KERAMIK -> {
                val pool = if (mode == ARMode.CAT) paints else tiles
                viewModel.clearFurniturePlacement()
                viewModel.setAdaptiveDualMode(false)
                viewModel.setSimulationActive(true)
                val keep = current.selectedProduct?.takeIf { p -> pool.any { it.id == p.id } }
                (keep ?: pool.firstOrNull())?.let(viewModel::selectProduct)
            }
            ARMode.PERABOTAN -> if (!current.isFurniturePlacementActive) {
                (current.selectedFurniture ?: current.recommendedFurniture.firstOrNull())
                    ?.let(viewModel::selectFurnitureForARPlacement)
            }
        }
    }

    var sheetExpanded by rememberSaveable { mutableStateOf(true) }
    var showRooms by rememberSaveable { mutableStateOf(false) }
    var tilePattern by rememberSaveable { mutableStateOf(TilePattern.LURUS) }

    Box(Modifier.fillMaxSize()) {
        ARCameraLayer(viewModel = viewModel, state = state)

        ARScrim(top = true, height = 200.dp, modifier = Modifier.align(Alignment.TopCenter))
        if (mode == ARMode.PERABOTAN) {
            ARScrim(top = false, height = 260.dp, modifier = Modifier.align(Alignment.BottomCenter))
        }

        // ── Atas: top bar + status deteksi ──────────────────────────────────────
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ARTopBar(
                mode = mode,
                onModeChange = onModeChange,
                onBack = onBack,
                onCapture = {
                    Toast.makeText(context, "Ambil foto AR belum tersedia", Toast.LENGTH_SHORT).show()
                }
            )
            DetectionPill(
                text = detectionText(state, mode),
                live = state.isTrackingLive || state.isPlaneLocked,
                onClick = if (mode == ARMode.PERABOTAN) ({ showRooms = !showRooms }) else null
            )
            if (mode == ARMode.PERABOTAN && showRooms) {
                RoomSelectorRow(
                    selected = state.detectedRoom,
                    onSelect = {
                        viewModel.setDetectedRoom(it)
                        showRooms = false
                    }
                )
            }
        }

        when (mode) {
            ARMode.CAT, ARMode.KERAMIK -> MaterialModeOverlay(
                mode = mode,
                state = state,
                viewModel = viewModel,
                paints = paints,
                tiles = tiles,
                tilePattern = tilePattern,
                onTilePatternChange = { tilePattern = it },
                sheetExpanded = sheetExpanded,
                onToggleSheet = { sheetExpanded = !sheetExpanded },
                onOpenCatalog = onOpenCatalog,
                onAddToDesign = onAddToDesign,
                onTransferToEstimator = onTransferToEstimator,
            )

            ARMode.PERABOTAN -> FurnitureModeOverlay(
                state = state,
                viewModel = viewModel,
                onToggleRooms = { showRooms = !showRooms },
                onOpenFurniture = onOpenFurniture,
                onAddedToCart = {
                    Toast.makeText(context, "Ditambahkan ke keranjang", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}

private fun detectionText(state: ARPreviewState, mode: ARMode): String {
    val pct = (state.detectedPlaneConfidence * 100).toInt()
    return when {
        mode == ARMode.PERABOTAN ->
            "${state.detectedRoom.displayName} • ${(state.detectedRoomConfidence * 100).toInt()}% cocok"
        state.isPlaneLocked -> "Bidang dikunci"
        state.isTrackingLive ->
            "${if (state.surfaceType == SurfaceType.LANTAI) "Lantai" else "Dinding"} terdeteksi • $pct%"
        else -> "Arahkan kamera ke ${if (mode == ARMode.KERAMIK) "lantai" else "dinding"}"
    }
}

/** Mode Cat & Keramik: alat samping, badge keramik, penggaris, dan bottom sheet material. */
@Composable
private fun androidx.compose.foundation.layout.BoxScope.MaterialModeOverlay(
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
) {
    val lengthM = state.measuredDistanceM?.takeIf { it > 0 } ?: DEFAULT_LENGTH_M
    val widthM = state.measuredWidthM?.takeIf { it > 0 } ?: DEFAULT_WIDTH_M
    val isMeasured = (state.measuredDistanceM ?: 0.0) > 0 && (state.measuredWidthM ?: 0.0) > 0
    val selected = state.selectedProduct?.takeIf { if (mode == ARMode.CAT) it.isPaint else it.isTile }

    // Estimasi memakai MaterialEstimatorEngine yang sudah ada (tanpa mengubah logikanya).
    val estimate = remember(selected, lengthM, widthM, tilePattern, mode) {
        selected?.let {
            if (mode == ARMode.CAT) {
                MaterialEstimatorEngine.calculatePaint(it, lengthM, widthM, DEFAULT_WALL_HEIGHT_M)
            } else {
                MaterialEstimatorEngine.calculateTile(it, lengthM, widthM, wastePercentage = tilePattern.wastePercent)
            }
        }
    }

    Column(
        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Badge keramik (kiri) + alat kamera (kanan), ditumpuk di atas sheet agar tidak bertabrakan
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            if (mode == ARMode.KERAMIK) {
                GlassPill(
                    text = "${state.tileWidthCm} × ${state.tileLengthCm} cm • Pola ${tilePattern.label.lowercase()} • " +
                        "Nat ${state.groutWidthMm.toDouble().fmt1().removeSuffix(",0")} mm",
                    icon = AppIcons.Tiles,
                    modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            ARSideTools(
                splitActive = state.isSplitCompareActive,
                onToggleSplit = viewModel::toggleSplitCompare,
                planeLocked = state.isPlaneLocked,
                onTogglePlaneLock = viewModel::togglePlaneLock,
                cameraHeightM = state.cameraHeightM,
                onCycleCameraHeight = viewModel::cycleCameraHeight,
            )
        }
        ARRulerPill(
            lengthM = state.measuredDistanceM,
            widthM = state.measuredWidthM,
            activeAxis = state.activeRulerAxis,
            onToggleAxis = { viewModel.setActiveRulerAxis(if (state.activeRulerAxis == 1) 2 else 1) },
            onReset = viewModel::resetRuler,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(4.dp))

        val openEstimator = { selected?.let { onTransferToEstimator(it, widthM, lengthM) } ?: Unit }
        val addToDesign = {
            selected?.let { onAddToDesign(it, lengthM, widthM, tilePattern.wastePercent) } ?: Unit
        }
        if (mode == ARMode.CAT) {
            ARPaintPanel(
                paints = paints,
                selected = selected,
                onSelect = viewModel::selectProduct,
                estimate = estimate,
                isMeasured = isMeasured,
                expanded = sheetExpanded,
                onToggleExpanded = onToggleSheet,
                onSeeAll = onOpenCatalog,
                onOpenEstimator = openEstimator,
                onAddToDesign = addToDesign,
            )
        } else {
            ARTilePanel(
                tiles = tiles,
                selected = selected,
                onSelect = viewModel::selectProduct,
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
            )
        }
    }
}

/** Mode Perabotan: label produk, dimensi, busur kontrol, deretan perabot, aksi bawah. */
@Composable
private fun androidx.compose.foundation.layout.BoxScope.FurnitureModeOverlay(
    state: ARPreviewState,
    viewModel: ARVisualizerViewModel,
    onToggleRooms: () -> Unit,
    onOpenFurniture: (FurnitureItem) -> Unit,
    onAddedToCart: () -> Unit,
) {
    val item = state.selectedFurniture
    val placed = state.isFurniturePlacementActive && item != null

    if (placed && item != null) {
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 16.dp, top = 140.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FurnitureLabelCard(item)
            GlassPill(
                text = "${item.widthCm} × ${item.depthCm} × ${item.heightCm} cm • skala asli",
                icon = AppIcons.Ruler
            )
        }
        FurnitureControlArc(
            onRotate = { viewModel.rotateVirtualFurniture(45f) },
            onRecenter = { viewModel.moveVirtualFurniture(0.5f, 0.72f) },
            planeLocked = state.isPlaneLocked,
            onTogglePlaneLock = viewModel::togglePlaneLock,
        )
    }

    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FurnitureHint(
            when {
                state.recommendedFurniture.isEmpty() -> "Memuat rekomendasi perabot…"
                placed -> "Ketuk lantai untuk menaruh • seret untuk memindah"
                else -> "Pilih perabot di bawah untuk dicoba di ruanganmu"
            }
        )
        FurnitureStrip(
            items = state.recommendedFurniture,
            selectedId = item?.id?.takeIf { placed },
            onSelect = viewModel::selectFurnitureForARPlacement,
            onOpenDetail = item?.let { { onOpenFurniture(it) } }
        )
        Spacer(Modifier.height(8.dp))
        FurnitureActionBar(
            hasPlacement = placed,
            onRemove = viewModel::clearFurniturePlacement,
            onConfirm = {
                item?.let {
                    viewModel.addFurnitureToCart(it)
                    onAddedToCart()
                }
            },
            onAddMore = onToggleRooms,
            modifier = Modifier.padding(horizontal = 40.dp)
        )
    }

}
