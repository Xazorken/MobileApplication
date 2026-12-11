package com.tokobangunan.buildcraft.presentation.ar_preview.components

import com.tokobangunan.buildcraft.presentation.theme.ForestInk
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.data.model.RoomType
import com.tokobangunan.buildcraft.presentation.ar_preview.ARMode
import com.tokobangunan.buildcraft.presentation.components.AppChip
import com.tokobangunan.buildcraft.presentation.components.AppIconButton
import com.tokobangunan.buildcraft.presentation.components.AppIcons
import com.tokobangunan.buildcraft.presentation.components.IconButtonStyle
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.GlassFill
import com.tokobangunan.buildcraft.presentation.theme.Radius
import com.tokobangunan.buildcraft.presentation.theme.Sand
import com.tokobangunan.buildcraft.presentation.theme.Success
import com.tokobangunan.buildcraft.presentation.theme.Surface
import com.tokobangunan.buildcraft.presentation.theme.TextOnDark

/*
 * Kontrol kaca (glass) yang melayang di atas kamera — Figma 03/04/05 · AR.
 * Backdrop-blur Figma didekati dengan isian transparan GlassFill.
 */

/** Gradasi gelap atas/bawah agar kontrol putih tetap terbaca di atas kamera. */
@Composable
internal fun ARScrim(top: Boolean, height: Dp, modifier: Modifier = Modifier) {
    val dark = Color.Black.copy(alpha = if (top) 0.42f else 0.5f)
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.verticalGradient(
                    if (top) listOf(dark, Color.Transparent) else listOf(Color.Transparent, dark)
                )
            )
    )
}

/** Baris atas: kembali • mode switcher Cat | Keramik | Perabotan • kamera. */
@Composable
internal fun ARTopBar(
    mode: ARMode,
    onModeChange: (ARMode) -> Unit,
    onBack: () -> Unit,
    /** Fase 7: ringkasan "Desain Ruangan Saya" sesi ini (menggantikan tombol foto yang belum ada). */
    onSummary: () -> Unit,
    summaryCount: Int = 0,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIconButton(
            icon = AppIcons.ArrowLeft,
            contentDescription = "Kembali",
            onClick = onBack,
            style = IconButtonStyle.Glass,
            size = 42.dp
        )
        Spacer(Modifier.weight(1f))
        ARModeSwitcher(selected = mode, onSelect = onModeChange)
        Spacer(Modifier.weight(1f))
        AppIconButton(
            icon = AppIcons.Layers,
            contentDescription = if (summaryCount > 0) "Ringkasan desain, $summaryCount item" else "Ringkasan desain",
            onClick = onSummary,
            style = IconButtonStyle.Glass,
            size = 42.dp,
            badgeCount = summaryCount
        )
    }
}

internal fun ARMode.icon(): ImageVector = when (this) {
    ARMode.CAT -> AppIcons.Paint
    ARMode.KERAMIK -> AppIcons.Tiles
    ARMode.PERABOTAN -> AppIcons.Sofa
}

/** Segmented pill kaca; segmen aktif putih + ikon (Figma "Mode switcher"). */
@Composable
internal fun ARModeSwitcher(
    selected: ARMode,
    onSelect: (ARMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(Radius.Pill)
            .background(GlassFill)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ARMode.entries.forEach { m ->
            val isSel = m == selected
            Row(
                modifier = Modifier
                    .heightIn(min = 40.dp) // total pill 48dp = touch target minimum
                    .clip(Radius.Pill)
                    .background(if (isSel) Surface else Color.Transparent)
                    .clickable(role = Role.Tab) { onSelect(m) }
                    .semantics { this.selected = isSel }
                    .padding(horizontal = if (isSel) 12.dp else 10.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSel) Icon(m.icon(), contentDescription = null, tint = ForestInk, modifier = Modifier.size(14.dp))
                Text(m.label, style = AppText.LabelM, color = if (isSel) ForestInk else TextOnDark, maxLines = 1)
            }
        }
    }
}

