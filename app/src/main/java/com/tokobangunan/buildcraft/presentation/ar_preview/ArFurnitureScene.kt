package com.tokobangunan.buildcraft.presentation.ar_preview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntSize
import com.google.android.filament.MaterialInstance
import com.google.ar.core.Anchor
import com.google.ar.core.Frame
import com.google.ar.core.Plane
import com.google.ar.core.Pose
import com.google.ar.core.Session
import com.google.ar.core.TrackingState
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.domain.ar.FloorRay
import com.tokobangunan.buildcraft.domain.ar.FurniturePlacementMath
import com.tokobangunan.buildcraft.domain.ar.ManualWall
import com.tokobangunan.buildcraft.domain.model.PlacedFurniture
import com.tokobangunan.buildcraft.domain.model.PlacementWarning
import io.github.sceneview.ModelLoadState
import io.github.sceneview.SceneScope
import io.github.sceneview.ar.ARSceneScope
import io.github.sceneview.loaders.MaterialLoader
import io.github.sceneview.loaders.ModelLoader
import io.github.sceneview.math.Direction
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.math.Size
import io.github.sceneview.node.ContactShadowContext
import io.github.sceneview.node.ContactShadowFootprint
import io.github.sceneview.node.Node
import io.github.sceneview.rememberModelLoadState
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/*
 * Penempatan perabot 3D di ARSceneView (Fase 3).
 *
 * - Ketuk lantai (atau dinding untuk hiasan dinding) → anchor ARCore + ModelNode .glb skala 1:1.
 * - Seret satu jari → perabot terpilih bergeser di bidangnya; anchor baru dibuat saat jari diangkat.
 * - Putar dua jari / tombol 15° → yaw perabot lantai. Cubit tidak mengubah ukuran (skala terkunci).
 * - Bayangan kontak + Light Estimation (ENVIRONMENTAL_HDR) + oklusi Depth API dari ARSceneView.
 * - Model gagal dimuat / tidak ada → kotak transparan seukuran dimensi resmi.
 */

/** Prefiks nama node akar tiap perabot; dipakai untuk mengenali perabot yang diketuk. */
private const val NODE_PREFIX = "perabot:"

/** Garis seleksi di sekeliling alas: jarak dari tepi perabot, tebal, dan tinggi batang. */
private const val OUTLINE_MARGIN_M = 0.03f
private const val OUTLINE_BAR_M = 0.012f
private const val OUTLINE_HEIGHT_M = 0.004f

/** Bayangan kontak: luas quad di luar alas dan jarak pudarnya. */
private const val SHADOW_MARGIN_M = 0.25f
private const val SHADOW_FADE_M = 0.15f

/** Plane lantai lain dianggap "lantai yang sama" bila selisih tingginya di bawah ini. */
private const val SAME_FLOOR_M = 0.15f

/** Kotak pengganti model: putih transparan, terlihat di lantai gelap maupun terang. */
private val PlaceholderFill = Color(1f, 1f, 1f, 0.35f)
private val OutlineColor = Color(0xFF9DC08B)

internal enum class ModelStatus { LOADING, READY, FAILED }

/**
 * Anchor satu perabot. [plane] = plane ARCore tempatnya menempel (null bila lantai/dinding perkiraan).
 * [offset] = geseran hasil seret dalam ruang anchor. Anchor sengaja tidak dibuat ulang setelah
 * diseret: AnchorNode baru akan membuat ulang node model (model berkedip / dimuat ulang).
 */
internal data class FurnitureAnchor(
    val anchor: Anchor,
    val onWall: Boolean,
    val plane: Plane?,
    val offset: Position = Position(0f),
) {
    /** Pose dunia titik asal perabot (anchor + geseran). */
    val pose: Pose get() = anchor.pose.compose(Pose.makeTranslation(offset.x, offset.y, offset.z))
}

/**
 * State penempatan yang hidup selama layar AR terbuka. Anchor & status model di sini
 * (bukan ViewModel) karena anchor ARCore hanya valid selama sesi kamera.
 * Antrean gestur hanya disentuh di main thread (callback gestur & frame SceneView).
 */
