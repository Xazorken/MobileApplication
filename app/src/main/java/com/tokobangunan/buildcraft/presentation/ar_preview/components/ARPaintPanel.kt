package com.tokobangunan.buildcraft.presentation.ar_preview.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.domain.model.EstimationResult
import com.tokobangunan.buildcraft.presentation.ar_preview.PaintFamily
import com.tokobangunan.buildcraft.presentation.ar_preview.PaintFinish
import com.tokobangunan.buildcraft.presentation.ar_preview.fmt1
import com.tokobangunan.buildcraft.presentation.ar_preview.paintFamilyOf
import com.tokobangunan.buildcraft.presentation.ar_preview.paintFinish
import com.tokobangunan.buildcraft.presentation.ar_preview.shortName
import com.tokobangunan.buildcraft.presentation.components.AppChip
import com.tokobangunan.buildcraft.presentation.components.PrimaryButton
import com.tokobangunan.buildcraft.presentation.components.formatRupiah
import com.tokobangunan.buildcraft.presentation.components.parseHexColor
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Border
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs

/**
 * Panel Cat Dinding — Figma 04 · AR Cat Dinding (bottom sheet).
 * Data: produk kategori CAT_* dari katalog; estimasi dari MaterialEstimatorEngine.
 */
@Composable
internal fun ARPaintPanel(
    paints: List<Product>,
    selected: Product?,
    onSelect: (Product) -> Unit,
    estimate: EstimationResult?,
    isMeasured: Boolean,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onSeeAll: () -> Unit,
    onOpenEstimator: () -> Unit,
    onAddToDesign: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var family by rememberSaveable { mutableStateOf<PaintFamily?>(null) }
    val shown = paints.filter { family == null || paintFamilyOf(it.colorHex) == family }

    ARBottomSheet(
        expanded = expanded,
        onToggleExpanded = onToggleExpanded,
        modifier = modifier,
        header = {
            SheetHeader(
                title = "Cat Dinding",
                subtitle = selected?.let { "${it.shortName()} • ${it.paintFinish.label}" } ?: "Pilih warna cat",
                actionLabel = "Semua warna",
                onAction = onSeeAll
            )
        }
    ) {
        // Keluarga warna
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PaintFamily.entries.forEach { f ->
                AppChip(
                    label = f.label,
                    selected = family == f,
                    onClick = { family = if (family == f) null else f }
                )
            }
        }

        // Swatch warna
        if (shown.isEmpty()) {
            Text("Belum ada cat untuk keluarga warna ini", style = AppText.BodyS, color = TextSecondaryDs)
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                shown.forEach { p ->
                    PaintSwatch(product = p, selected = p.id == selected?.id, onClick = { onSelect(p) })
                }
            }
        }

        // Finishing + harga
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            val pool = shown.ifEmpty { paints }
            SegmentedPill(
                options = PaintFinish.entries.map { it.label },
                selectedIndex = selected?.paintFinish?.ordinal ?: -1,
                onSelect = { i ->
                    pool.firstOrNull { it.paintFinish == PaintFinish.entries[i] }?.let(onSelect)
                },
                isEnabled = { i -> pool.any { it.paintFinish == PaintFinish.entries[i] } }
            )
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                if (selected != null) {
                    Text(formatRupiah(selected.price), style = AppText.TitleS, color = TextPrimaryDs, maxLines = 1)
                    Text("per ${selected.unitLabel.lowercase()}", style = AppText.Caption, color = TextSecondaryDs, maxLines = 1)
                }
            }
        }

        if (estimate != null) {
            val unit = estimate.product.unitLabel.substringBefore(" ").lowercase()
            EstimateBanner(
                text = "Butuh ±${estimate.unitsRequired} $unit untuk ${estimate.netAreaM2.fmt1()} m² dinding " +
                    "(${estimate.coats} lapis)" + if (isMeasured) "" else " • asumsi ruang 4×3 m",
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
private fun PaintSwatch(product: Product, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(62.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { this.selected = selected },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .then(if (selected) Modifier.border(2.dp, Forest, CircleShape) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier
                    .size(if (selected) 36.dp else 40.dp)
                    .clip(CircleShape)
                    .background(parseHexColor(product.colorHex))
                    .border(1.dp, Border, CircleShape)
            )
        }
        Text(
            text = product.shortName(),
            style = AppText.Caption,
            color = if (selected) TextPrimaryDs else TextSecondaryDs,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}
