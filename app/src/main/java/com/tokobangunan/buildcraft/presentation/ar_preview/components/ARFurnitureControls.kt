package com.tokobangunan.buildcraft.presentation.ar_preview.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.presentation.components.AppIconButton
import com.tokobangunan.buildcraft.presentation.components.AppIcons
import com.tokobangunan.buildcraft.presentation.components.FurnitureImage
import com.tokobangunan.buildcraft.presentation.components.IconButtonStyle
import com.tokobangunan.buildcraft.presentation.components.displayName
import com.tokobangunan.buildcraft.presentation.components.priceLabel
import com.tokobangunan.buildcraft.presentation.components.parseHexColor
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.GlassFill
import com.tokobangunan.buildcraft.presentation.theme.Sage300
import com.tokobangunan.buildcraft.presentation.theme.Surface
import com.tokobangunan.buildcraft.presentation.theme.TextOnDark
import kotlin.math.cos
import kotlin.math.sin

/*
 * Kontrol mode Perabotan — Figma 03 · AR Perabotan.
 * Objek 3D masih digambar overlay Canvas (ARSurfaceVisualizer); model .glb dirender di Fase 3.
 */

/** Kartu kaca merek + nama + dimensi resmi + harga + warna perabot yang sedang ditaruh. */
@Composable
internal fun FurnitureLabelCard(item: FurnitureItem, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(GlassFill)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(item.brand, style = AppText.Caption, color = TextOnDark.copy(alpha = 0.8f), maxLines = 1)
        Text(item.displayName(), style = AppText.TitleM, color = TextOnDark, maxLines = 1)
        Text(item.dimensionLabel, style = AppText.BodyS, color = TextOnDark.copy(alpha = 0.88f))
        Text(item.priceLabel(), style = AppText.BodyS, color = TextOnDark.copy(alpha = 0.88f))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(parseHexColor(item.colorHex))
                    .border(1.5.dp, TextOnDark.copy(alpha = 0.8f), CircleShape)
            )
            Text(item.color, style = AppText.Caption, color = TextOnDark.copy(alpha = 0.88f), maxLines = 1)
        }
    }
}

/**
 * Busur kontrol di sisi kanan objek (putar • geser ke tengah • kunci bidang),
 * posisi tombol mengikuti busur Figma "Control arc" (r = 150dp).
 */
@Composable
internal fun BoxScope.FurnitureControlArc(
    onRotate: () -> Unit,
    onRecenter: () -> Unit,
    planeLocked: Boolean,
    onTogglePlaneLock: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.align(Alignment.Center).offset(y = 24.dp).size(300.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            drawArc(
                color = Color.White.copy(alpha = 0.7f),
                startAngle = -75f,
                sweepAngle = 110f,
                useCenter = false,
                style = Stroke(width = 1.5.dp.toPx())
            )
        }
        val radius = 150f
        listOf(
            Triple(-57f, AppIcons.Rotate, "Putar 45°") to onRotate,
            Triple(-20f, AppIcons.Move, "Pindahkan ke tengah") to onRecenter,
            Triple(17f, if (planeLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                if (planeLocked) "Buka kunci bidang" else "Kunci bidang") to onTogglePlaneLock,
        ).forEach { (spec, action) ->
            val (deg, icon, desc) = spec
            val rad = Math.toRadians(deg.toDouble())
            AppIconButton(
                icon = icon,
                contentDescription = desc,
                onClick = action,
                style = if (icon == Icons.Default.Lock) IconButtonStyle.Light else IconButtonStyle.Glass,
                size = 40.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(x = (radius * cos(rad)).toFloat().dp, y = (radius * sin(rad)).toFloat().dp)
            )
        }
    }
}

/** Deretan perabot rekomendasi (Figma "Placed items") + tombol detail produk. */
@Composable
internal fun FurnitureStrip(
    items: List<FurnitureItem>,
    selectedId: String?,
    onSelect: (FurnitureItem) -> Unit,
    onOpenDetail: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
    ) {
        items(items, key = { it.id }) { item ->
            val sel = item.id == selectedId
            val shape = RoundedCornerShape(16.dp)
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(shape)
                    .background(Surface)
                    .then(if (sel) Modifier.border(3.dp, Sage300, shape) else Modifier)
                    .clickable(role = Role.RadioButton, onClick = { onSelect(item) })
                    .semantics {
                        this.selected = sel
                        contentDescription = "Taruh ${item.displayName()}"
                    }
                    .padding(4.dp)
            ) {
                FurnitureImage(
                    item = item,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)),
                    iconSize = 24.dp
                )
            }
        }
        if (onOpenDetail != null) {
            item(key = "detail") {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.22f))
                        .clickable(role = Role.Button, onClickLabel = "Lihat detail produk", onClick = onOpenDetail),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(AppIcons.Sofa, contentDescription = "Detail produk", tint = TextOnDark, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}

/** Aksi bawah: hapus • konfirmasi (keranjang) • tambah (ganti ruangan). */
@Composable
internal fun FurnitureActionBar(
    hasPlacement: Boolean,
    onRemove: () -> Unit,
    onConfirm: () -> Unit,
    onAddMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIconButton(
            icon = AppIcons.Trash,
            contentDescription = "Hapus perabot dari ruangan",
            onClick = { if (hasPlacement) onRemove() },
            style = IconButtonStyle.Glass,
            size = 52.dp
        )
        AppIconButton(
            icon = AppIcons.Check,
            contentDescription = "Masukkan ke keranjang",
            onClick = { if (hasPlacement) onConfirm() },
            style = IconButtonStyle.Dark,
            size = 68.dp,
            iconSize = 24.dp
        )
        AppIconButton(
            icon = AppIcons.Plus,
            contentDescription = "Perabot untuk ruangan lain",
            onClick = onAddMore,
            style = IconButtonStyle.Glass,
            size = 52.dp
        )
    }
}

/** Teks petunjuk di atas deretan perabot. */
@Composable
internal fun FurnitureHint(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = AppText.Caption,
        color = TextOnDark.copy(alpha = 0.88f),
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp)
    )
}