@Stable
internal class FurnitureSceneController {
    val anchors = mutableStateMapOf<Long, FurnitureAnchor>()
    val modelStatus = mutableStateMapOf<Long, ModelStatus>()

    /** Geseran sementara (ruang anchor) perabot yang sedang diseret. */
    var dragOffset by mutableStateOf<Position?>(null)
        private set

    /** Putaran dua jari yang belum disimpan ke ViewModel (derajat). */
    var liveRotationDeg by mutableFloatStateOf(0f)
        private set

    private var pendingDrag: Offset? = null
    private var pendingDragEnd = false

    fun queueDrag(position: Offset) {
        pendingDrag = position
    }

    fun queueDragEnd() {
        pendingDragEnd = true
    }

    fun addLiveRotation(deltaDeg: Float) {
        liveRotationDeg += deltaDeg
    }

    /** Menyerahkan putaran dua jari yang terkumpul; nilainya direset. */
    fun takeLiveRotation(): Float = liveRotationDeg.also { liveRotationDeg = 0f }

    fun release(instanceId: Long) {
        anchors.remove(instanceId)?.anchor?.detachQuietly()
        modelStatus.remove(instanceId)
    }

    fun releaseAll() {
        anchors.values.forEach { it.anchor.detachQuietly() }
        anchors.clear()
        modelStatus.clear()
        dragOffset = null
        liveRotationDeg = 0f
        pendingDrag = null
        pendingDragEnd = false
    }

    /** Lepas anchor perabot yang sudah dihapus dari daftar. */
    fun retainOnly(ids: Set<Long>) {
        (anchors.keys - ids).forEach(::release)
        (modelStatus.keys - ids).forEach { modelStatus.remove(it) }
    }

    /**
     * Seret: titik sentuh diproyeksikan ke bidang anchor perabot terpilih (lantai horizontal atau
     * dinding) dan disimpan sebagai [dragOffset] (ruang anchor). Saat jari diangkat, geseran itu
     * menjadi [FurnitureAnchor.offset].
     */
    fun processDrag(frame: Frame, selectedId: Long?, viewSize: IntSize) {
        val drag = pendingDrag.also { pendingDrag = null }
        val end = pendingDragEnd.also { pendingDragEnd = false }
        val target = selectedId?.let { anchors[it] }
        if (target == null) {
            dragOffset = null
            return
        }
        if (drag != null && frame.camera.trackingState == TrackingState.TRACKING) {
            val pose = target.anchor.pose
            val (origin, direction) = cameraRay(frame, drag, viewSize) ?: return
            val normal = if (target.onWall) pose.zAxis else floatArrayOf(0f, 1f, 0f)
            FurniturePlacementMath.intersectPlane(origin, direction, pose.translation, normal, MAX_TAP_DISTANCE_M)
                ?.let { world ->
                    val local = pose.inverse().transformPoint(world)
                    // Tetap di bidangnya: lantai → y = 0, dinding → z = 0 (menempel).
                    dragOffset = if (target.onWall) Position(local[0], local[1], 0f) else Position(local[0], 0f, local[2])
                }
        }
        if (end) {
            val offset = dragOffset ?: return
            dragOffset = null
            anchors[selectedId] = target.copy(offset = offset)
        }
    }

    /**
     * Salinan dari "Duplikat": anchor dibuat di samping perabot asli (sumbu X lokalnya), menghadap
     * arah yang sama.
     */
    fun resolveDuplicates(session: Session, placed: List<PlacedFurniture>, onResolved: (Long, Boolean) -> Unit) {
        for (copy in placed) {
            val sourceId = copy.duplicateOf ?: continue
            if (copy.instanceId in anchors) continue
            val source = anchors[sourceId]
            val sourcePlaced = placed.firstOrNull { it.instanceId == sourceId }
            if (source == null || sourcePlaced == null || source.anchor.trackingState != TrackingState.TRACKING) {
                onResolved(copy.instanceId, false)
                continue
            }
            val offset = FurniturePlacementMath.duplicateOffset(
                widthM = copy.item.widthCm / 100f,
                rotationDeg = if (source.onWall) 0f else sourcePlaced.rotationDeg,
            )
            val pose = source.pose.compose(Pose.makeTranslation(offset[0], offset[1], offset[2]))
            val anchor = createAnchor(source.plane, session, pose)
            if (anchor != null) anchors[copy.instanceId] = FurnitureAnchor(anchor, source.onWall, source.plane)
            onResolved(copy.instanceId, anchor != null)
        }
    }
}

