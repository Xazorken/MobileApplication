package com.tokobangunan.buildcraft.presentation.ar_preview

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.domain.model.ARPreviewState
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
import com.tokobangunan.buildcraft.presentation.components.AppIcons
import com.tokobangunan.buildcraft.presentation.components.displayName

// Fase 7: dipisah dari ARVisualizerScreen.kt (mode Perabotan: ARCore & klasik).
/**
 * Mode Perabotan dengan ARCore (Fase 3): pilih perabot → ketuk lantai/dinding → model 3D skala 1:1.
 * Perabot terpilih bisa diseret, diputar (dua jari atau tombol 15°), diduplikat, dan dihapus.
 */
@Composable
internal fun BoxScope.ArFurnitureOverlay(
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
internal fun BoxScope.FurnitureModeOverlay(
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
