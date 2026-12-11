package com.tokobangunan.buildcraft.presentation.ar_preview

import io.github.sceneview.geometries.UvScale
import com.tokobangunan.buildcraft.domain.ar.SurfaceFinishMath
import com.tokobangunan.buildcraft.data.model.Product
import com.google.android.filament.MaterialInstance
import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntSize
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.google.ar.core.Anchor
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Config
import com.google.ar.core.DepthPoint
import com.google.ar.core.Frame
import com.google.ar.core.HitResult
import com.google.ar.core.Plane
import com.google.ar.core.Point
import com.google.ar.core.Pose
import com.google.ar.core.Session
import com.google.ar.core.TrackingFailureReason
import com.google.ar.core.TrackingState
import com.google.ar.core.exceptions.UnavailableDeviceNotCompatibleException
import com.google.ar.core.exceptions.UnavailableUserDeclinedInstallationException
import com.tokobangunan.buildcraft.data.model.SurfaceType
import com.tokobangunan.buildcraft.domain.ar.ArSurfaceClassifier
import com.tokobangunan.buildcraft.domain.ar.FloorRay
import com.tokobangunan.buildcraft.domain.ar.ManualWall
import com.tokobangunan.buildcraft.domain.ar.ManualWallGeometry
import com.tokobangunan.buildcraft.domain.ar.ManualWallResult
import com.tokobangunan.buildcraft.domain.ar.PlaneSample
import com.tokobangunan.buildcraft.domain.ar.StableReading
import com.tokobangunan.buildcraft.domain.model.ARPreviewState
import com.tokobangunan.buildcraft.domain.model.ArEngine
import com.tokobangunan.buildcraft.domain.model.ArFallbackReason
import com.tokobangunan.buildcraft.domain.model.ArSessionState
import com.tokobangunan.buildcraft.domain.model.ManualWallIssue
import com.tokobangunan.buildcraft.domain.model.ManualWallStep
import com.tokobangunan.buildcraft.presentation.ar_preview.components.ArLoadingState
import com.tokobangunan.buildcraft.presentation.ar_preview.components.CameraPermissionCard
import io.github.sceneview.ar.ARCameraPermissionOverlay
import io.github.sceneview.ar.ARCoachingOverlay
import io.github.sceneview.ar.ARConfigDowngrade
import io.github.sceneview.ar.ARCoreAvailability
import io.github.sceneview.ar.ARCoreAvailabilityOverlay
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.ArGuidanceCue
import io.github.sceneview.ar.ArGuidanceState
import io.github.sceneview.ar.PlacementSurface
import io.github.sceneview.ar.rememberArGuidanceState
import io.github.sceneview.ar.scene.SceneUnderstanding
import io.github.sceneview.math.Position
import io.github.sceneview.math.Size
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberOnGestureListener
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/** Jeda serah-terima kamera CameraX ⇄ ARCore agar pemakai lama benar-benar menutup kamera. */
private const val CAMERA_HANDOFF_MS = 600L

/** Klasifikasi plane & hit test tengah layar ±4 kali per detik, bukan setiap frame. */
private const val SAMPLE_INTERVAL_NS = 250_000_000L

/** Label permukaan di tengah layar baru berganti setelah 3 sampel berturut-turut (±0,75 detik). */
private const val IN_VIEW_STABLE_SAMPLES = 3

/** Ketukan dinding manual yang lebih jauh dari ini dianggap tidak akurat. */
internal const val MAX_TAP_DISTANCE_M = 8f

/** Titik Depth/fitur setinggi ini di atas lantai = ketukan di badan dinding (bukan di kakinya). */
private const val BODY_TAP_ABOVE_FLOOR_M = 0.25f

/** Cat realistis, dinding polos tanpa Depth & ketukan di atas cakrawala: dinding dianggap sejauh ini. */
private const val REALISTIC_RAY_FALLBACK_M = 2.5f

/**
 * Mode Cat menawarkan dinding manual setelah pelacakan berjalan selama ini tanpa dinding terdeteksi.
 * Dinding putih polos tidak akan pernah terdeteksi, jadi pengguna tidak perlu menunggu lama.
 */
private const val WALL_HINT_DELAY_MS = 3_000L

/** Bidang potong proyeksi kamera; hanya rasio x/y matriksnya yang dipakai untuk arah sinar. */
internal const val PROJECTION_NEAR_M = 0.1f
internal const val PROJECTION_FAR_M = 100f

private const val AVAILABILITY_ATTEMPTS = 5
private const val AVAILABILITY_RETRY_MS = 400L

private const val MARKER_RADIUS_M = 0.035f
private const val WALL_THICKNESS_M = 0.02f

/** Biru plane dinding SceneView (0.04, 0.22, 0.90), transparan, untuk dinding manual. */
private val ManualWallFill = Color(red = 0.04f, green = 0.22f, blue = 0.90f, alpha = 0.32f)

/**
 * Lapisan permukaan layar AR.
 *
 * - ARCore tersedia → ARSceneView (SceneView 4.79.0 + ARCore): plane dinding & lantai
 *   terdeteksi otomatis tiap frame, visualisasi plane bawaan (lantai titik putih, dinding garis
 *   biru), Depth API untuk oklusi bila didukung, Light Estimation ENVIRONMENTAL_HDR, coaching
 *   overlay, dan mode "Tentukan dinding manual".
 * - ARCore tidak tersedia atau dipilih pengguna → mode klasik [ARCameraLayer] (CameraX + Canvas).
 *
 * Kedua mode tidak pernah memegang kamera bersamaan: saat berganti, pemakai lama dibuang dulu
 * lalu ada jeda [CAMERA_HANDOFF_MS] sebelum pemakai baru membuka kamera.
 *
 * @param chromePadding ruang kontrol layar (atas/bawah) agar kartu coaching tidak tertutup.
 * @param onCoachingChanged true selama kartu coaching SceneView tampil.
 */