/** Instance id perabot dari node yang diketuk (node model, anak-anaknya, atau bayangannya). */
internal fun Node.furnitureInstanceId(): Long? =
    generateSequence(this) { it.parent }
        .firstNotNullOfOrNull { node -> node.name?.removePrefix(NODE_PREFIX)?.takeIf { node.name != it }?.toLongOrNull() }

/**
 * Ketukan di ruang kosong mode Perabotan:
 * - perabot terpilih yang belum punya anchor (sesi AR baru) → ditaruh ulang di titik ketukan;
 * - ada perabot yang dipilih dari pemilih → ditaruh sebagai perabot baru;
 * - selain itu → seleksi dilepas.
 * Mengembalikan true bila ada perabot yang ditaruh.
 */
internal fun handleFurnitureTap(
    viewModel: ARVisualizerViewModel,
    controller: FurnitureSceneController,
    frame: Frame,
    session: Session,
    tap: Offset,
    viewSize: IntSize,
    manualWall: ManualWall?,
): Boolean {
    val state = viewModel.uiState.value
    val selected = state.placedFurniture.firstOrNull { it.instanceId == state.selectedPlacementId }
    val replace = selected?.takeIf { it.instanceId !in controller.anchors && it.duplicateOf == null }
    val item = replace?.item ?: state.armedFurniture ?: run {
        viewModel.selectPlacement(null)
        return false
    }
    return when (val result = anchorFurnitureAt(item, frame, session, tap, viewSize, state.cameraHeightM.toFloat(), manualWall)) {
        is FurnitureTapResult.Rejected -> {
            viewModel.onPlacementIssue(result.message)
            false
        }
        is FurnitureTapResult.Placed -> {
            viewModel.onPlacementIssue(null)
            val id = replace?.instanceId ?: viewModel.placeArmedFurniture()?.instanceId
            if (id == null) {
                result.anchor.anchor.detachQuietly()
                false
            } else {
                controller.anchors[id] = result.anchor
                true
            }
        }
    }
}

/** Hasil ketukan untuk menaruh perabot. */
internal sealed interface FurnitureTapResult {
    data class Placed(val anchor: FurnitureAnchor) : FurnitureTapResult
    data class Rejected(val message: String) : FurnitureTapResult
}

/** Membuat anchor untuk [item] di titik ketukan: lantai untuk perabot biasa, dinding untuk hiasan dinding. */
internal fun anchorFurnitureAt(
    item: FurnitureItem,
    frame: Frame,
    session: Session,
    tap: Offset,
    viewSize: IntSize,
    phoneHeightM: Float,
    manualWall: ManualWall?,
): FurnitureTapResult {
    if (frame.camera.trackingState != TrackingState.TRACKING) {
        return FurnitureTapResult.Rejected("Pelacakan kamera hilang — gerakkan HP perlahan")
    }
    return if (item.category.mountsOnWall) {
        wallAnchorAt(frame, session, tap, viewSize, manualWall)?.let { FurnitureTapResult.Placed(it) }
            ?: FurnitureTapResult.Rejected(
                "Ketuk dinding yang terdeteksi (garis biru) atau pasang dinding manual di mode Cat"
            )
    } else {
        val point = floorPointAt(frame, session, tap, viewSize, phoneHeightM)
            ?: return FurnitureTapResult.Rejected("Ketuk lantai — arahkan kamera ke lantai lebih dulu")
        // Sisi depan perabot (+Z model) menghadap posisi pengguna saat menaruh.
        val camera = frame.camera.pose
        val p = point.pose
        val yaw = FurniturePlacementMath.yawFacing(p.tx(), p.tz(), camera.tx(), camera.tz()) ?: 0f
        point.anchorAt(Pose(p.translation, FurniturePlacementMath.yawQuaternion(yaw)))
            ?.let { FurnitureTapResult.Placed(FurnitureAnchor(it, onWall = false, plane = point.plane)) }
            ?: FurnitureTapResult.Rejected("Gagal menaruh perabot — coba ketuk lagi")
    }
}

