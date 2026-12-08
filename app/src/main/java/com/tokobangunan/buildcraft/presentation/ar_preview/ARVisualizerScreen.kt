package com.tokobangunan.buildcraft.presentation.ar_preview

import kotlin.math.abs
import com.tokobangunan.buildcraft.presentation.ar_preview.components.TileArControls
import com.tokobangunan.buildcraft.presentation.ar_preview.components.PaintArControls
import com.tokobangunan.buildcraft.domain.model.ManualWallStep
import com.tokobangunan.buildcraft.domain.ar.SurfaceFinishMath
import com.tokobangunan.buildcraft.domain.ar.ManualWallGeometry
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.SurfaceType
import com.tokobangunan.buildcraft.domain.calculator.MaterialEstimatorEngine
import com.tokobangunan.buildcraft.domain.model.ARPreviewState
import com.tokobangunan.buildcraft.domain.model.ArEngine
import com.tokobangunan.buildcraft.domain.model.ArFallbackReason
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ARPaintPanel
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ARRulerPill
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ARScrim
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ARSideTools
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ARTilePanel
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ARTopBar
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ArCoreIntroNotice
import com.tokobangunan.buildcraft.presentation.ar_preview.components.CameraHeightButton
import com.tokobangunan.buildcraft.presentation.ar_preview.components.WallNotFoundNotice
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ArEngineSwitch
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ArModeSuggestionRow
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ArNoticeCard
import com.tokobangunan.buildcraft.presentation.ar_preview.components.DetectionPill
import com.tokobangunan.buildcraft.presentation.ar_preview.components.FurnitureActionBar
import com.tokobangunan.buildcraft.presentation.ar_preview.components.FurnitureControlArc
import com.tokobangunan.buildcraft.presentation.ar_preview.components.FurnitureHint
import com.tokobangunan.buildcraft.presentation.ar_preview.components.FurnitureLabelCard
import com.tokobangunan.buildcraft.presentation.ar_preview.components.FurnitureModelState
import com.tokobangunan.buildcraft.presentation.ar_preview.components.FurniturePickerPanel
import com.tokobangunan.buildcraft.presentation.ar_preview.components.PlacedFurnitureControls
import com.tokobangunan.buildcraft.presentation.ar_preview.components.PlacedFurnitureSummary
import com.tokobangunan.buildcraft.presentation.ar_preview.components.FurnitureStrip
import com.tokobangunan.buildcraft.presentation.ar_preview.components.GlassPill
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ManualWallButton
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ManualWallGuide
import com.tokobangunan.buildcraft.presentation.ar_preview.components.RoomSelectorRow
import com.tokobangunan.buildcraft.presentation.ar_preview.components.fallbackNotice
import com.tokobangunan.buildcraft.presentation.components.AppIcons
import com.tokobangunan.buildcraft.presentation.components.displayName

/** Ukuran ruang default bila penggaris AR belum dipakai (sama dengan versi lama: 4 × 3 m). */
private const val DEFAULT_LENGTH_M = 4.0
private const val DEFAULT_WIDTH_M = 3.0
private const val DEFAULT_WALL_HEIGHT_M = 3.0