@Composable
internal fun ArSurfaceLayer(
    viewModel: ARVisualizerViewModel,
    state: ARPreviewState,
    mode: ARMode,
    chromePadding: PaddingValues,
    furniture: FurnitureSceneController,
    surfaces: SurfaceFinishController,
    paints: List<Product>,
    onCoachingChanged: (Boolean) -> Unit,
) {
    val requested = state.arSession.engine
    var shown by remember { mutableStateOf(requested) }
    LaunchedEffect(requested) {
        if (requested != shown && shown != ArEngine.CHECKING && requested != ArEngine.CHECKING) {
            shown = ArEngine.CHECKING
            delay(CAMERA_HANDOFF_MS)
        }
        shown = requested
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        when (shown) {
            ArEngine.CHECKING -> ArLoadingState(
                text = if (requested == ArEngine.CHECKING) "Memeriksa dukungan AR…" else "Menyiapkan kamera…"
            )
            ArEngine.ARCORE -> ArCoreScene(
                viewModel = viewModel,
                state = state,
                mode = mode,
                chromePadding = chromePadding,
                furniture = furniture,
                surfaces = surfaces,
                paints = paints,
                onCoachingChanged = onCoachingChanged,
            )
            ArEngine.KLASIK -> ClassicCameraLayer(viewModel, state, chromePadding)
        }
    }
}

// ── Mode AR: ARSceneView ─────────────────────────────────────────────────────

