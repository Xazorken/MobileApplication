package com.tokobangunan.buildcraft.presentation.ar_preview.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.domain.model.EstimationResult
import com.tokobangunan.buildcraft.presentation.ar_preview.TileFamily
import com.tokobangunan.buildcraft.presentation.ar_preview.TilePattern
import com.tokobangunan.buildcraft.presentation.ar_preview.fmt1
import com.tokobangunan.buildcraft.presentation.ar_preview.pricePerM2
import com.tokobangunan.buildcraft.presentation.ar_preview.shortName
import com.tokobangunan.buildcraft.presentation.ar_preview.tileFamily
import com.tokobangunan.buildcraft.presentation.components.AppChip
import com.tokobangunan.buildcraft.presentation.components.MaterialSwatch
import com.tokobangunan.buildcraft.presentation.components.PrimaryButton
import com.tokobangunan.buildcraft.presentation.components.formatRupiahShort
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Border
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.Radius
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs

/**
 * Panel Keramik & Granit — Figma 05 · AR Keramik (bottom sheet).
 * Data: produk KERAMIK_* dari katalog; estimasi dari MaterialEstimatorEngine.calculateTile.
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
) {
    var family by rememberSaveable { mutableStateOf<TileFamily?>(null) }
    val shown = tiles.filter { family == null || it.tileFamily == family }

    ARBottomSheet(
        expanded = expanded,
        onToggleExpanded = onToggleExpanded,
        modifier = modifier,
        header = {
            SheetHeader(
                title = "Keramik & Granit",
                subtitle = selected?.name ?: "Pilih motif keramik",
                actionLabel = "Katalog",
                onAction = onOpenCatalog
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TileFamily.entries.forEach { f ->
                AppChip(
                    label = f.label,
                    selected = family == f,
                    onClick = { family = if (family == f) null else f }
                )
            }
        }

        if (shown.isEmpty()) {
            Text("Belum ada keramik dengan motif ini", style = AppText.BodyS, color = TextSecondaryDs)
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                shown.forEach { p ->
                    TileCard(product = p, selected = p.id == selected?.id, onClick = { onSelect(p) })
                }
            }
        }

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SegmentedPill(
                options = TilePattern.entries.map { it.label },
                selectedIndex = pattern.ordinal,
                onSelect = { onPatternChange(TilePattern.entries[it]) }
            )
            Spacer(Modifier.weight(1f))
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

        if (estimate != null) {
            EstimateBanner(
                text = "${estimate.grossAreaM2.fmt1()} m² (+${estimate.wastePercentage.toInt()}%) → " +
                    "${estimate.unitsRequired} dus • ±${formatRupiahShort(estimate.estimatedTotalCost)}" +
                    if (isMeasured) "" else " • asumsi 4×3 m",
                onClick = onOpenEstimator
            )
        }

        PrimaryButton(
            label = "Tambah ke Desain Ruangan",
            onClick = onAddToDesign,
            enabled = selected != null,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun TileCard(product: Product, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .width(74.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { this.selected = selected },
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(70.dp)
                .clip(shape)
                .then(if (selected) Modifier.border(3.dp, Forest, shape) else Modifier)
        ) {
            MaterialSwatch(colorHex = product.colorHex, texturePattern = product.texturePattern, isTile = true)
        }
        Text(product.shortName(), style = AppText.Caption, color = TextPrimaryDs, maxLines = 1, overflow = TextOverflow.Ellipsis)
        val w = product.tileDimensionWidthCm
        val l = product.tileDimensionLengthCm
        if (w != null && l != null) {
            Text("$w×$l cm", style = AppText.Caption, color = TextSecondaryDs, maxLines = 1)
        }
        Text("${formatRupiahShort(product.pricePerM2)}/m²", style = AppText.Caption, color = TextPrimaryDs, maxLines = 1)
    }
}
