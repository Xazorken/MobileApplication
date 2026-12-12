package com.tokobangunan.buildcraft.presentation.ar_preview.components

import com.tokobangunan.buildcraft.presentation.components.AppIcons
import com.tokobangunan.buildcraft.presentation.components.PillButtonStyle
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.domain.ar.SurfaceFinishMath
import com.tokobangunan.buildcraft.domain.model.EstimationResult
import com.tokobangunan.buildcraft.presentation.ar_preview.TileFamily
import com.tokobangunan.buildcraft.presentation.ar_preview.TileKind
import com.tokobangunan.buildcraft.presentation.ar_preview.TilePattern
import com.tokobangunan.buildcraft.presentation.ar_preview.fmt1
import com.tokobangunan.buildcraft.presentation.ar_preview.pricePerM2
import com.tokobangunan.buildcraft.presentation.ar_preview.tileFamily
import com.tokobangunan.buildcraft.presentation.ar_preview.tileKind
import com.tokobangunan.buildcraft.presentation.ar_preview.tileSizeLabel
import com.tokobangunan.buildcraft.presentation.components.AppChip
import com.tokobangunan.buildcraft.presentation.components.MaterialSwatch
import com.tokobangunan.buildcraft.presentation.components.PrimaryButton
import com.tokobangunan.buildcraft.presentation.components.formatRupiahShort
import com.tokobangunan.buildcraft.presentation.components.priceLabel
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Border
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.Radius
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs

/**
 * Panel Keramik & Granit — Figma 05 · AR Keramik (bottom sheet).
 * Data: produk KERAMIK_* (spesifikasi resmi Roman); estimasi dari MaterialEstimatorEngine.
 *
 * @param arControls kontrol tambahan mode ARCore (nat, titik awal, sebelum/sesudah).
 */
