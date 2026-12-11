package com.tokobangunan.buildcraft.presentation.ar_preview

import com.tokobangunan.buildcraft.presentation.components.formatRupiah
import com.tokobangunan.buildcraft.presentation.components.Intents
import com.tokobangunan.buildcraft.presentation.ar_preview.components.RoomSummarySheet
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ArOnboarding
import com.tokobangunan.buildcraft.domain.design.RoomSummaryBuilder
import com.tokobangunan.buildcraft.presentation.stores.StoreFilter
import com.tokobangunan.buildcraft.domain.store.StoreKind
import com.tokobangunan.buildcraft.domain.store.NearbyStore
import kotlin.math.abs
import com.tokobangunan.buildcraft.domain.model.ManualWallStep
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import com.tokobangunan.buildcraft.domain.model.ARPreviewState
import com.tokobangunan.buildcraft.domain.model.ArEngine
import com.tokobangunan.buildcraft.domain.model.ArFallbackReason
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ARScrim
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ARTopBar
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ArCoreIntroNotice
import com.tokobangunan.buildcraft.presentation.ar_preview.components.WallNotFoundNotice
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ArEngineSwitch
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ArModeSuggestionRow
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ArNoticeCard
import com.tokobangunan.buildcraft.presentation.ar_preview.components.DetectionPill
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ManualWallGuide
import com.tokobangunan.buildcraft.presentation.ar_preview.components.RoomSelectorRow
import com.tokobangunan.buildcraft.presentation.ar_preview.components.fallbackNotice
import com.tokobangunan.buildcraft.presentation.components.displayName

/** Ukuran ruang default bila penggaris AR belum dipakai (sama dengan versi lama: 4 × 3 m). */
internal const val DEFAULT_LENGTH_M = 4.0
internal const val DEFAULT_WIDTH_M = 3.0
internal const val DEFAULT_WALL_HEIGHT_M = 3.0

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
    /** Fase 6: toko terdekat (hasil Places terakhir) untuk mengurutkan link beli cat & keramik. */
    nearbyStores: List<NearbyStore> = emptyList(),
    onNeedStores: (StoreKind) -> Unit = {},
    onOpenStores: (StoreFilter) -> Unit = {},
    /** Fase 7: panduan 3 langkah saat AR pertama kali dibuka (flag di DataStore). */
    showOnboarding: Boolean = false,
    onOnboardingDone: () -> Unit = {},
    /** Fase 7: simpan ringkasan sesi AR ke Desain Ruangan (cat, keramik + cadangan %, perabot). */
    onSaveSummary: (paint: List<Pair<Product, Double>>, floor: Pair<Product, Double>?, tileWaste: Double, furniture: List<FurnitureItem>) -> Unit =
        { _, _, _, _ -> },
    onOpenDesign: () -> Unit = {},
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
    var showSummary by rememberSaveable { mutableStateOf(false) }

    // Keramik yang terpasang diingat agar tetap masuk ringkasan setelah pindah ke mode lain.
    LaunchedEffect(mode, state.selectedProduct?.id, surfaceFinish.tileAnchor) {
        val p = state.selectedProduct
        if (surfaceFinish.tileAnchor == null) surfaceFinish.tileProductId = null
        else if (mode == ARMode.KERAMIK && p != null && p.isTile) surfaceFinish.tileProductId = p.id
    }
    // Ringkasan desain sesi ini: luas AR per warna cat, lantai berkeramik, perabot yang ditaruh.
    val manualWallAreaAll = if (session.manualWallStep == ManualWallStep.DONE) {
        (session.manualWallWidthM ?: 0f) * surfaceFinish.wallHeightM
    } else 0f
    val summaryPaint = if (arCore) {
        surfaceFinish.paintedAreaByProduct(manualWallAreaAll).mapNotNull { (id, area) ->
            paints.firstOrNull { it.id == id }?.let { it to area.toDouble() }
        }.filter { it.second >= MIN_AR_AREA_M2 }
    } else emptyList()
    val summaryFloor = if (arCore && surfaceFinish.tileAnchor != null) {
        tiles.firstOrNull { it.id == surfaceFinish.tileProductId }
            ?.let { it to surfaceFinish.floorAreaM2.toDouble() }?.takeIf { it.second >= MIN_AR_AREA_M2 }
    } else null
    val summaryFurniture = state.placedFurniture.map { it.item }
    val summary = remember(summaryPaint, summaryFloor, tilePattern, summaryFurniture) {
        RoomSummaryBuilder.fromArSession(summaryPaint, summaryFloor, tilePattern.wastePercent, summaryFurniture)
    }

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
                onSummary = { showSummary = true },
                summaryCount = summary.lines.size,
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
                    onPrimary = { arIntroDismissed = true },
                    onSecondary = {
                        arIntroDismissed = true
                        viewModel.useClassicArMode()
                    },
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
                nearbyStores = nearbyStores,
                onNeedStores = onNeedStores,
                onOpenStores = onOpenStores,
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

        if (showOnboarding) {
            ArOnboarding(onStepMode = onModeChange, onDone = onOnboardingDone)
        }
    }

    if (showSummary) {
        val roomName = state.detectedRoom.displayName
        RoomSummarySheet(
            roomName = roomName,
            summary = summary,
            onSave = {
                showSummary = false
                onSaveSummary(summaryPaint, summaryFloor, tilePattern.wastePercent, summaryFurniture)
            },
            onShare = {
                Intents.shareText(
                    context,
                    RoomSummaryBuilder.shareText("Desain $roomName — BuildCraft AR", summary) { formatRupiah(it) }
                )
            },
            onOpenDesign = {
                showSummary = false
                onOpenDesign()
            },
            onDismiss = { showSummary = false },
        )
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
internal fun EngineSwitch(state: ARPreviewState, viewModel: ARVisualizerViewModel) {
    val session = state.arSession
    when {
        session.engine == ArEngine.ARCORE -> ArEngineSwitch(arActive = true, onClick = viewModel::useClassicArMode)
        session.isArCoreReady -> ArEngineSwitch(arActive = false, onClick = viewModel::useArCoreMode)
    }
}

/** Luas AR di bawah ini dianggap belum terukur (plane baru muncul). */
internal const val MIN_AR_AREA_M2 = 0.05

/**
 * Status nat lantai asli + catatan bila ukuran keramik pilihan berbeda dari keping lantai asli
 * (kisi tetap sejajar, tetapi nat hanya bertemu di titik awal).
 */
internal fun gridMessageFor(surfaces: SurfaceFinishController, selected: Product?): String? {
    val message = surfaces.gridMessage ?: return null
    val real = surfaces.realTileCm ?: return message
    val w = selected?.tileDimensionWidthCm ?: return message
    val l = selected.tileDimensionLengthCm ?: return message
    val same = (abs(real.first - w) <= 3 && abs(real.second - l) <= 3) ||
        (abs(real.first - l) <= 3 && abs(real.second - w) <= 3)
    return if (same) message
    else "$message Ukuran pilihan ${w}×${l} cm berbeda dari lantai asli, jadi nat hanya bertemu di titik awal."
}