@Composable
private fun ArCoreScene(
    viewModel: ARVisualizerViewModel,
    state: ARPreviewState,
    mode: ARMode,
    chromePadding: PaddingValues,
    furniture: FurnitureSceneController,
    surfaces: SurfaceFinishController,
    paints: List<Product>,
    onCoachingChanged: (Boolean) -> Unit,
) {
    val session = state.arSession
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    // Ada cat atau keramik di AR → visual plane & oklusi Depth dimatikan (lihat ARSceneView di bawah).
    val surfacesApplied = surfaces.wallPaint.isNotEmpty() || surfaces.tileAnchor != null
    val engine = rememberEngine()
    val materialLoader = rememberMaterialLoader(engine)
    val modelLoader = rememberModelLoader(engine)
    val furnitureMaterials = rememberFurnitureMaterials(materialLoader)
    val currentMode by rememberUpdatedState(mode)
    val frameLoop = remember { ArFrameLoop() }
    // Cat realistis (mode Cat): area dinding dari gambar kamera, digambar di atas kamera.
    val realistic = remember { RealisticWallPaint() }
    DisposableEffect(realistic) { onDispose { realistic.release() } }
    val coachingCallback by rememberUpdatedState(onCoachingChanged)

    // Sinyal untuk coaching overlay; ditulis dari callback frame SceneView (main thread).
    var cameraReady by remember { mutableStateOf(false) }
    var isTracking by remember { mutableStateOf(false) }
    var trackingFailure by remember { mutableStateOf<TrackingFailureReason?>(null) }
    var viewSize by remember { mutableStateOf(IntSize.Zero) }

    // Anchor ARCore hanya valid selama sesi ini, jadi disimpan di sini, bukan di ViewModel.
    var firstPoint by remember { mutableStateOf<Anchor?>(null) }
    var wallAnchor by remember { mutableStateOf<Anchor?>(null) }
    var manualWall by remember { mutableStateOf<ManualWall?>(null) }

    // Instance material dilacak MaterialLoader dan ikut dihancurkan saat loader dilepas.
    val wallMaterial = remember(materialLoader) { materialLoader.createUnlitColorInstance(ManualWallFill) }
    val markerMaterial = remember(materialLoader) { materialLoader.createUnlitColorInstance(Color.White) }

    // Cat dinding (Fase 4): material PBR per warna, diperbarui saat opasitas/kilap berubah.
    val paintMaterials = rememberPaintMaterials(materialLoader)
    val paintsById = remember(paints) { paints.associateBy { it.id } }
    val paintMaterialFor: (String) -> MaterialInstance? = { id ->
        paintsById[id]?.let { paintMaterials.forProduct(it, state.opacity, surfaces.finishFor(it)) }
    }

    // Keramik lantai (Fase 5): tekstur ilustrasi/foto asli + nat, UV dalam meter.
    val tileProduct = state.selectedProduct?.takeIf { it.isTile }
    val tileW = tileProduct?.tileDimensionWidthCm ?: 60
    val tileL = tileProduct?.tileDimensionLengthCm ?: 60
    val herringbone = surfaces.tilePattern == TilePattern.HERRINGBONE && SurfaceFinishMath.supportsHerringbone(tileW, tileL)
    val tileSpec = remember(tileProduct, herringbone, state.groutWidthMm, surfaces.groutColor) {
        tileProduct?.let {
            TileTextureSpec(
                widthCm = tileW,
                lengthCm = tileL,
                groutMm = state.groutWidthMm,
                groutColor = surfaces.groutColor.argb,
                illustrationColor = it.illustrationArgb(),
                herringbone = herringbone,
                textureAsset = it.textureAsset,
            )
        }
    }
    val tileMaterial = rememberTileMaterial(
        context = context,
        engine = engine,
        materialLoader = materialLoader,
        spec = tileSpec,
        roughness = tileProduct?.tileRoughness ?: 0.75f,
        reflectance = tileProduct?.tileReflectance ?: 0.4f,
    )
    val (periodX, periodY) = SurfaceFinishMath.texturePeriodM(tileW, tileL, herringbone)
    val tileUv = UvScale(1f / periodX, 1f / periodY)

    DisposableEffect(viewModel) {
        viewModel.resetArSessionData()
        onDispose {
            coachingCallback(false)
            viewModel.resetArSessionData()
            // Anchor mati bersama sesi; daftar perabot tetap di ViewModel (bisa ditaruh ulang).
            furniture.releaseAll()
            surfaces.releaseAll()
        }
    }

    // Perabot yang dihapus dari daftar → lepas anchor-nya (dibaca dari state terkini, bukan kunci
    // efek, agar anchor yang baru saja dibuat di frame callback tidak ikut terlepas).
    val placedIds = state.placedFurniture.map { it.instanceId }.toSet()
    LaunchedEffect(placedIds) {
        furniture.retainOnly(viewModel.uiState.value.placedFurniture.map { it.instanceId }.toSet())
    }
    LaunchedEffect(state.furniturePlacementIssue) {
        if (state.furniturePlacementIssue != null) haptic.performHapticFeedback(HapticFeedbackType.Reject)
    }

    // "Batal", "Hapus", atau mulai ulang dari UI → lepas anchor lama selagi sesi masih hidup.
    val step = session.manualWallStep
    LaunchedEffect(step) {
        if (step == ManualWallStep.OFF || step == ManualWallStep.PICK_FIRST) {
            firstPoint?.detachQuietly()
            wallAnchor?.detachQuietly()
            firstPoint = null
            wallAnchor = null
            manualWall = null
            surfaces.removePaint(MANUAL_WALL_KEY)
        }
        when (step) {
            ManualWallStep.PICK_SECOND -> haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
            ManualWallStep.DONE -> {
                // Dinding jadi (satu atau dua ketukan): penanda titik tidak diperlukan lagi.
                firstPoint?.detachQuietly()
                firstPoint = null
                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
            }
            ManualWallStep.OFF, ManualWallStep.PICK_FIRST -> Unit
        }
    }

    // Haptic saat dinding / lantai pertama kali terdeteksi di sesi ini.
    LaunchedEffect(session.wallFound) {
        if (session.wallFound) haptic.performHapticFeedback(HapticFeedbackType.Confirm)
    }
    LaunchedEffect(session.floorFound) {
        if (session.floorFound) haptic.performHapticFeedback(HapticFeedbackType.Confirm)
    }
    LaunchedEffect(session.manualWallIssue) {
        if (session.manualWallIssue != null) haptic.performHapticFeedback(HapticFeedbackType.Reject)
    }

    // Cat realistis menggantikan bidang cat 3D di mode Cat, kecuali dinding yang areanya tidak ditemukan di
    // gambar kamera atau bila lapisan tidak berjalan (keduanya otomatis kembali ke cat 3D).
    val realisticShown = mode == ARMode.CAT && surfaces.realisticPaint && realistic.healthy
    val paintHidden: (String) -> Boolean = { key -> realisticShown && !realistic.fallbackWalls.containsKey(key) }

    Box(Modifier.fillMaxSize().onSizeChanged { viewSize = it }) {
        ARSceneView(
            modifier = Modifier.fillMaxSize(),
            engine = engine,
            materialLoader = materialLoader,
            planeFindingMode = Config.PlaneFindingMode.HORIZONTAL_AND_VERTICAL,
            // Oklusi Depth API bila didukung. Bila tidak, SceneView menurunkannya ke DISABLED
            // secara otomatis dan melaporkannya lewat onConfigDowngraded.
            depthMode = Config.DepthMode.AUTOMATIC,
            sessionConfiguration = { _, config ->
                // Default SceneView sudah ENVIRONMENTAL_HDR (diterapkan ke cahaya & IBL scene);
                // ditulis eksplisit agar seluruh konfigurasi sesi terbaca di satu tempat.
                config.lightEstimationMode = Config.LightEstimationMode.ENVIRONMENTAL_HDR
            },
            // Visualisasi plane bawaan: lantai = titik putih, dinding = garis biru tegak. Disembunyikan
            // begitu ada cat/keramik, agar garis biru tidak tembus di balik cat transparan.
            planeRenderer = !surfacesApplied,
            sceneUnderstanding = SceneUnderstanding(
                // Oklusi Depth hanya untuk perabot. Cat & keramik menempel tepat di permukaan asli, jadi
                // derau kedalaman permukaan itu sendiri melubangi lapisannya (noda abu-abu).
                occlusion = mode == ARMode.PERABOTAN && !surfacesApplied,
                lighting = true,
                planeVisualization = !surfacesApplied,
            ),
            onSessionCreated = { arSession ->
                viewModel.onArDepthSupport(arSession.isDepthModeSupported(Config.DepthMode.AUTOMATIC))
            },
            onConfigDowngraded = { downgrade ->
                if (downgrade is ARConfigDowngrade.DepthMode) viewModel.onArDepthSupport(false)
            },
            onSessionUpdated = { arSession, frame ->
                cameraReady = true
                val tracking = frame.camera.trackingState == TrackingState.TRACKING
                isTracking = tracking

                if (currentMode == ARMode.PERABOTAN) {
                    val current = viewModel.uiState.value
                    frameLoop.takeTap()?.let { tap ->
                        if (handleFurnitureTap(viewModel, furniture, frame, arSession, tap, viewSize, manualWall)) {
                            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                        }
                    }
                    furniture.processDrag(frame, current.selectedPlacementId, viewSize)
                    furniture.resolveDuplicates(arSession, current.placedFurniture, viewModel::onDuplicateResolved)
                }

                frameLoop.takeTap()?.let { tap ->
                    val current = viewModel.uiState.value
                    // Cat: ketuk dinding = cat dengan warna terpilih (accent wall). Keramik: ketuk lantai =
                    // titik awal kisi. Ketukan yang bukan dinding/lantai jatuh ke alur dinding manual.
                    val surfaceHandled = when {
                        currentMode == ARMode.CAT && !current.arSession.manualWallStep.isPicking ->
                            current.selectedProduct?.takeIf { it.isPaint }?.let { paint ->
                                surfaces.paintAt(frame, tap, viewSize, manualWall, paint.id)
                            } ?: false
                        currentMode == ARMode.KERAMIK ->
                            surfaces.placeTileOrigin(frame, arSession, tap, viewSize, current.cameraHeightM.toFloat())
                                // Lalu baca garis nat lantai asli dari gambar kamera dan sejajarkan kisinya.
                                .also { placed -> if (placed) surfaces.readFloorGrid(frame, arSession, scope) }
                        else -> false
                    }
                    if (surfaceHandled) {
                        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                        return@let
                    }
                    if (currentMode == ARMode.KERAMIK) return@let
                    var currentStep = current.arSession.manualWallStep
                    val realisticCat = currentMode == ARMode.CAT && surfaces.realisticPaint
                    // Mode Cat, ketukan tidak mengenai dinding terdeteksi: langsung pasang dinding satu ketukan
                    // (tanpa tombol dulu). Juga saat ARCore sudah mengenali dinding lain: dinding polos yang
                    // diketuk sering belum terdeteksi, dan sebelumnya ketukan itu tidak menghasilkan apa-apa.
                    // Cat realistis: ketukan di dinding lain memindahkan dinding manual (dan catnya) ke sana.
                    var autoWall = false
                    if (currentMode == ARMode.CAT &&
                        (currentStep == ManualWallStep.OFF || (realisticCat && currentStep == ManualWallStep.DONE))
                    ) {
                        if (currentStep == ManualWallStep.DONE) surfaces.removePaint(MANUAL_WALL_KEY)
                        viewModel.startManualWall()
                        currentStep = ManualWallStep.PICK_FIRST
                        autoWall = true
                    }
                    // Dinding manual langsung dicat warna terpilih (tanpa "Selesai" lalu ketuk lagi).
                    val paintId = current.selectedProduct?.takeIf { currentMode == ARMode.CAT && it.isPaint }?.id
                    val outcome = resolveManualWallTap(
                        frame = frame,
                        session = arSession,
                        tap = tap,
                        viewSize = viewSize,
                        phoneHeightM = current.cameraHeightM.toFloat(),
                        step = currentStep,
                        firstPoint = firstPoint,
                        // Cat realistis: ketukan di dinding polos tanpa Depth tetap memasang dinding.
                        rayFallbackM = if (currentMode == ARMode.CAT && surfaces.realisticPaint) REALISTIC_RAY_FALLBACK_M else null,
                    )
                    when (outcome) {
                        null -> Unit
                        is TapOutcome.FirstPoint -> {
                            firstPoint?.detachQuietly()
                            wallAnchor?.detachQuietly()
                            firstPoint = outcome.anchor
                            // Dinding satu ketukan langsung tampil, menghadap ponsel.
                            wallAnchor = outcome.wallAnchor
                            manualWall = outcome.wall
                            viewModel.onManualWallFirstPoint(outcome.wall?.widthM)
                            if (outcome.wall != null && paintId != null) surfaces.paintManualWall(paintId)
                            // Cat realistis: satu ketukan = dinding selesai (cat mengikuti tepi asli di kamera;
                            // lebar 3 m hanya untuk perkiraan luas). Tombol "Dinding manual" tetap dua titik.
                            if (realisticCat && autoWall && outcome.wall != null) viewModel.finishManualWall()
                        }
                        is TapOutcome.WallCreated -> {
                            firstPoint?.detachQuietly()
                            wallAnchor?.detachQuietly()
                            firstPoint = null
                            wallAnchor = outcome.anchor
                            manualWall = outcome.wall
                            viewModel.onManualWallCreated(outcome.wall.widthM)
                            if (paintId != null) surfaces.paintManualWall(paintId)
                        }
                        is TapOutcome.Rejected -> viewModel.onManualWallIssue(outcome.issue)
                    }
                }

                // Cat realistis: gambar kamera diproses di thread pekerja (frame dilewati bila masih sibuk).
                if (currentMode == ARMode.CAT && surfaces.realisticPaint && !surfaces.comparing && tracking &&
                    surfaces.wallPaint.isNotEmpty()
                ) {
                    realistic.onFrame(
                        frame,
                        realisticWallSpecs(surfaces, paintsById, wallAnchor, manualWall),
                        furnitureBoxes(viewModel.uiState.value.placedFurniture, furniture.anchors),
                    )
                } else {
                    realistic.onInactive()
                }

                // Klasifikasi otomatis: semua plane yang dilacak → jumlah dinding & lantai,
                // plus permukaan di tengah layar untuk indikator dan saran mode.
                if (frameLoop.shouldSample(frame.timestamp)) {
                    val samples = arSession.getAllTrackables(Plane::class.java).mapNotNull { it.toPlaneSample() }
                    val center = if (tracking && viewSize != IntSize.Zero) surfaceAtCenter(frame, viewSize) else null
                    viewModel.onArFrameSummary(
                        isTracking = tracking,
                        surfaces = ArSurfaceClassifier.summarize(samples, frameLoop.inView.offer(center)),
                    )
                    if (tracking) surfaces.refresh(arSession, frame, viewModel.uiState.value.cameraHeightM.toFloat())
                    val placed = viewModel.uiState.value.placedFurniture
                    if (placed.isNotEmpty() && tracking) {
                        viewModel.onPlacementWarnings(placementWarnings(arSession, placed, furniture.anchors, manualWall))
                    }
                }
            },
            onTrackingFailureChanged = { trackingFailure = it },
            onGestureListener = rememberOnGestureListener(
                onSingleTapConfirmed = { event, node ->
                    // Mengetuk perabot yang sudah ditaruh = memilihnya; ketukan lain diproses di frame.
                    val tapped = if (currentMode == ARMode.PERABOTAN) node?.furnitureInstanceId() else null
                    if (tapped != null) viewModel.selectPlacement(tapped) else frameLoop.queueTap(Offset(event.x, event.y))
                },
                // Seret satu jari & putar dua jari hanya untuk perabot terpilih. Cubit (skala) sengaja
                // tidak ditangani: ukuran perabot terkunci 1:1.
                onMoveBegin = { _, e, _ -> if (currentMode == ARMode.PERABOTAN) furniture.queueDrag(Offset(e.x, e.y)) },
                onMove = { _, e, _ -> if (currentMode == ARMode.PERABOTAN) furniture.queueDrag(Offset(e.x, e.y)) },
                onMoveEnd = { _, _, _ -> furniture.queueDragEnd() },
                onRotate = { detector, _, _ ->
                    // Sudut layar bertambah searah jarum jam (y ke bawah); yaw ARCore berlawanan.
                    if (currentMode == ARMode.PERABOTAN) furniture.addLiveRotation(-detector.rotation)
                },
                onRotateEnd = { _, _, _ ->
                    val delta = furniture.takeLiveRotation()
                    viewModel.uiState.value.selectedPlacementId?.let { id ->
                        if (delta != 0f) viewModel.rotatePlacement(id, delta)
                    }
                },
            ),
            cameraPermissionOverlay = { permission ->
                ARCameraPermissionOverlay(permission, contentPadding = chromePadding)
            },
            // Tidak didukung / belum terpasang / perlu update → layar pindah ke mode klasik dan
            // menampilkan pesannya sendiri. Sesi gagal atau cek gagal → kartu bawaan + "Coba lagi".
            arCoreAvailabilityOverlay = { availability ->
                if (availability.availability == ARCoreAvailability.SessionFailed ||
                    availability.availability == ARCoreAvailability.CheckFailed
                ) {
                    ARCoreAvailabilityOverlay(availability, contentPadding = chromePadding)
                }
            },
            onARCoreAvailability = { availability ->
                when (availability) {
                    ARCoreAvailability.Unsupported -> viewModel.onArCoreAvailability(ArFallbackReason.UNSUPPORTED)
                    ARCoreAvailability.NotInstalled -> viewModel.onArCoreAvailability(ArFallbackReason.NOT_INSTALLED)
                    ARCoreAvailability.NeedsUpdate -> viewModel.onArCoreAvailability(ArFallbackReason.NEEDS_UPDATE)
                    else -> Unit
                }
            },
            modelLoader = modelLoader,
        ) {
            PaintedWallNodes(controller = surfaces, materialFor = paintMaterialFor, hidden = paintHidden)
            TiledFloorNodes(controller = surfaces, material = tileMaterial, uvScale = tileUv)
            PlacedFurnitureNodes(
                placed = state.placedFurniture,
                selectedId = state.selectedPlacementId,
                controller = furniture,
                modelLoader = modelLoader,
                materials = furnitureMaterials,
            )
            firstPoint?.let { anchor ->
                AnchorNode(anchor = anchor) {
                    SphereNode(radius = MARKER_RADIUS_M, materialInstance = markerMaterial)
                }
            }
            val wall = manualWall
            val anchor = wallAnchor
            if (wall != null && anchor != null) {
                // Anchor berada di tengah garis dasar dan sudah diputar searah garis; kubus tipis
                // berdiri di atasnya (alas di lantai).
                // Dinding manual yang dicat memakai material cat; "Lihat asli" kembali ke penanda biru.
                val manualPaint = surfaces.wallPaint[MANUAL_WALL_KEY]
                    ?.takeUnless { surfaces.comparing }
                    ?.let(paintMaterialFor)
                // Tinggi mengikuti pengaturan tinggi dinding (slider), sama seperti dinding ARCore yang dicat.
                val height = surfaces.wallHeightM
                // Dinding manual bercat yang digambar cat realistis: kubus 3D tidak ditampilkan.
                val drawnRealistic = surfaces.wallPaint.containsKey(MANUAL_WALL_KEY) && paintHidden(MANUAL_WALL_KEY)
                if (!drawnRealistic) {
                    AnchorNode(anchor = anchor) {
                        CubeNode(
                            size = Size(wall.widthM, height, WALL_THICKNESS_M),
                            center = Position(0f, height / 2f, 0f),
                            materialInstance = manualPaint ?: wallMaterial,
                        )
                    }
                }
            }
        }

        RealisticPaintOverlay(
            paint = realistic,
            visible = mode == ARMode.CAT && surfaces.realisticPaint && !surfaces.comparing,
        )

        // Mode Cat mencari dinding; mode lain dan langkah dinding manual mencari lantai.
        val needsWall = mode == ARMode.CAT && !step.isPicking
        val guidance = rememberArGuidanceState(
            cameraReady = cameraReady,
            isTracking = isTracking,
            surfaceFound = if (needsWall) session.wallFound || step == ManualWallStep.DONE else session.floorFound,
            trackingFailureReason = trackingFailure,
            surface = if (needsWall) PlacementSurface.WALL else PlacementSurface.SURFACE,
        )
        // Dinding putih polos tidak bisa dikenali ARCore. Begitu pelacakan berjalan beberapa detik tanpa
        // dinding, layar menawarkan dinding satu ketukan (tidak perlu lantai). Dicatat sekali per sesi.
        if (needsWall && isTracking && !session.wallScanStalled) {
            LaunchedEffect(Unit) {
                delay(WALL_HINT_DELAY_MS)
                viewModel.onWallScanStalled()
            }
        }
        ArCoaching(
            guidance = guidance,
            // Setelah tawaran dinding manual muncul, kartu "Arahkan ke dinding" tidak terus menutupi
            // layar. Pesan pelacakan (terlalu gelap, terlalu cepat) tetap tampil.
            yieldScan = needsWall && session.wallScanStalled,
            contentPadding = chromePadding,
            onVisibleChanged = coachingCallback,
        )
    }
}