@Composable
internal fun ARTilePanel(
    tiles: List<Product>,
    selected: Product?,
    onSelect: (Product) -> Unit,
    pattern: TilePattern,
    onPatternChange: (TilePattern) -> Unit,
    groutMm: Float,
    estimate: EstimationResult?,
    isMeasured: Boolean,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenEstimator: () -> Unit,
    onAddToDesign: () -> Unit,
    modifier: Modifier = Modifier,
    arControls: (@Composable ColumnScope.() -> Unit)? = null,
    /** Fase 6: buka link beli keramik terpilih (null = tombol disembunyikan). */
    onBuy: (() -> Unit)? = null,
) {
    var family by rememberSaveable { mutableStateOf<TileFamily?>(null) }
    var kind by rememberSaveable { mutableStateOf<TileKind?>(null) }
    var size by rememberSaveable { mutableStateOf<String?>(null) }
    val sizes = tiles.mapNotNull { it.tileSizeLabel }.distinct()
    val shown = tiles.filter {
        (family == null || it.tileFamily == family) &&
            (kind == null || it.tileKind == kind) &&
            (size == null || it.tileSizeLabel == size)
    }
    val herringboneOk = selected?.let {
        SurfaceFinishMath.supportsHerringbone(it.tileDimensionWidthCm ?: 0, it.tileDimensionLengthCm ?: 0)
    } ?: false

    // Deretan keramik yang bisa digeser; tampil juga saat panel ciut agar keramik bisa diganti langsung.
    val tileRow: @Composable () -> Unit = {
        if (shown.isEmpty()) {
            Text("Belum ada keramik dengan filter ini", style = AppText.BodyS, color = TextSecondaryDs)
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                shown.forEach { p ->
                    TileCard(product = p, selected = p.id == selected?.id, onClick = { onSelect(p) })
                }
            }
        }
    }

    ARBottomSheet(
        expanded = expanded,
        onToggleExpanded = onToggleExpanded,
        modifier = modifier,
        header = {
            SheetHeader(
                title = "Keramik & Granit",
                subtitle = selected?.let { "${it.brand} ${it.sku ?: ""} • ${it.tileSizeLabel ?: ""} cm • ${it.finishType}" }
                    ?: "Pilih keramik",
                actionLabel = "Katalog",
                onAction = onOpenCatalog
            )
        },
        peek = tileRow,
    ) {
        // Filter: jenis + ukuran, lalu motif
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TileKind.entries.forEach { k ->
                AppChip(label = k.label, selected = kind == k, onClick = { kind = if (kind == k) null else k })
            }
            sizes.forEach { s ->
                AppChip(label = s, selected = size == s, onClick = { size = if (size == s) null else s })
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TileFamily.entries.forEach { f ->
                AppChip(label = f.label, selected = family == f, onClick = { family = if (family == f) null else f })
            }
        }

        tileRow()

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SegmentedPill(
                options = TilePattern.entries.map { it.label },
                selectedIndex = pattern.ordinal,
                onSelect = { onPatternChange(TilePattern.entries[it]) },
                isEnabled = { i -> TilePattern.entries[i] != TilePattern.HERRINGBONE || herringboneOk }
            )
            Spacer(Modifier.weight(1f))
            if (arControls == null) {
                Text("Nat", style = AppText.Caption, color = TextSecondaryDs)
                Text(
                    text = "${groutMm.toDouble().fmt1().removeSuffix(",0")} mm",
                    style = AppText.Caption,
                    color = TextPrimaryDs,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .border(1.dp, Border, Radius.Pill)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
        if (pattern == TilePattern.HERRINGBONE && !herringboneOk) {
            Text("Herringbone hanya untuk bilah memanjang (motif kayu), mis. 120×20 cm.", style = AppText.Caption, color = TextSecondaryDs)
        }

        arControls?.invoke(this)

        if (estimate != null) {
            EstimateBanner(text = tileEstimateText(estimate, isMeasured), onClick = onOpenEstimator)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (onBuy != null) {
                PrimaryButton(
                    label = "Beli",
                    icon = AppIcons.Bag,
                    onClick = onBuy,
                    enabled = selected != null,
                    style = PillButtonStyle.Secondary,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                )
            }
            PrimaryButton(
                label = if (onBuy != null) "Tambah ke Desain" else "Tambah ke Desain Ruangan",
                onClick = onAddToDesign,
                enabled = selected != null,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/** "4,6 m² (+10%) → 13 keping • isi dus perlu diverifikasi • 2 bidang lantai AR". */
private fun tileEstimateText(estimate: EstimationResult, isMeasured: Boolean): String {
    val source = when {
        estimate.areaSource != null -> " • ${estimate.areaSource}"
        isMeasured -> ""
        else -> " • asumsi 4×3 m"
    }
    val need = when {
        estimate.unitsKnown && estimate.priceVerified ->
            "${estimate.unitsRequired} dus • ±${formatRupiahShort(estimate.estimatedTotalCost)}"
        estimate.unitsKnown -> "${estimate.unitsRequired} dus • harga perlu diverifikasi"
        estimate.piecesRequired != null -> "±${estimate.piecesRequired} keping • isi dus perlu diverifikasi"
        else -> "isi dus perlu diverifikasi"
    }
    return "${estimate.grossAreaM2.fmt1()} m² (+${estimate.wastePercentage.toInt()}%) → $need$source"
}

@Composable
private fun TileCard(product: Product, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    val perM2 = product.pricePerM2?.let { "${formatRupiahShort(it)}/m²" } ?: "Harga/m²: cek"
    val perBox = if (product.hasVerifiedPrice) "${formatRupiahShort(product.price)}/dus" else "Harga/dus: cek"
    Column(
        modifier = Modifier
            .width(132.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics {
                this.selected = selected
                contentDescription = "${product.brand} ${product.name}, kode ${product.sku}, ${product.finishType}, " +
                    product.priceLabel() + ", tekstur ilustrasi bukan produk asli"
            },
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .clip(shape)
                .then(if (selected) Modifier.border(3.dp, Forest, shape) else Modifier)
        ) {
            MaterialSwatch(colorHex = product.colorHex, texturePattern = product.texturePattern, isTile = true)
            if (product.textureAsset == null) {
                IllustrationBadge(Modifier.align(Alignment.BottomStart).padding(4.dp))
            }
        }
        Text(
            product.name.removePrefix("Roman Granit ").removePrefix("Roman Classic ").substringBeforeLast(" "),
            style = AppText.LabelM, color = TextPrimaryDs, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Text("${product.brand} • ${product.sku ?: "kode ?"}", style = AppText.Caption, color = TextSecondaryDs, maxLines = 1)
        Text("${product.tileSizeLabel ?: "?"} cm • ${product.finishType}", style = AppText.Caption, color = TextSecondaryDs,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(perM2, style = AppText.Caption, color = TextPrimaryDs, maxLines = 1)
        Text(perBox, style = AppText.Caption, color = TextSecondaryDs, maxLines = 1)
    }
}