/**
 * Layar AR — Figma 03 (Perabotan) / 04 (Cat Dinding) / 05 (Keramik).
 * Satu layar dengan pemilih mode 3 aset. Kamera & permukaan ada di [ArSurfaceLayer]:
 * ARSceneView (ARCore) bila tersedia, atau mode klasik CameraX + Canvas ([ARCameraLayer]).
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
    /** Luas dari AR → Estimator: (produk, luas m², keterangan, cadangan % keramik / null cat). */
    onTransferArArea: (Product, Double, String, Double?) -> Unit = { _, _, _, _ -> },
    /** Simpan hasil AR ke Desain Ruangan: tiap (produk, luas m²), cadangan %, keterangan. */
    onAddArDesign: (List<Pair<Product, Double>>, Double?, String) -> Unit = { _, _, _ -> },
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val density = LocalDensity.current
    // Cek dukungan ARCore tiap layar dibuka; hasilnya menentukan state.arSession.engine.
    val arInstaller = rememberArCoreInstaller(viewModel)
    val session = state.arSession
    val arCore = session.engine == ArEngine.ARCORE

    val paints = remember(products) { products.filter { it.isPaint } }
    val tiles = remember(products) { products.filter { it.isTile } }

    // Perabot 3D yang ditaruh di ARSceneView: anchor & status model hidup selama layar ini terbuka.
    val furnitureScene = remember { FurnitureSceneController() }
    // Cat dinding & keramik lantai di ARSceneView (Fase 4–5).
    val surfaceFinish = remember { SurfaceFinishController() }

    // Skor perabot memakai cat & keramik terakhir yang dipilih → hitung ulang saat masuk mode Perabotan.
    LaunchedEffect(mode) {
        if (mode == ARMode.PERABOTAN) viewModel.refreshRecommendations()
    }

    // Selaraskan ViewModel dengan mode yang dipilih (memakai fungsi ViewModel yang sudah ada).
    LaunchedEffect(mode, arCore, paints.isNotEmpty(), tiles.isNotEmpty(), state.recommendedFurniture.isNotEmpty()) {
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
            // ARCore: perabot pertama langsung siap ditaruh dengan satu ketukan di lantai.
            ARMode.PERABOTAN -> if (arCore) {
                if (current.armedFurniture == null && current.placedFurniture.isEmpty()) {
                    (current.selectedFurniture ?: current.recommendedFurniture.firstOrNull())?.let(viewModel::armFurniture)
                }
            } else if (!current.isFurniturePlacementActive) {
                (current.selectedFurniture ?: current.recommendedFurniture.firstOrNull())
                    ?.let(viewModel::selectFurnitureForARPlacement)
            }
        }
    }

    // Dinding manual milik mode Cat: pindah mode membatalkan pemilihan titik (dinding jadi tetap ada).
    LaunchedEffect(mode) {
        if (mode != ARMode.CAT && viewModel.uiState.value.arSession.manualWallStep.isPicking) {
            viewModel.cancelManualWall()
        }
    }
    // Tombol kembali sistem membatalkan pemilihan titik dulu, bukan langsung menutup layar.
    BackHandler(enabled = session.manualWallStep.isPicking) { viewModel.cancelManualWall() }

    var sheetExpanded by rememberSaveable { mutableStateOf(true) }
    var showRooms by rememberSaveable { mutableStateOf(false) }
    val tilePattern = surfaceFinish.tilePattern
    var isCoaching by remember { mutableStateOf(false) }
    var dismissedFallback by rememberSaveable { mutableStateOf<ArFallbackReason?>(null) }
    var arIntroDismissed by rememberSaveable { mutableStateOf(false) }
    var dismissedSuggestion by rememberSaveable { mutableStateOf<SurfaceType?>(null) }
    var wallHelpDismissed by rememberSaveable { mutableStateOf(false) }

    // Tinggi kontrol atas/bawah → ruang untuk kartu coaching SceneView agar tidak tertutup.
    var topChromePx by remember { mutableIntStateOf(0) }
    var bottomChromePx by remember { mutableIntStateOf(0) }
    val chromePadding = with(density) {
        PaddingValues(top = topChromePx.toDp() + 8.dp, bottom = bottomChromePx.toDp())
    }

    Box(Modifier.fillMaxSize()) {
        ArSurfaceLayer(
            viewModel = viewModel,
            state = state,
            mode = mode,
            chromePadding = chromePadding,
            furniture = furnitureScene,
            surfaces = surfaceFinish,
            paints = paints,
            onCoachingChanged = { isCoaching = it },
        )

        ARScrim(top = true, height = 200.dp, modifier = Modifier.align(Alignment.TopCenter))
        if (mode == ARMode.PERABOTAN) {
            ARScrim(top = false, height = if (arCore) 380.dp else 260.dp, modifier = Modifier.align(Alignment.BottomCenter))
        }

        // ── Atas: top bar + status deteksi ──────────────────────────────────────
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 8.dp)
                .onSizeChanged { topChromePx = it.height },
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
            // Selama kartu coaching SceneView tampil, pill status disembunyikan agar pesannya tidak dobel.
            if (!(arCore && isCoaching)) {
                DetectionPill(
                    text = if (arCore) {
                        arDetectionText(
                            session = session,
                            mode = mode,
                            roomName = state.detectedRoom.displayName.takeIf { mode == ARMode.PERABOTAN },
                        )
                    } else {
                        detectionText(state, mode)
                    },
                    live = if (arCore) arDetectionLive(session) else state.isTrackingLive || state.isPlaneLocked,
                    onClick = if (mode == ARMode.PERABOTAN) ({ showRooms = !showRooms }) else null
                )
            }
            if (mode == ARMode.PERABOTAN && showRooms) {
                RoomSelectorRow(
                    selected = state.detectedRoom,
                    onSelect = {
                        viewModel.setDetectedRoom(it)
                        showRooms = false
                    }
                )
            }

            // Satu kartu status sekaligus, urut prioritas.
            val fallback = fallbackNotice(session.fallbackReason)
                ?.takeIf { session.engine == ArEngine.KLASIK && dismissedFallback != session.fallbackReason }
            val inView = session.surfaces.inView
            val suggestions = if (inView != null && inView != dismissedSuggestion) suggestedModes(mode, inView) else emptyList()
            when {
                arCore && mode == ARMode.CAT && session.manualWallStep.isPicking -> ManualWallGuide(
                    step = session.manualWallStep,
                    issue = session.manualWallIssue,
                    canFinish = session.manualWallWidthM != null,
                    onFinish = viewModel::finishManualWall,
                    onCancel = viewModel::cancelManualWall,
                )
                fallback != null -> ArNoticeCard(
                    notice = fallback,
                    onPrimary = {
                        if (session.fallbackReason == ArFallbackReason.CHECK_FAILED) arInstaller.recheck()
                        else arInstaller.requestInstall()
                    },
                    onSecondary = { dismissedFallback = session.fallbackReason },
                )
                // Dinding tak kunjung terdeteksi (umumnya dinding polos) → tawarkan dinding manual.
                !isCoaching && !wallHelpDismissed && shouldOfferManualWall(session, mode) -> ArNoticeCard(
                    notice = WallNotFoundNotice,
                    onPrimary = viewModel::startManualWall,
                    onSecondary = { wallHelpDismissed = true },
                )
                arCore && !isCoaching && !arIntroDismissed -> ArNoticeCard(
                    notice = ArCoreIntroNotice,
                    onPrimary = {
                        arIntroDismissed = true
                        viewModel.useClassicArMode()
                    },
                    onSecondary = { arIntroDismissed = true },
                )
                arCore && !isCoaching && inView != null && suggestions.isNotEmpty() -> ArModeSuggestionRow(
                    surfaceLabel = surfaceLabel(inView),
                    modes = suggestions,
                    onSelect = onModeChange,
                    onDismiss = { dismissedSuggestion = inView },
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
                onTilePatternChange = { surfaceFinish.tilePattern = it },
                surfaceFinish = surfaceFinish,
                onTransferArArea = onTransferArArea,
                onAddArDesign = onAddArDesign,
                sheetExpanded = sheetExpanded,
                onToggleSheet = { sheetExpanded = !sheetExpanded },
                onOpenCatalog = onOpenCatalog,
                onAddToDesign = onAddToDesign,
                onTransferToEstimator = onTransferToEstimator,
                arCore = arCore,
                onHeightChanged = { bottomChromePx = it },
            )

            ARMode.PERABOTAN -> if (arCore) {
                ArFurnitureOverlay(
                    state = state,
                    viewModel = viewModel,
                    furniture = furnitureScene,
                    onOpenFurniture = onOpenFurniture,
                    onAddedToCart = {
                        Toast.makeText(context, "Ditambahkan ke keranjang", Toast.LENGTH_SHORT).show()
                    },
                    onHeightChanged = { bottomChromePx = it },
                )
            } else FurnitureModeOverlay(
                state = state,
                viewModel = viewModel,
                arCore = arCore,
                onToggleRooms = { showRooms = !showRooms },
                onOpenFurniture = onOpenFurniture,
                onAddedToCart = {
                    Toast.makeText(context, "Ditambahkan ke keranjang", Toast.LENGTH_SHORT).show()
                },
                onHeightChanged = { bottomChromePx = it },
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

/**
 * Tombol ganti mesin AR: di mode AR → "Mode klasik"; di mode klasik → "Mode AR" (hanya bila
 * ARCore siap di perangkat ini).
 */
@Composable
private fun EngineSwitch(state: ARPreviewState, viewModel: ARVisualizerViewModel) {
    val session = state.arSession
    when {
        session.engine == ArEngine.ARCORE -> ArEngineSwitch(arActive = true, onClick = viewModel::useClassicArMode)
        session.isArCoreReady -> ArEngineSwitch(arActive = false, onClick = viewModel::useArCoreMode)
    }
}

/** Mode Cat & Keramik: alat samping, badge keramik, penggaris, dan bottom sheet material. */
@Composable
private fun BoxScope.MaterialModeOverlay(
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
) {
    val lengthM = state.measuredDistanceM?.takeIf { it > 0 } ?: DEFAULT_LENGTH_M
    val widthM = state.measuredWidthM?.takeIf { it > 0 } ?: DEFAULT_WIDTH_M
    val isMeasured = (state.measuredDistanceM ?: 0.0) > 0 && (state.measuredWidthM ?: 0.0) > 0
    val selected = state.selectedProduct?.takeIf { if (mode == ARMode.CAT) it.isPaint else it.isTile }

    // Luas terukur ARCore: dinding yang dicat dengan warna terpilih / lantai yang dipasangi keramik.
    val manualWallArea = if (state.arSession.manualWallStep == ManualWallStep.DONE) {
        (state.arSession.manualWallWidthM ?: 0f) * ManualWallGeometry.DEFAULT_HEIGHT_M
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
                    if (arCore) surfaceFinish.selectedWall?.let { surfaceFinish.assignPaint(it, p.id) }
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
                            showWallHeight = surfaceFinish.wallPaint.keys.any { it != MANUAL_WALL_KEY },
                            wallHeightM = surfaceFinish.wallHeightM,
                            onWallHeightChange = { surfaceFinish.wallHeightM = it },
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
            )
        }
    }
}