/**
 * Overlay coaching SceneView, dan laporan ke layar apakah overlay sedang tampil (pill & kartu
 * disembunyikan selama itu). [yieldScan] menyembunyikan cue pindai saja; cue pelacakan,
 * relokalisasi, dan "ditemukan" tetap tampil.
 */
@Composable
private fun BoxScope.ArCoaching(
    guidance: ArGuidanceState,
    yieldScan: Boolean,
    contentPadding: PaddingValues,
    onVisibleChanged: (Boolean) -> Unit,
) {
    val hidden = yieldScan && guidance.cue == ArGuidanceCue.SCAN
    val visible = guidance.isCoaching && !hidden
    val callback by rememberUpdatedState(onVisibleChanged)
    LaunchedEffect(visible) { callback(visible) }
    if (!hidden) ARCoachingOverlay(guidance = guidance, contentPadding = contentPadding)
}

/** Status per-frame yang tidak boleh memicu recomposition. Hanya diakses di main thread. */
private class ArFrameLoop {
    private var pendingTap: Offset? = null
    private var lastSampleNs: Long? = null
    val inView = StableReading<SurfaceType?>(initial = null, required = IN_VIEW_STABLE_SAMPLES)

    fun queueTap(position: Offset) {
        pendingTap = position
    }

    fun takeTap(): Offset? = pendingTap.also { pendingTap = null }