/** Pill kaca kecil berisi ikon/titik + teks Caption. */
@Composable
internal fun GlassPill(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    dotColor: Color? = null,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .clip(Radius.Pill)
            .background(GlassFill)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick).minimumInteractiveComponentSize() else Modifier)
            .padding(start = 10.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (dotColor != null) Box(Modifier.size(8.dp).clip(CircleShape).background(dotColor))
        if (icon != null) Icon(icon, contentDescription = null, tint = TextOnDark, modifier = Modifier.size(13.dp))
        Text(text, style = AppText.Caption, color = TextOnDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Pill status deteksi bidang (titik hijau saat tracking aktif / bidang dikunci). */
@Composable
internal fun DetectionPill(
    text: String,
    live: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) = GlassPill(text = text, modifier = modifier, dotColor = if (live) Success else Sand, onClick = onClick)

/** Pilihan ruangan (mengubah rekomendasi perabotan lewat ViewModel). */
@Composable
internal fun RoomSelectorRow(
    selected: RoomType,
    onSelect: (RoomType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(
            RoomType.RUANG_TAMU, RoomType.KAMAR_TIDUR, RoomType.DAPUR,
            RoomType.RUANG_KERJA, RoomType.KAMAR_MANDI, RoomType.TERAS
        ).forEach { room ->
            AppChip(
                label = room.displayName,
                selected = room == selected,
                onClick = { onSelect(room) },
                onGlass = true
            )
        }
    }
}

/**
 * Alat bantu kamera (Cat/Keramik): before/after, kunci bidang, tinggi HP.
 * Fitur lama tetap ada, tampil sebagai IconButton kaca 40dp.
 */
@Composable
internal fun ARSideTools(
    splitActive: Boolean,
    onToggleSplit: () -> Unit,
    planeLocked: Boolean,
    onTogglePlaneLock: () -> Unit,
    cameraHeightM: Double,
    onCycleCameraHeight: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppIconButton(
            icon = AppIcons.Split,
            contentDescription = if (splitActive) "Matikan sebelum/sesudah" else "Bandingkan sebelum/sesudah",
            onClick = onToggleSplit,
            style = if (splitActive) IconButtonStyle.Light else IconButtonStyle.Glass,
            size = 40.dp
        )
        AppIconButton(
            icon = if (planeLocked) Icons.Default.Lock else Icons.Default.LockOpen,
            contentDescription = if (planeLocked) "Buka kunci bidang" else "Kunci bidang",
            onClick = onTogglePlaneLock,
            style = if (planeLocked) IconButtonStyle.Light else IconButtonStyle.Glass,
            size = 40.dp
        )
        CameraHeightButton(cameraHeightM = cameraHeightM, onClick = onCycleCameraHeight)
    }
}

/** Tinggi ponsel dari lantai (1,4 → 1,6 → 1,0 m); dipakai penggaris klasik dan dinding AR tanpa lantai. */
@Composable
internal fun CameraHeightButton(
    cameraHeightM: Double,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val heightLabel = String.format(java.util.Locale("id", "ID"), "%.1f m", cameraHeightM)
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(40.dp)
            .clip(CircleShape)
            .background(GlassFill)
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Tinggi HP $heightLabel, ketuk untuk mengganti" },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(AppIcons.Ruler, contentDescription = null, tint = TextOnDark, modifier = Modifier.size(12.dp))
            Text(heightLabel, style = AppText.Caption.copy(fontSize = AppText.Caption.fontSize * 0.82f), color = TextOnDark)
        }
    }
}

/**
 * Pill penggaris AR 2 sisi (P × L = luas). Kosong → petunjuk cara mengukur.
 */
@Composable
internal fun ARRulerPill(
    lengthM: Double?,
    widthM: Double?,
    activeAxis: Int,
    onToggleAxis: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasMeasure = lengthM != null || widthM != null
    Row(
        modifier = modifier
            .clip(Radius.Pill)
            .background(GlassFill)
            .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(AppIcons.Ruler, contentDescription = null, tint = TextOnDark, modifier = Modifier.size(13.dp))
        Spacer(Modifier.width(6.dp))
        val text = if (!hasMeasure) {
            "Seret di lantai untuk mengukur ${if (activeAxis == 1) "panjang" else "lebar"}"
        } else buildString {
            append("P ${lengthM?.let { String.format(java.util.Locale("id", "ID"), "%.2f m", it) } ?: "–"}")
            append(" × L ${widthM?.let { String.format(java.util.Locale("id", "ID"), "%.2f m", it) } ?: "–"}")
            if (lengthM != null && widthM != null) {
                append(" = ${String.format(java.util.Locale("id", "ID"), "%.1f", lengthM * widthM)} m²")
            }
        }
        Text(
            text, style = AppText.Caption, color = TextOnDark, maxLines = 1,
            overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false)
        )
        Text(
            text = if (activeAxis == 1) "Ukur lebar" else "Ukur panjang",
            style = AppText.LabelM,
            color = TextOnDark,
            modifier = Modifier
                .padding(start = 6.dp)
                .clip(Radius.Pill)
                .clickable(role = Role.Button, onClick = onToggleAxis)
                .minimumInteractiveComponentSize()
                .padding(horizontal = 8.dp)
        )
        if (hasMeasure) {
            AppIconButton(
                icon = AppIcons.Rotate,
                contentDescription = "Ulangi pengukuran",
                onClick = onReset,
                style = IconButtonStyle.Glass,
                size = 32.dp,
                iconSize = 16.dp
            )
        }
    }
}