/**
 * Titik dinding di bawah ketukan: plane VERTICAL ARCore bila kena, bila tidak dinding manual
 * (dinding polos). Anchor diputar agar +Z model (muka hiasan) searah normal dinding menghadap
 * kamera dan +Y tetap tegak.
 */
private fun wallAnchorAt(
    frame: Frame,
    session: Session,
    tap: Offset,
    viewSize: IntSize,
    manualWall: ManualWall?,
): FurnitureAnchor? {
    val camera = frame.camera.pose
    val hit = frame.hitTest(tap.x, tap.y).firstOrNull { h ->
        val plane = h.trackable as? Plane
        plane != null && plane.type == Plane.Type.VERTICAL && plane.trackingState == TrackingState.TRACKING &&
            plane.subsumedBy == null && plane.isPoseInPolygon(h.hitPose) && h.distance <= MAX_TAP_DISTANCE_M
    }
    if (hit != null) {
        val plane = hit.trackable as Plane
        val point = hit.hitPose.translation
        val normal = facingCamera(plane.centerPose.yAxis, point, camera)
        val yaw = FurniturePlacementMath.yawFromNormal(normal[0], normal[2]) ?: return null
        val anchor = createAnchor(plane, session, Pose(point, FurniturePlacementMath.yawQuaternion(yaw))) ?: return null
        return FurnitureAnchor(anchor, onWall = true, plane = plane)
    }

    val wall = manualWall ?: return null
    val (origin, direction) = cameraRay(frame, tap, viewSize) ?: return null
    val center = floatArrayOf(wall.centerX, wall.centerY, wall.centerZ)
    val normal = facingCamera(floatArrayOf(sin(wall.yawRad), 0f, cos(wall.yawRad)), center, camera)
    val point = FurniturePlacementMath.intersectPlane(origin, direction, center, normal, MAX_TAP_DISTANCE_M)
        ?: return null
    // Hanya di dalam bentang dinding manual: X lokal dinding = (cos θ, 0, −sin θ), tinggi dari kaki dinding.
    val along = (point[0] - center[0]) * cos(wall.yawRad) - (point[2] - center[2]) * sin(wall.yawRad)
    val up = point[1] - wall.centerY
    if (kotlin.math.abs(along) > wall.widthM / 2f || up < 0f || up > wall.heightM) return null
    val yaw = FurniturePlacementMath.yawFromNormal(normal[0], normal[2]) ?: return null
    val anchor = createAnchor(null, session, Pose(point, FurniturePlacementMath.yawQuaternion(yaw))) ?: return null
    return FurnitureAnchor(anchor, onWall = true, plane = null)
}

/** Normal horizontal [normal] dibalik bila membelakangi kamera. */
private fun facingCamera(normal: FloatArray, point: FloatArray, camera: Pose): FloatArray {
    val nx = normal[0]
    val nz = normal[2]
    val toCamera = (camera.tx() - point[0]) * nx + (camera.tz() - point[2]) * nz
    return if (toCamera < 0f) floatArrayOf(-nx, 0f, -nz) else floatArrayOf(nx, 0f, nz)
}

/** Sinar dari kamera melalui titik layar [tap], dalam koordinat dunia: (asal, arah). */
internal fun cameraRay(frame: Frame, tap: Offset, viewSize: IntSize): Pair<FloatArray, FloatArray>? {
    val ndc = FloorRay.toNdc(tap.x, tap.y, viewSize.width, viewSize.height) ?: return null
    val projection = FloatArray(16)
    frame.camera.getProjectionMatrix(projection, 0, PROJECTION_NEAR_M, PROJECTION_FAR_M)
    val local = FloorRay.cameraDirection(ndc[0], ndc[1], projection) ?: return null
    val camera = frame.camera.displayOrientedPose
    return floatArrayOf(camera.tx(), camera.ty(), camera.tz()) to camera.rotateVector(local)
}

