package com.tokobangunan.buildcraft.presentation.ar_preview.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.data.model.AssetSources
import com.tokobangunan.buildcraft.data.model.FurnitureCategory
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.RoomType
import com.tokobangunan.buildcraft.domain.ar.FurniturePlacementMath
import com.tokobangunan.buildcraft.domain.model.PlacedFurniture
import com.tokobangunan.buildcraft.domain.model.PlacedFurnitureTotals
import com.tokobangunan.buildcraft.presentation.components.AppChip
import com.tokobangunan.buildcraft.presentation.components.AppIconButton
import com.tokobangunan.buildcraft.presentation.components.AppIcons
import com.tokobangunan.buildcraft.presentation.components.FurnitureImage
import com.tokobangunan.buildcraft.presentation.components.IconButtonStyle
import com.tokobangunan.buildcraft.presentation.components.displayName
import com.tokobangunan.buildcraft.presentation.components.formatRupiah
import com.tokobangunan.buildcraft.presentation.components.priceLabel
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.GlassFill
import com.tokobangunan.buildcraft.presentation.theme.Sage800
import com.tokobangunan.buildcraft.presentation.theme.Sage50
import com.tokobangunan.buildcraft.presentation.theme.Sand
import com.tokobangunan.buildcraft.presentation.theme.Surface
import com.tokobangunan.buildcraft.presentation.theme.TextOnDark
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs

/*
 * Mode Perabotan ARCore (Fase 3): pemilih perabot berkartu, kontrol perabot terpilih,
 * dan ringkasan perabot yang sudah ditaruh.
 */

/** Status model 3D perabot terpilih, untuk label di kartu kontrol. */
internal enum class FurnitureModelState { LOADING, READY, MISSING }

/**
 * Pemilih perabot: filter kategori & ruangan, lalu kartu produk (foto, merek, nama, dimensi,
 * warna/material, harga, skor kecocokan, sumber & lisensi aset). Mengetuk kartu memilih perabot
 * untuk ditaruh pada ketukan berikutnya di lantai/dinding.
 */
@Composable
internal fun FurniturePickerPanel(
    catalog: List<FurnitureItem>,
    detectedRoom: RoomType,
    armedId: String?,
    onArm: (FurnitureItem) -> Unit,
    onOpenDetail: (FurnitureItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    var categoryName by rememberSaveable { mutableStateOf<String?>(null) }
    // Default: ruangan yang terdeteksi/dipilih; "Semua" menampilkan seluruh katalog.
    var allRooms by rememberSaveable { mutableStateOf(false) }
    val category = categoryName?.let { name -> FurnitureCategory.entries.firstOrNull { it.name == name } }
    val visible = remember(catalog, category, allRooms, detectedRoom) {
        catalog.filter { item ->
            (category == null || item.category == category) &&
                (allRooms || detectedRoom == RoomType.SEMUA || item.roomCategory == detectedRoom)
        }
    }
    val categories = remember(catalog) { FurnitureCategory.entries.filter { c -> catalog.any { it.category == c } } }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "room") {
                AppChip(
                    label = if (allRooms) "Semua ruangan" else detectedRoom.shortLabel(),
                    selected = !allRooms,
                    onClick = { allRooms = !allRooms },
                    leadingIcon = AppIcons.Home,
                    onGlass = true,
                )
            }
            item(key = "all") {
                AppChip(label = "Semua", selected = category == null, onClick = { categoryName = null }, onGlass = true)
            }
            items(categories, key = { it.name }) { c ->
                AppChip(
                    label = c.displayName,
                    selected = c == category,
                    onClick = { categoryName = if (c == category) null else c.name },
                    onGlass = true,
                )
            }
        }
        if (visible.isEmpty()) {
            Text(
                "Tidak ada perabot ${category?.displayName?.lowercase() ?: ""} untuk ruangan ini — ketuk chip ruangan untuk melihat semua.",
                style = AppText.Caption,
                color = TextOnDark,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(visible, key = { it.id }) { item ->
                    FurniturePickerCard(
                        item = item,
                        armed = item.id == armedId,
                        onArm = { onArm(item) },
                        onOpenDetail = { onOpenDetail(item) },
                    )
                }
            }
        }
    }
}

private fun RoomType.shortLabel(): String = displayName.substringBefore(" /").substringBefore(" &")