    fun shouldSample(timestampNs: Long): Boolean {
        val last = lastSampleNs
        if (last != null && timestampNs - last < SAMPLE_INTERVAL_NS) return false
        lastSampleNs = timestampNs
        return true
    }
}

private sealed interface TapOutcome {
    /** [wallAnchor] & [wall]: dinding satu ketukan sementara; null bila arah pandang tak bisa ditentukan. */
    data class FirstPoint(val anchor: Anchor, val wallAnchor: Anchor?, val wall: ManualWall?) : TapOutcome
    data class WallCreated(val anchor: Anchor, val wall: ManualWall) : TapOutcome
    data class Rejected(val issue: ManualWallIssue) : TapOutcome
}

/** Ketukan layar → titik dinding manual; null bila sedang tidak memilih titik. */
private fun resolveManualWallTap(
    frame: Frame,
    session: Session,
    tap: Offset,
    viewSize: IntSize,
    phoneHeightM: Float,
    step: ManualWallStep,
    firstPoint: Anchor?,
    rayFallbackM: Float? = null,
): TapOutcome? {
    if (!step.isPicking) return null
    if (frame.camera.trackingState != TrackingState.TRACKING) {
        return TapOutcome.Rejected(ManualWallIssue.TRACKING_LOST)
    }
    val point = wallFootAt(frame, session, tap, viewSize, phoneHeightM, rayFallbackM)
        ?: return TapOutcome.Rejected(ManualWallIssue.NO_FLOOR_AT_TAP)

    // Titik pertama (atau titik pertama sebelumnya hilang dari pelacakan): simpan sebagai anchor.
    val start = firstPoint?.takeIf {
        step == ManualWallStep.PICK_SECOND && it.trackingState == TrackingState.TRACKING
    }
    if (start == null) {
        val anchor = point.anchorAt(point.pose) ?: return TapOutcome.Rejected(ManualWallIssue.TRACKING_LOST)
        // Dinding polos tidak terdeteksi ARCore, tetapi lantainya terdeteksi: satu titik di kaki dinding
        // + arah pandang ponsel sudah cukup untuk memasang dinding yang menghadap pengguna.
        val viewer = frame.camera.pose
        val p = point.pose
        val wall = ManualWallGeometry.facingViewer(p.tx(), p.ty(), p.tz(), viewer.tx(), viewer.tz())
        val wallAnchor = wall?.let {
            point.anchorAt(Pose(floatArrayOf(it.centerX, it.centerY, it.centerZ), it.rotationQuaternion()))
        }
        return TapOutcome.FirstPoint(anchor, wallAnchor, wall.takeIf { wallAnchor != null })
    }

    val a = start.pose
    val b = point.pose
    return when (val result = ManualWallGeometry.fromFloorPoints(a.tx(), a.ty(), a.tz(), b.tx(), b.ty(), b.tz())) {
        is ManualWallResult.TooShort -> TapOutcome.Rejected(ManualWallIssue.TOO_SHORT)
        is ManualWallResult.TooWide -> TapOutcome.Rejected(ManualWallIssue.TOO_WIDE)
        is ManualWallResult.Created -> {
            val wall = result.wall
            val pose = Pose(floatArrayOf(wall.centerX, wall.centerY, wall.centerZ), wall.rotationQuaternion())
            // Anchor menempel pada plane lantai agar ikut terkoreksi saat ARCore memperbaiki plane.
            point.anchorAt(pose)?.let { TapOutcome.WallCreated(it, wall) }
                ?: TapOutcome.Rejected(ManualWallIssue.TRACKING_LOST)
        }
    }
}