private fun createAnchor(plane: Plane?, session: Session, pose: Pose): Anchor? = runCatching {
    plane?.takeIf { it.trackingState == TrackingState.TRACKING }?.createAnchor(pose) ?: session.createAnchor(pose)
}.getOrNull()

/**
 * Peringatan posisi tiap perabot (dipanggil ±4×/detik):
 * menembus dinding (plane VERTICAL atau dinding manual), di luar lantai, atau lantai perkiraan.
 */
internal fun placementWarnings(
    session: Session,
    placed: List<PlacedFurniture>,
    anchors: Map<Long, FurnitureAnchor>,
    manualWall: ManualWall?,
): Map<Long, PlacementWarning?> {
    val planes = session.getAllTrackables(Plane::class.java)
        .filter { it.trackingState == TrackingState.TRACKING && it.subsumedBy == null }
    val floors = planes.filter { it.type == Plane.Type.HORIZONTAL_UPWARD_FACING }
    val walls = planes.filter { it.type == Plane.Type.VERTICAL }

    return placed.mapNotNull { p ->
        val fa = anchors[p.instanceId] ?: return@mapNotNull null
        if (fa.anchor.trackingState != TrackingState.TRACKING) return@mapNotNull null
        p.instanceId to if (fa.onWall) wallItemWarning(p, fa) else floorItemWarning(p, fa, floors, walls, manualWall)
    }.toMap()
}

private fun floorItemWarning(
    p: PlacedFurniture,
    fa: FurnitureAnchor,
    floors: List<Plane>,
    walls: List<Plane>,
    manualWall: ManualWall?,
): PlacementWarning? {
    val pose = fa.pose
    val q = pose.rotationQuaternion
    val yaw = FurniturePlacementMath.yawOf(q[0], q[1], q[2], q[3]) + Math.toRadians(p.rotationDeg.toDouble()).toFloat()
    val origin = pose.translation
    val w = p.item.widthCm / 100f
    val d = p.item.depthCm / 100f
    val corners = FurniturePlacementMath.footprintCorners(origin[0], origin[2], yaw, w, d)
        .map { floatArrayOf(it[0], origin[1], it[1]) }

    // 1. Menembus dinding terdeteksi: dinding dianggap setinggi ruangan, jadi titik diuji pada
    //    ketinggian pusat plane dinding.
    for (wall in walls) {
        val wallPose = wall.centerPose
        val hit = FurniturePlacementMath.penetratesWall(origin, corners, wallPose.translation, wallPose.yAxis) { c ->
            wall.isPoseInPolygon(Pose.makeTranslation(c[0], wallPose.ty(), c[2]))
        }
        if (hit) return PlacementWarning.INTO_WALL
    }
    manualWall?.let { wall ->
        val center = floatArrayOf(wall.centerX, wall.centerY, wall.centerZ)
        val normal = floatArrayOf(sin(wall.yawRad), 0f, cos(wall.yawRad))
        val within = { c: FloatArray ->
            val along = (c[0] - center[0]) * cos(wall.yawRad) - (c[2] - center[2]) * sin(wall.yawRad)
            kotlin.math.abs(along) <= wall.widthM / 2f
        }
        // Normal dinding manual tidak punya "depan"; perabot selalu berada di sisi pusatnya.
        val n = if (FurniturePlacementMath.signedDistance(origin, center, normal) < 0f) normal.map { -it }.toFloatArray() else normal
        if (FurniturePlacementMath.penetratesWall(origin, corners, center, n, within)) return PlacementWarning.INTO_WALL
    }

    // 2. Di luar lantai: tiap sudut (dikecilkan sedikit) harus berada di salah satu plane lantai setinggi anchor.
    val sameFloor = floors.filter { kotlin.math.abs(it.centerPose.ty() - origin[1]) < SAME_FLOOR_M }
    if (sameFloor.isEmpty()) return if (fa.plane == null) PlacementWarning.FLOOR_ESTIMATED else null
    val inner = FurniturePlacementMath.footprintCorners(
        origin[0], origin[2], yaw,
        max(w - 2 * FurniturePlacementMath.FLOOR_EDGE_TOLERANCE_M, 0.01f),
        max(d - 2 * FurniturePlacementMath.FLOOR_EDGE_TOLERANCE_M, 0.01f),
    )
    val outside = inner.any { c ->
        sameFloor.none { floor -> floor.isPoseInPolygon(Pose.makeTranslation(c[0], floor.centerPose.ty(), c[1])) }
    }
    return if (outside) PlacementWarning.OUTSIDE_FLOOR else null
}