@Composable
private fun FurniturePickerCard(
    item: FurnitureItem,
    armed: Boolean,
    onArm: () -> Unit,
    onOpenDetail: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val source = AssetSources.byKey(item.assetSource)
    Column(
        modifier = Modifier
            .width(196.dp)
            .clip(shape)
            .background(Surface)
            .then(if (armed) Modifier.border(3.dp, Forest, shape) else Modifier)
            .clickable(role = Role.RadioButton, onClickLabel = "Pilih untuk ditaruh", onClick = onArm)
            .semantics {
                selected = armed
                contentDescription = "${item.brand} ${item.displayName()}, ${item.dimensionLabel}, " +
                    "${item.priceLabel()}, kecocokan ${item.matchScore} persen"
            }
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box {
            FurnitureImage(
                item = item,
                modifier = Modifier.fillMaxWidth().height(84.dp).clip(RoundedCornerShape(12.dp)),
                iconSize = 28.dp
            )
            if (item.matchScore > 0) {
                Text(
                    "${item.matchScore}% cocok",
                    style = AppText.Caption,
                    color = TextOnDark,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (item.isRecommended) Forest else GlassFill)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            // Detail produk (sumber, ukuran resmi, tautan) tanpa memilih kartu.
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(48.dp)
                    .clickable(role = Role.Button, onClickLabel = "Lihat detail ${item.displayName()}", onClick = onOpenDetail),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier.size(28.dp).clip(CircleShape).background(Surface.copy(alpha = 0.92f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(AppIcons.ChevronRight, contentDescription = null, tint = TextPrimaryDs, modifier = Modifier.size(18.dp))
                }
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(item.brand, style = AppText.Caption, color = TextSecondaryDs, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(item.displayName(), style = AppText.LabelM, color = TextPrimaryDs, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(item.dimensionLabel, style = AppText.Caption, color = TextPrimaryDs, maxLines = 1)
        Text(
            listOf(item.color, item.material).filter { it.isNotBlank() }.joinToString(" • "),
            style = AppText.Caption, color = TextSecondaryDs, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Text(
            item.priceLabel(short = true),
            style = AppText.LabelM,
            color = if (item.hasVerifiedPrice) Forest else TextSecondaryDs,
            maxLines = 1
        )
        if (source != null) {
            Text(
                "${source.name.substringBefore(" (")} • ${source.license}" + if (source.nonCommercial) " • non-komersial" else "",
                style = AppText.Caption,
                color = if (source.nonCommercial) Color(0xFF7A4B12) else Sage800,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (source.nonCommercial) Sand.copy(alpha = 0.25f) else Sage50)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

/**
 * Kontrol perabot terpilih: label (merek, nama, dimensi, harga), status model 3D, peringatan
 * posisi, lalu tombol putar ±15°, duplikat, hapus, keranjang, dan selesai. Semua ≥ 48 dp.
 */
@Composable
internal fun PlacedFurnitureControls(
    placed: PlacedFurniture,
    modelState: FurnitureModelState,
    anchored: Boolean,
    onRotate: (Float) -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onAddToCart: () -> Unit,
    onOpenDetail: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val item = placed.item
    val wall = item.category.mountsOnWall
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(GlassFill)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FurnitureImage(item = item, modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)), iconSize = 22.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(item.brand, style = AppText.Caption, color = TextOnDark.copy(alpha = 0.8f), maxLines = 1)
                Text(item.displayName(), style = AppText.TitleS, color = TextOnDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${item.dimensionLabel} • skala 1:1 • ${item.priceLabel(short = true)}",
                    style = AppText.Caption, color = TextOnDark.copy(alpha = 0.88f), maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            AppIconButton(
                icon = AppIcons.External,
                contentDescription = "Detail ${item.displayName()}",
                onClick = onOpenDetail,
                style = IconButtonStyle.Glass,
                size = 48.dp
            )
        }
        when {
            !anchored -> StatusLine("Belum tampil di sesi ini — ketuk lantai untuk menaruh kembali", null)
            modelState == FurnitureModelState.LOADING -> StatusLine("Memuat model 3D…", loading = true)
            modelState == FurnitureModelState.MISSING ->
                StatusLine("Model 3D belum tersedia — kotak menunjukkan ukuran resmi", null)
        }
        placed.warning?.let { StatusLine(it.message, null, warning = true) }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val step = FurniturePlacementMath.ROTATION_STEP_DEG
            AppIconButton(
                icon = AppIcons.Rotate,
                contentDescription = if (wall) "Hiasan dinding tidak bisa diputar" else "Putar ${step.toInt()}° berlawanan jarum jam",
                onClick = { if (!wall) onRotate(step) },
                style = IconButtonStyle.Glass, size = 48.dp,
                modifier = Modifier.graphicsMirror()
            )
            AppIconButton(
                icon = AppIcons.Rotate,
                contentDescription = if (wall) "Hiasan dinding tidak bisa diputar" else "Putar ${step.toInt()}° searah jarum jam",
                onClick = { if (!wall) onRotate(-step) },
                style = IconButtonStyle.Glass, size = 48.dp
            )
            AppIconButton(
                icon = AppIcons.Layers,
                contentDescription = "Duplikat perabot",
                onClick = onDuplicate,
                style = IconButtonStyle.Glass, size = 48.dp
            )
            AppIconButton(
                icon = AppIcons.Trash,
                contentDescription = "Hapus perabot ini",
                onClick = onDelete,
                style = IconButtonStyle.Glass, size = 48.dp
            )
            AppIconButton(
                icon = AppIcons.Bag,
                contentDescription = "Masukkan ke keranjang",
                onClick = onAddToCart,
                style = IconButtonStyle.Glass, size = 48.dp
            )
            AppIconButton(
                icon = AppIcons.Check,
                contentDescription = "Selesai, pilih perabot lain",
                onClick = onDone,
                style = IconButtonStyle.Dark, size = 52.dp
            )
        }
    }
}

/** Ikon putar dicerminkan untuk arah berlawanan jarum jam. */
private fun Modifier.graphicsMirror(): Modifier = graphicsLayer { scaleX = -1f }

@Composable
private fun StatusLine(text: String, loading: Boolean?, warning: Boolean = false) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (warning) Color(0xCC8A4B00) else Color.White.copy(alpha = 0.14f))
            .heightIn(min = 32.dp)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        if (loading == true) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = TextOnDark, strokeWidth = 2.dp)
        }
        Text(text, style = AppText.Caption, color = TextOnDark)
    }
}

/**
 * Ringkasan perabot di ruangan: jumlah, total harga terverifikasi, dan berapa yang harganya
 * belum dicek. Chip perabot untuk memilih ulang perabot yang sudah ditaruh.
 */
@Composable
internal fun PlacedFurnitureSummary(
    placed: List<PlacedFurniture>,
    selectedId: Long?,
    onSelect: (Long) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (placed.isEmpty()) return
    val totals = PlacedFurnitureTotals.of(placed)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(placed, key = { it.instanceId }) { p ->
                val sel = p.instanceId == selectedId
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Surface)
                        .then(if (sel) Modifier.border(3.dp, Forest, RoundedCornerShape(14.dp)) else Modifier)
                        .then(if (p.warning != null) Modifier.border(2.dp, Color(0xFFE08A1E), RoundedCornerShape(14.dp)) else Modifier)
                        .clickable(role = Role.RadioButton, onClick = { onSelect(p.instanceId) })
                        .semantics {
                            selected = sel
                            contentDescription = "Pilih ${p.item.displayName()} di ruangan" +
                                (p.warning?.let { ", ${it.message}" } ?: "")
                        }
                        .padding(3.dp)
                ) {
                    FurnitureImage(item = p.item, modifier = Modifier.clip(RoundedCornerShape(11.dp)), iconSize = 20.dp)
                }
            }
            item(key = "clear") {
                AppIconButton(
                    icon = AppIcons.X,
                    contentDescription = "Hapus semua perabot dari ruangan",
                    onClick = onClearAll,
                    style = IconButtonStyle.Glass,
                    size = 48.dp
                )
            }
        }
        Text(
            totalsLabel(totals),
            style = AppText.Caption,
            color = TextOnDark,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
    }
}

/** "3 perabot • Rp 2.500.000 + 1 harga perlu dicek" / "3 perabot • harga perlu diverifikasi". */
internal fun totalsLabel(totals: PlacedFurnitureTotals): String = buildString {
    append("${totals.itemCount} perabot di ruangan")
    when {
        totals.verifiedCount == 0 -> append(" • harga perlu diverifikasi")
        totals.unverifiedCount == 0 -> append(" • total ${formatRupiah(totals.verifiedTotal)}")
        else -> append(" • ${formatRupiah(totals.verifiedTotal)} + ${totals.unverifiedCount} harga perlu dicek")
    }
}