/**
 * Mode Perabotan dengan ARCore (Fase 3): pilih perabot → ketuk lantai/dinding → model 3D skala 1:1.
 * Perabot terpilih bisa diseret, diputar (dua jari atau tombol 15°), diduplikat, dan dihapus.
 */
@Composable
private fun BoxScope.ArFurnitureOverlay(
    state: ARPreviewState,
    viewModel: ARVisualizerViewModel,
    furniture: FurnitureSceneController,
    onOpenFurniture: (FurnitureItem) -> Unit,
    onAddedToCart: () -> Unit,
    onHeightChanged: (Int) -> Unit,
) {
    val context = LocalContext.current
    val selected = state.placedFurniture.firstOrNull { it.instanceId == state.selectedPlacementId }
    val armed = state.armedFurniture

    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .onSizeChanged { onHeightChanged(it.height) }
            .navigationBarsPadding()
            .padding(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.End
        ) {
            EngineSwitch(state, viewModel)
        }
        FurnitureHint(
            when {
                state.furniturePlacementIssue != null -> state.furniturePlacementIssue
                armed != null && armed.category.mountsOnWall ->
                    "Ketuk dinding untuk memasang ${armed.displayName()}"
                armed != null && !state.arSession.floorFound ->
                    "Arahkan kamera ke lantai (titik putih), lalu ketuk untuk menaruh ${armed.displayName()}"
                armed != null -> "Ketuk lantai untuk menaruh ${armed.displayName()}"
                selected != null && selected.item.category.mountsOnWall -> "Seret untuk menggeser di dinding"
                selected != null -> "Seret untuk memindah • putar dengan dua jari • ukuran terkunci 1:1"
                else -> "Pilih perabot di bawah, lalu ketuk lantai"
            }
        )
        if (selected != null) {
            val anchored = selected.instanceId in furniture.anchors
            PlacedFurnitureControls(
                placed = selected,
                modelState = when (furniture.modelStatus[selected.instanceId]) {
                    ModelStatus.READY -> FurnitureModelState.READY
                    ModelStatus.FAILED -> FurnitureModelState.MISSING
                    ModelStatus.LOADING, null -> FurnitureModelState.LOADING
                },
                anchored = anchored,
                onRotate = { viewModel.rotatePlacement(selected.instanceId, it) },
                onDuplicate = {
                    if (anchored) viewModel.duplicatePlacement(selected.instanceId)
                    else Toast.makeText(context, "Taruh perabot ini dulu sebelum menduplikat", Toast.LENGTH_SHORT).show()
                },
                onDelete = { viewModel.removePlacement(selected.instanceId) },
                onAddToCart = {
                    if (viewModel.addFurnitureToCart(selected.item)) {
                        onAddedToCart()
                    } else {
                        Toast.makeText(
                            context,
                            "Harga ${selected.item.displayName()} belum diverifikasi, jadi belum bisa masuk keranjang.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },
                onOpenDetail = { onOpenFurniture(selected.item) },
                onDone = { viewModel.selectPlacement(null) },
            )
        } else {
            FurniturePickerPanel(
                catalog = state.furnitureCatalog.ifEmpty { state.recommendedFurniture },
                detectedRoom = state.detectedRoom,
                armedId = armed?.id,
                onArm = viewModel::armFurniture,
                onOpenDetail = onOpenFurniture,
            )
        }
        PlacedFurnitureSummary(
            placed = state.placedFurniture,
            selectedId = state.selectedPlacementId,
            onSelect = viewModel::selectPlacement,
            onClearAll = viewModel::clearPlacements,
        )
    }
}

/** Mode Perabotan klasik (CameraX + Canvas): label produk, dimensi, busur kontrol, deretan perabot, aksi bawah. */
@Composable
private fun BoxScope.FurnitureModeOverlay(
    state: ARPreviewState,
    viewModel: ARVisualizerViewModel,
    arCore: Boolean,
    onToggleRooms: () -> Unit,
    onOpenFurniture: (FurnitureItem) -> Unit,
    onAddedToCart: () -> Unit,
    onHeightChanged: (Int) -> Unit,
) {
    val context = LocalContext.current
    val item = state.selectedFurniture
    val placed = state.isFurniturePlacementActive && item != null

    // Label, dimensi "skala asli", dan busur kontrol menggerakkan perabot di overlay Canvas,
    // jadi hanya tampil di mode klasik. Mode ARCore memakai ArFurnitureOverlay.
    if (!arCore && placed) {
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
            .onSizeChanged { onHeightChanged(it.height) }
            .navigationBarsPadding()
            .padding(bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (arCore || state.arSession.isArCoreReady) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                EngineSwitch(state, viewModel)
            }
        }
        FurnitureHint(
            when {
                state.recommendedFurniture.isEmpty() -> "Memuat rekomendasi perabot…"
                arCore && !state.arSession.floorFound -> "Arahkan kamera ke lantai; titik putih menandai lantai yang terdeteksi"
                arCore -> "Lantai terdeteksi • penempatan perabot 3D menyusul"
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
                    if (viewModel.addFurnitureToCart(it)) {
                        onAddedToCart()
                    } else {
                        Toast.makeText(
                            context,
                            "Harga ${it.displayName()} belum diverifikasi, jadi belum bisa masuk keranjang.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            },
            onAddMore = onToggleRooms,
            modifier = Modifier.padding(horizontal = 40.dp)
        )
    }

}

/** Luas AR di bawah ini dianggap belum terukur (plane baru muncul). */
private const val MIN_AR_AREA_M2 = 0.05

/**
 * Status nat lantai asli + catatan bila ukuran keramik pilihan berbeda dari keping lantai asli
 * (kisi tetap sejajar, tetapi nat hanya bertemu di titik awal).
 */
private fun gridMessageFor(surfaces: SurfaceFinishController, selected: Product?): String? {
    val message = surfaces.gridMessage ?: return null
    val real = surfaces.realTileCm ?: return message
    val w = selected?.tileDimensionWidthCm ?: return message
    val l = selected.tileDimensionLengthCm ?: return message
    val same = (abs(real.first - w) <= 3 && abs(real.second - l) <= 3) ||
        (abs(real.first - l) <= 3 && abs(real.second - w) <= 3)
    return if (same) message
    else "$message Ukuran pilihan ${w}×${l} cm berbeda dari lantai asli, jadi nat hanya bertemu di titik awal."
}