/** Hiasan dinding: keempat sudut bingkai harus berada di dalam plane dinding tempatnya menempel. */
private fun wallItemWarning(p: PlacedFurniture, fa: FurnitureAnchor): PlacementWarning? {
    val plane = fa.plane ?: return null
    val pose = fa.pose
    val hw = p.item.widthCm / 200f
    val hh = p.item.heightCm / 200f
    val outside = listOf(-hw to -hh, hw to -hh, hw to hh, -hw to hh).any { (x, y) ->
        !plane.isPoseInPolygon(Pose.makeTranslation(pose.transformPoint(floatArrayOf(x, y, 0f))))
    }
    return if (outside) PlacementWarning.OUTSIDE_WALL else null
}

/** Material bersama perabot: kotak pengganti & garis seleksi. */
internal class FurnitureMaterials(val placeholder: MaterialInstance, val outline: MaterialInstance)

@Composable
internal fun rememberFurnitureMaterials(materialLoader: MaterialLoader): FurnitureMaterials = remember(materialLoader) {
    FurnitureMaterials(
        placeholder = materialLoader.createUnlitColorInstance(PlaceholderFill),
        outline = materialLoader.createUnlitColorInstance(OutlineColor),
    )
}

/** Semua perabot yang ditaruh, di dalam konten ARSceneView. */
@Composable
internal fun ARSceneScope.PlacedFurnitureNodes(
    placed: List<PlacedFurniture>,
    selectedId: Long?,
    controller: FurnitureSceneController,
    modelLoader: ModelLoader,
    materials: FurnitureMaterials,
) {
    for (p in placed) {
        val fa = controller.anchors[p.instanceId] ?: continue
        key(p.instanceId) {
            val selected = p.instanceId == selectedId
            val w = p.item.widthCm / 100f
            val d = p.item.depthCm / 100f
            val h = p.item.heightCm / 100f
            AnchorNode(anchor = fa.anchor) {
                val offset = (if (selected) controller.dragOffset else null) ?: fa.offset
                val yawDeg = when {
                    fa.onWall -> 0f
                    selected -> p.rotationDeg + controller.liveRotationDeg
                    else -> p.rotationDeg
                }
                Node(
                    position = offset,
                    rotation = Rotation(0f, yawDeg, 0f),
                    apply = { name = NODE_PREFIX + p.instanceId },
                ) {
                    FurnitureModel(
                        item = p.item,
                        onWall = fa.onWall,
                        modelLoader = modelLoader,
                        placeholder = materials.placeholder,
                        onStatus = { controller.modelStatus[p.instanceId] = it },
                    )
                    if (fa.onWall) {
                        ContactShadow(
                            size = Size(w + SHADOW_MARGIN_M, h + SHADOW_MARGIN_M, 0f),
                            context = ContactShadowContext.Wall,
                            normal = Direction(0f, 0f, 1f),
                            footprint = ContactShadowFootprint(halfU = w / 2f, halfV = h / 2f, fade = 0.08f),
                        )
                    } else {
                        ContactShadow(
                            size = Size(w + 2 * SHADOW_MARGIN_M, 0f, d + 2 * SHADOW_MARGIN_M),
                            footprint = ContactShadowFootprint(
                                halfU = w / 2f, halfV = d / 2f, fade = SHADOW_FADE_M, cornerRadius = 0.03f,
                            ),
                        )
                    }
                    if (selected) SelectionOutline(w, if (fa.onWall) h else d, fa.onWall, d, materials.outline)
                }
            }
            if (!fa.onWall) {
                // Oklusi Depth: jangan biarkan noise kedalaman lantai memotong bayangan & garis seleksi.
                GroundContact(
                    center = {
                        val current = controller.anchors[p.instanceId]
                        current?.takeIf { it.anchor.trackingState == TrackingState.TRACKING }?.pose
                            ?.let { Position(it.tx(), it.ty(), it.tz()) }
                    },
                    radius = max(w, d) / 2f + SHADOW_MARGIN_M,
                )
            }
        }
    }
}

