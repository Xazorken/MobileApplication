package com.tokobangunan.buildcraft.presentation.ar_preview.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.domain.design.DesignKind
import com.tokobangunan.buildcraft.domain.design.RoomSummary
import com.tokobangunan.buildcraft.domain.design.SummaryLine
import com.tokobangunan.buildcraft.presentation.components.AppIcons
import com.tokobangunan.buildcraft.presentation.components.PillButtonStyle
import com.tokobangunan.buildcraft.presentation.components.PrimaryButton
import com.tokobangunan.buildcraft.presentation.components.formatRupiahShort
import com.tokobangunan.buildcraft.presentation.components.parseHexColor
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Border
import com.tokobangunan.buildcraft.presentation.theme.Canvas
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.Sage600
import com.tokobangunan.buildcraft.presentation.theme.Surface
import com.tokobangunan.buildcraft.presentation.theme.TextOnDark
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs

internal fun DesignKind.icon() = when (this) {
    DesignKind.CAT -> AppIcons.Paint
    DesignKind.KERAMIK -> AppIcons.Tiles
    DesignKind.PERABOTAN -> AppIcons.Sofa
    DesignKind.LAINNYA -> AppIcons.Layers
}

/**
 * Ringkasan "Desain Ruangan Saya" dari sesi AR (Fase 7): cat per dinding, keramik lantai, dan
 * perabot yang ditaruh, dengan total harga terverifikasi. Maksimal tiga aksi.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RoomSummarySheet(
    roomName: String,
    summary: RoomSummary,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onOpenDesign: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded)),
        containerColor = Canvas,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Desain $roomName",
                style = AppText.TitleM,
                color = TextPrimaryDs,
                modifier = Modifier.semantics { heading() }
            )
            if (summary.isEmpty) {
                Text(
                    "Belum ada yang diterapkan. Ketuk dinding untuk mengecat, ketuk lantai untuk memasang " +
                        "keramik, atau taruh perabot di mode Perabotan.",
                    style = AppText.BodyS,
                    color = TextSecondaryDs
                )
            }
            DesignKind.entries.forEach { kind ->
                val lines = summary.of(kind)
                if (lines.isNotEmpty()) SummarySection(kind, lines)
            }
            if (!summary.isEmpty) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Forest)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Total estimasi", style = AppText.Caption, color = TextOnDark)
                        Text(
                            if (summary.pricedCount > 0) formatRupiahShort(summary.total) else "Harga perlu diverifikasi",
                            style = if (summary.pricedCount > 0) AppText.DisplayM else AppText.TitleS,
                            color = TextOnDark
                        )
                    }
                    if (summary.unpricedCount > 0 && summary.pricedCount > 0) {
                        Text("+${summary.unpricedCount} belum berharga", style = AppText.Caption, color = TextOnDark)
                    }
                }
                PrimaryButton(
                    label = "Simpan ke Desain Ruangan",
                    icon = AppIcons.Check,
                    onClick = onSave,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton(
                        label = "Bagikan", icon = AppIcons.Share, onClick = onShare,
                        style = PillButtonStyle.Secondary, height = 48.dp, modifier = Modifier.weight(1f)
                    )
                    PrimaryButton(
                        label = "Desain Ruangan", icon = AppIcons.Layers, onClick = onOpenDesign,
                        style = PillButtonStyle.Secondary, height = 48.dp, modifier = Modifier.weight(1f)
                    )
                }
            } else {
                PrimaryButton(
                    label = "Buka Desain Ruangan", icon = AppIcons.Layers, onClick = onOpenDesign,
                    style = PillButtonStyle.Secondary, modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SummarySection(kind: DesignKind, lines: List<SummaryLine>) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Surface)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(kind.icon(), contentDescription = null, tint = Sage600, modifier = Modifier.size(14.dp))
            Text(kind.title.uppercase(), style = AppText.Caption, color = Sage600)
        }
        lines.forEach { line ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(parseHexColor(line.colorHex))
                        .border(1.dp, Border, RoundedCornerShape(8.dp))
                )
                Column(Modifier.weight(1f)) {
                    Text(line.name, style = AppText.LabelM, color = TextPrimaryDs, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(line.detail, style = AppText.Caption, color = TextSecondaryDs, maxLines = 2)
                }
                Text(
                    line.cost?.let(::formatRupiahShort) ?: "Cek harga",
                    style = AppText.LabelM,
                    color = if (line.cost != null) TextPrimaryDs else TextSecondaryDs
                )
            }
        }
    }
}
