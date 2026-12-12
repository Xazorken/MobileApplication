package com.tokobangunan.buildcraft.presentation.ar_preview.components

import com.tokobangunan.buildcraft.presentation.components.AppIcons
import com.tokobangunan.buildcraft.presentation.components.PillButtonStyle
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.domain.model.EstimationResult
import com.tokobangunan.buildcraft.presentation.ar_preview.PaintFamily
import com.tokobangunan.buildcraft.presentation.ar_preview.PaintFinish
import com.tokobangunan.buildcraft.presentation.ar_preview.fmt1
import com.tokobangunan.buildcraft.presentation.ar_preview.paintColourName
import com.tokobangunan.buildcraft.presentation.ar_preview.paintFamilyOf
import com.tokobangunan.buildcraft.presentation.ar_preview.paintFinish
import com.tokobangunan.buildcraft.presentation.ar_preview.paintLineName
import com.tokobangunan.buildcraft.presentation.components.AppChip
import com.tokobangunan.buildcraft.presentation.components.PrimaryButton
import com.tokobangunan.buildcraft.presentation.components.formatRupiah
import com.tokobangunan.buildcraft.presentation.components.parseHexColor
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Border
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs

/** Kunci warna: kode warna resmi (lini Matt & Sheen berbagi satu swatch). */
private val Product.colourKey: String get() = colorCode ?: colorHex.uppercase()

/**
 * Panel Cat Dinding — Figma 04 · AR Cat Dinding (bottom sheet).
 * Data: produk CAT_* (kartu warna resmi Jotun); estimasi dari MaterialEstimatorEngine.
 *
 * @param finishPreview pratinjau kilap di AR (null = hasil akhir resmi produk). Glossy hanya
 *   tersedia sebagai pratinjau bila [onFinishPreview] diberikan (mode ARCore).
 * @param arControls kontrol tambahan mode ARCore (dinding terpilih, opasitas, sebelum/sesudah).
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
    finishPreview: PaintFinish? = null,
    onFinishPreview: ((PaintFinish?) -> Unit)? = null,
    arControls: (@Composable ColumnScope.() -> Unit)? = null,
    /** Fase 6: buka link beli warna terpilih (null = tombol disembunyikan). */
    onBuy: (() -> Unit)? = null,
) {
    var family by rememberSaveable { mutableStateOf<PaintFamily?>(null) }
    // Satu swatch per warna, memakai lini yang sedang dipilih bila tersedia.
    val selectedFinish = selected?.paintFinish
    val swatches = paints
        .groupBy { it.colourKey }
        .map { (_, variants) -> variants.firstOrNull { it.paintFinish == selectedFinish } ?: variants.first() }
        .filter { family == null || paintFamilyOf(it.colorHex) == family }
    val shownFinish = finishPreview ?: selectedFinish
    // Deretan warna yang bisa digeser; tampil juga saat panel ciut agar warna bisa diganti langsung.
    val swatchRow: @Composable () -> Unit = {
        if (swatches.isEmpty()) {
            Text("Belum ada cat untuk keluarga warna ini", style = AppText.BodyS, color = TextSecondaryDs)
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                swatches.forEach { p ->
                    PaintSwatch(product = p, selected = p.colourKey == selected?.colourKey, onClick = { onSelect(p) })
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
                title = "Cat Dinding",
                subtitle = selected?.let {
                    "${it.brand} ${it.colorCode ?: ""} ${it.paintColourName()} • ${it.paintLineName()}".replace("  ", " ")
                } ?: "Pilih warna cat",
                actionLabel = "Semua warna",
                onAction = onSeeAll
            )
        },
        peek = swatchRow,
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
        swatchRow()

        // Finishing + harga
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            val sameColour = paints.filter { it.colourKey == selected?.colourKey }
            SegmentedPill(
                options = PaintFinish.entries.map { it.label },
                selectedIndex = shownFinish?.ordinal ?: -1,
                onSelect = { i ->
                    val finish = PaintFinish.entries[i]
                    val product = sameColour.firstOrNull { it.paintFinish == finish }
                    if (product != null) {
                        onSelect(product)
                        onFinishPreview?.invoke(null)
                    } else {
                        onFinishPreview?.invoke(finish)
                    }
                },
                isEnabled = { i ->
                    val finish = PaintFinish.entries[i]
                    sameColour.any { it.paintFinish == finish } || onFinishPreview != null
                }
            )
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                if (selected != null) {
                    if (selected.hasVerifiedPrice) {
                        Text(formatRupiah(selected.price), style = AppText.TitleS, color = TextPrimaryDs, maxLines = 1)
                        Text("per ${selected.unitLabel.lowercase()}", style = AppText.Caption, color = TextSecondaryDs, maxLines = 1)
                    } else {
                        Text("Harga perlu", style = AppText.Caption, color = TextSecondaryDs, maxLines = 1)
                        Text("diverifikasi", style = AppText.Caption, color = TextSecondaryDs, maxLines = 1)
                    }
                }
            }
        }
        if (finishPreview != null && selected != null && selected.paintFinish != finishPreview) {
            Text(
                "${finishPreview.label} hanya pratinjau kilap: ${selected.paintLineName()} tersedia dalam hasil akhir " +
                    "${selected.finishType.lowercase()}.",
                style = AppText.Caption,
                color = TextSecondaryDs
            )
        }

        arControls?.invoke(this)

        if (estimate != null) {
            EstimateBanner(text = paintEstimateText(estimate, isMeasured), onClick = onOpenEstimator)
        }

        if (arControls == null) {
            Text(PAINT_COLOUR_DISCLAIMER, style = AppText.Caption, color = TextSecondaryDs)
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

/** "±12,6 liter untuk 6,0 m² dinding (2 lapis) • ukuran kaleng perlu diverifikasi". */
private fun paintEstimateText(estimate: EstimationResult, isMeasured: Boolean): String {
    val source = when {
        estimate.areaSource != null -> " • ${estimate.areaSource}"
        isMeasured -> ""
        else -> " • asumsi ruang 4×3 m"
    }
    val need = when {
        estimate.unitsKnown -> "±${estimate.unitsRequired} ${estimate.product.unitLabel.substringBefore(" ").lowercase()}"
        estimate.litersRequired != null -> "±${estimate.litersRequired.fmt1()} liter"
        else -> "Kebutuhan"
    }
    val tail = if (estimate.unitsKnown) "" else " • ukuran kaleng perlu diverifikasi"
    return "$need untuk ${estimate.netAreaM2.fmt1()} m² dinding (${estimate.coats} lapis)$tail$source"
}

@Composable
private fun PaintSwatch(product: Product, selected: Boolean, onClick: () -> Unit) {
    val name = product.paintColourName()
    Column(
        modifier = Modifier
            .width(66.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics {
                this.selected = selected
                contentDescription = "${product.brand} ${product.colorCode ?: ""} $name"
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .then(if (selected) Modifier.border(2.dp, Forest, CircleShape) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier
                    .size(if (selected) 38.dp else 42.dp)
                    .clip(CircleShape)
                    .background(parseHexColor(product.colorHex))
                    .border(1.dp, Border, CircleShape)
            )
        }
        Text(
            text = name,
            style = AppText.Caption,
            color = if (selected) TextPrimaryDs else TextSecondaryDs,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
        product.colorCode?.let {
            Text(it, style = AppText.Caption, color = TextSecondaryDs, textAlign = TextAlign.Center, maxLines = 1)
        }
    }
}