/**
 * Model .glb dimuat asinkron (baca file di IO, Filament di main thread — oleh SceneView).
 * Selama memuat / bila gagal / bila produk belum punya model: kotak transparan seukuran resmi.
 * Pivot model sudah di tengah-bawah (lantai) atau tengah-belakang (dinding), jadi tidak ada
 * centerOrigin/scaleToUnits: skala 1:1 sesuai file.
 */
@Composable
private fun SceneScope.FurnitureModel(
    item: FurnitureItem,
    onWall: Boolean,
    modelLoader: ModelLoader,
    placeholder: MaterialInstance,
    onStatus: (ModelStatus) -> Unit,
) {
    val path = item.modelAsset
    val state: ModelLoadState? = if (path != null) rememberModelLoadState(modelLoader, path) else null
    val status = when (state) {
        is ModelLoadState.Ready -> ModelStatus.READY
        is ModelLoadState.Loading -> ModelStatus.LOADING
        is ModelLoadState.Failed, null -> ModelStatus.FAILED
    }
    LaunchedEffect(status) { onStatus(status) }

    if (state is ModelLoadState.Ready) {
        ModelNode(modelInstance = state.instance, autoAnimate = false)
    } else {
        val w = item.widthCm / 100f
        val d = item.depthCm / 100f
        val h = item.heightCm / 100f
        CubeNode(
            size = Size(w, h, d),
            center = if (onWall) Position(0f, 0f, d / 2f) else Position(0f, h / 2f, 0f),
            materialInstance = placeholder,
        )
    }
}

/** Garis seleksi: bingkai tipis di sekeliling alas (lantai) atau bingkai hiasan (dinding). */
@Composable
private fun SceneScope.SelectionOutline(
    width: Float,
    length: Float,
    onWall: Boolean,
    depth: Float,
    material: MaterialInstance,
) {
    val hw = width / 2f + OUTLINE_MARGIN_M
    val hl = length / 2f + OUTLINE_MARGIN_M
    val spanX = 2 * hw + OUTLINE_BAR_M
    val spanL = 2 * hl + OUTLINE_BAR_M
    if (onWall) {
        // Bidang X–Y, sedikit di depan muka hiasan.
        val z = depth + 0.005f
        CubeNode(size = Size(spanX, OUTLINE_BAR_M, OUTLINE_HEIGHT_M), center = Position(0f, hl, z), materialInstance = material)
        CubeNode(size = Size(spanX, OUTLINE_BAR_M, OUTLINE_HEIGHT_M), center = Position(0f, -hl, z), materialInstance = material)
        CubeNode(size = Size(OUTLINE_BAR_M, spanL, OUTLINE_HEIGHT_M), center = Position(hw, 0f, z), materialInstance = material)
        CubeNode(size = Size(OUTLINE_BAR_M, spanL, OUTLINE_HEIGHT_M), center = Position(-hw, 0f, z), materialInstance = material)
    } else {
        // Bidang X–Z, tepat di atas lantai.
        val y = OUTLINE_HEIGHT_M / 2f + 0.002f
        CubeNode(size = Size(spanX, OUTLINE_HEIGHT_M, OUTLINE_BAR_M), center = Position(0f, y, hl), materialInstance = material)
        CubeNode(size = Size(spanX, OUTLINE_HEIGHT_M, OUTLINE_BAR_M), center = Position(0f, y, -hl), materialInstance = material)
        CubeNode(size = Size(OUTLINE_BAR_M, OUTLINE_HEIGHT_M, spanL), center = Position(hw, y, 0f), materialInstance = material)
        CubeNode(size = Size(OUTLINE_BAR_M, OUTLINE_HEIGHT_M, spanL), center = Position(-hw, y, 0f), materialInstance = material)
    }
}