/**
 * Titik di bidang lantai. Anchor menempel pada [plane] lantai bila ada (ikut terkoreksi saat ARCore
 * memperbaiki plane); tanpa lantai terdeteksi, anchor dunia biasa dari [session].
 */
internal class FloorPoint(val plane: Plane?, val pose: Pose, private val session: Session) {
    fun anchorAt(anchorPose: Pose): Anchor? = runCatching {
        plane?.createAnchor(anchorPose) ?: session.createAnchor(anchorPose)
    }.getOrNull()
}

/**
 * Titik lantai di bawah ketukan. Hit test ARCore lebih dulu; bila luput (kaki dinding sering di luar
 * poligon lantai, atau lantai belum terdeteksi), sinar kamera dipotongkan dengan bidang lantai.
 */
internal fun floorPointAt(
    frame: Frame,
    session: Session,
    tap: Offset,
    viewSize: IntSize,
    phoneHeightM: Float,
): FloorPoint? =
    floorHitAt(frame, tap)?.let { FloorPoint(it.trackable as Plane, it.hitPose, session) }
        ?: floorRayPoint(frame, session, tap, viewSize, phoneHeightM)

/**
 * Hit test ke plane lantai. Titik di dalam poligon lantai diutamakan; garis pertemuan dengan
 * dinding sering sedikit di luar tepi poligon, jadi titik pada bidang lantai yang sama tetap diterima.
 */
private fun floorHitAt(frame: Frame, tap: Offset): HitResult? {
    val floorHits = frame.hitTest(tap.x, tap.y).filter { hit ->
        val plane = hit.trackable as? Plane
        plane != null &&
            plane.type == Plane.Type.HORIZONTAL_UPWARD_FACING &&
            plane.trackingState == TrackingState.TRACKING &&
            plane.subsumedBy == null &&
            hit.distance <= MAX_TAP_DISTANCE_M
    }
    return floorHits.firstOrNull { (it.trackable as Plane).isPoseInPolygon(it.hitPose) } ?: floorHits.firstOrNull()
}

/**
 * Perpotongan sinar kamera melalui [tap] dengan bidang lantai. Tinggi lantai diambil dari plane
 * menghadap atas terendah yang cukup besar (meja dan kasur selalu lebih tinggi dari lantai). Bila
 * belum ada lantai terdeteksi, lantai dianggap [phoneHeightM] di bawah ponsel (pengaturan "Tinggi HP"),
 * sehingga dinding bisa dipasang tanpa memindai lantai dulu.
 */
private fun floorRayPoint(
    frame: Frame,
    session: Session,
    tap: Offset,
    viewSize: IntSize,
    phoneHeightM: Float,
): FloorPoint? {
    val floor = lowestFloorPlane(session)
    val ndc = FloorRay.toNdc(tap.x, tap.y, viewSize.width, viewSize.height) ?: return null
    val projection = FloatArray(16)
    frame.camera.getProjectionMatrix(projection, 0, PROJECTION_NEAR_M, PROJECTION_FAR_M)
    val localDirection = FloorRay.cameraDirection(ndc[0], ndc[1], projection) ?: return null
    // Pose kamera berorientasi layar adalah pasangan matriks proyeksi di atas (ruang view yang sama).
    val cameraPose = frame.camera.displayOrientedPose
    val floorY = floor?.centerPose?.ty() ?: (cameraPose.ty() - phoneHeightM)
    val point = FloorRay.intersectHorizontal(
        origin = floatArrayOf(cameraPose.tx(), cameraPose.ty(), cameraPose.tz()),
        direction = cameraPose.rotateVector(localDirection),
        planeY = floorY,
        maxDistanceM = MAX_TAP_DISTANCE_M,
    ) ?: return null
    return FloorPoint(floor, Pose.makeTranslation(point[0], point[1], point[2]), session)
}

/** Plane menghadap atas terendah yang cukup besar (lantai; meja & kasur selalu lebih tinggi). */
private fun lowestFloorPlane(session: Session): Plane? = session.getAllTrackables(Plane::class.java)
    .filter {
        it.type == Plane.Type.HORIZONTAL_UPWARD_FACING &&
            it.trackingState == TrackingState.TRACKING &&
            it.subsumedBy == null &&
            ArSurfaceClassifier.isLargeEnough(PlaneSample(SurfaceType.LANTAI, it.extentX, it.extentZ))
    }
    .minByOrNull { it.centerPose.ty() }

/**
 * Titik kaki dinding untuk ketukan dinding manual. Ketukan di BADAN dinding yang mengenai titik Depth /
 * fitur ARCore → kaki tepat di bawahnya pada tinggi lantai (jarak dinding akurat; pengguna tidak harus
 * mengetuk garis lantai). Selain itu titik lantai di bawah ketukan seperti sebelumnya. Bila keduanya
 * gagal dan [rayFallbackM] ada: titik sejauh itu di sepanjang sinar ketukan, kakinya di lantai.
 */
private fun wallFootAt(
    frame: Frame,
    session: Session,
    tap: Offset,
    viewSize: IntSize,
    phoneHeightM: Float,
    rayFallbackM: Float?,
): FloorPoint? {
    val floor = lowestFloorPlane(session)
    val floorY = floor?.centerPose?.ty() ?: (frame.camera.displayOrientedPose.ty() - phoneHeightM)
    val bodyHit = runCatching {
        frame.hitTest(tap.x, tap.y).firstOrNull { hit ->
            hit.distance <= MAX_TAP_DISTANCE_M && when (val t = hit.trackable) {
                is DepthPoint, is Point -> true
                is Plane -> t.type == Plane.Type.VERTICAL && t.trackingState == TrackingState.TRACKING
                else -> false
            }
        }
    }.getOrNull()
    if (bodyHit != null) {
        val p = bodyHit.hitPose
        if (p.ty() > floorY + BODY_TAP_ABOVE_FLOOR_M) {
            return FloorPoint(floor, Pose.makeTranslation(p.tx(), floorY, p.tz()), session)
        }
    }
    floorPointAt(frame, session, tap, viewSize, phoneHeightM)?.let { return it }
    val distance = rayFallbackM ?: return null
    val (origin, direction) = cameraRay(frame, tap, viewSize) ?: return null
    return FloorPoint(
        floor,
        Pose.makeTranslation(origin[0] + direction[0] * distance, floorY, origin[2] + direction[2] * distance),
        session,
    )
}

/** Permukaan (dinding/lantai) yang ada tepat di tengah layar, atau null. */
private fun surfaceAtCenter(frame: Frame, size: IntSize): SurfaceType? {
    for (hit in frame.hitTest(size.width / 2f, size.height / 2f)) {
        val plane = hit.trackable as? Plane ?: continue
        if (plane.trackingState != TrackingState.TRACKING || !plane.isPoseInPolygon(hit.hitPose)) continue
        return plane.type.toSurfaceType() ?: continue
    }
    return null
}

/** VERTICAL = dinding, HORIZONTAL_UPWARD_FACING = lantai; plafon tidak dipakai. */
private fun Plane.Type.toSurfaceType(): SurfaceType? = when (this) {
    Plane.Type.VERTICAL -> SurfaceType.DINDING
    Plane.Type.HORIZONTAL_UPWARD_FACING -> SurfaceType.LANTAI
    else -> null
}

private fun Plane.toPlaneSample(): PlaneSample? {
    // Plane yang sudah digabung ke plane lain (subsumed) tidak dihitung dua kali.
    if (trackingState != TrackingState.TRACKING || subsumedBy != null) return null
    val surface = type.toSurfaceType() ?: return null
    return PlaneSample(surface = surface, extentXM = extentX, extentZM = extentZ)
}

internal fun Anchor.detachQuietly() {
    runCatching { detach() }
}

// ── Mode klasik: CameraX + Canvas ────────────────────────────────────────────

@Composable
private fun ClassicCameraLayer(
    viewModel: ARVisualizerViewModel,
    state: ARPreviewState,
    chromePadding: PaddingValues,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    var granted by remember { mutableStateOf(context.hasCameraPermission()) }
    var askedBefore by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        granted = ok
        askedBefore = true
    }
    // Izin bisa diubah lewat Pengaturan selama aplikasi di latar belakang.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { granted = context.hasCameraPermission() }

    if (granted) {
        ARCameraLayer(viewModel = viewModel, state = state)
    } else {
        // Ditolak permanen ("Jangan tanya lagi"): hanya Pengaturan yang bisa mengubahnya.
        val needsSettings = askedBefore && activity != null &&
            !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)
        CameraPermissionCard(
            needsSettings = needsSettings,
            onRequest = { launcher.launch(Manifest.permission.CAMERA) },
            onOpenSettings = { context.openAppSettings() },
            contentPadding = chromePadding,
        )
    }
}

private fun Context.hasCameraPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

private fun Context.openAppSettings() {
    startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}

// ── Pengecekan & pemasangan ARCore ───────────────────────────────────────────

/**
 * Cek dukungan ARCore (ArCoreApk.checkAvailabilityAsync) dan alur pasang/perbarui Google Play
 * Services for AR (ArCoreApk.requestInstall), mengikuti pola resmi: requestInstall(…, true) dari
 * tombol, lalu requestInstall(…, false) saat activity kembali aktif untuk membaca hasilnya.
 */
@Stable
internal class ArCoreInstaller(
    private val activity: Activity?,
    private val onResult: (ArFallbackReason) -> Unit,
) {
    var checkRequest by mutableIntStateOf(0)
        private set
    private var awaitingInstall = false

    /** Jalankan ulang pengecekan dukungan ARCore. */
    fun recheck() {
        checkRequest++
    }

    /** Membuka dialog pasang/perbarui Google Play Services for AR (Play Store). */
    fun requestInstall() = install(userRequested = true)

    fun onResume() {
        if (!awaitingInstall) return
        awaitingInstall = false
        install(userRequested = false)
    }

    private fun install(userRequested: Boolean) {
        val host = activity ?: return recheck()
        try {
            val status = ArCoreApk.getInstance().requestInstall(host, userRequested)
            if (status == ArCoreApk.InstallStatus.INSTALL_REQUESTED) {
                // ARCore menjeda activity & membuka Play Store; hasilnya dibaca di onResume().
                awaitingInstall = true
            } else {
                recheck()
            }
        } catch (_: UnavailableUserDeclinedInstallationException) {
            onResult(ArFallbackReason.INSTALL_DECLINED)
        } catch (_: UnavailableDeviceNotCompatibleException) {
            onResult(ArFallbackReason.UNSUPPORTED)
        } catch (_: Exception) {
            onResult(ArFallbackReason.CHECK_FAILED)
        }
    }
}

/** Mengecek ARCore saat layar AR dibuka dan setiap [ArCoreInstaller.recheck]. */
@Composable
internal fun rememberArCoreInstaller(viewModel: ARVisualizerViewModel): ArCoreInstaller {
    val appContext = LocalContext.current.applicationContext
    val activity = LocalActivity.current
    val installer = remember(activity, viewModel) { ArCoreInstaller(activity, viewModel::onArCoreAvailability) }
    LaunchedEffect(installer, installer.checkRequest) {
        viewModel.onArCoreAvailability(awaitArCoreAvailability(appContext).toFallbackReason())
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { installer.onResume() }
    return installer
}

private suspend fun awaitArCoreAvailability(context: Context): ArCoreApk.Availability {
    repeat(AVAILABILITY_ATTEMPTS) {
        val availability = suspendCancellableCoroutine<ArCoreApk.Availability> { continuation ->
            ArCoreApk.getInstance().checkAvailabilityAsync(context) { result ->
                if (continuation.isActive) continuation.resume(result)
            }
        }
        // UNKNOWN_CHECKING: ARCore masih bertanya ke Play Store; tunggu sebentar lalu cek ulang.
        if (!availability.isTransient) return availability
        delay(AVAILABILITY_RETRY_MS)
    }
    return ArCoreApk.Availability.UNKNOWN_TIMED_OUT
}

private fun ArCoreApk.Availability.toFallbackReason(): ArFallbackReason = when (this) {
    ArCoreApk.Availability.SUPPORTED_INSTALLED -> ArFallbackReason.NONE
    ArCoreApk.Availability.SUPPORTED_NOT_INSTALLED -> ArFallbackReason.NOT_INSTALLED
    ArCoreApk.Availability.SUPPORTED_APK_TOO_OLD -> ArFallbackReason.NEEDS_UPDATE
    ArCoreApk.Availability.UNSUPPORTED_DEVICE_NOT_CAPABLE -> ArFallbackReason.UNSUPPORTED
    // UNKNOWN_ERROR, UNKNOWN_CHECKING, UNKNOWN_TIMED_OUT
    else -> ArFallbackReason.CHECK_FAILED
}
