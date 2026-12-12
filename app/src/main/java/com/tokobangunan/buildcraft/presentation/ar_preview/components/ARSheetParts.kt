package com.tokobangunan.buildcraft.presentation.ar_preview.components

import com.tokobangunan.buildcraft.presentation.theme.ForestInk
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.presentation.components.AppIcons
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.Radius
import com.tokobangunan.buildcraft.presentation.theme.Sage300
import com.tokobangunan.buildcraft.presentation.theme.Sage50
import com.tokobangunan.buildcraft.presentation.theme.Sage600
import com.tokobangunan.buildcraft.presentation.theme.Sage800
import com.tokobangunan.buildcraft.presentation.theme.Surface
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs
import com.tokobangunan.buildcraft.presentation.theme.softShadow

private val SheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
private const val DRAG_THRESHOLD_PX = 40f

/**
 * Bottom sheet putih Figma (radius atas 28, padding 20, jarak 14).
 * Pegangan di atas bisa diketuk atau ditarik untuk menciutkan (peek) agar kamera lebih lega.
 */
@Composable
internal fun ARBottomSheet(
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    header: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    /** Isi yang tetap tampil saat panel ciut (mis. deretan warna/keramik yang bisa digeser langsung). */
    peek: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .softShadow(SheetShape)
            .clip(SheetShape)
            .background(Surface)
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, bottom = 20.dp)
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Fase 7: pegangan bisa diketuk ATAU ditarik (atas = buka, bawah = ciutkan/peek).
        var dragTotal by remember { mutableFloatStateOf(0f) }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .draggable(
                    state = rememberDraggableState { dragTotal += it },
                    orientation = Orientation.Vertical,
                    onDragStarted = { dragTotal = 0f },
                    onDragStopped = {
                        if ((dragTotal > DRAG_THRESHOLD_PX && expanded) || (dragTotal < -DRAG_THRESHOLD_PX && !expanded)) {
                            onToggleExpanded()
                        }
                    },
                )
                .clickable(role = Role.Button, onClick = onToggleExpanded)
                .semantics {
                    contentDescription = "Panel material"
                    stateDescription = if (expanded) "Terbuka, ketuk atau tarik ke bawah untuk menciutkan" else "Ciut, ketuk atau tarik ke atas untuk membuka"
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Sage300)
            )
        }
        header()
        if (expanded) {
            // Kontrol AR (cat/keramik) bisa membuat isi lebih tinggi dari layar → bisa digulir.
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content
            )
        } else {
            peek?.invoke()
        }
    }
}

/** Judul sheet (Title/M + Body/S) dengan tautan kanan "… ›". */
@Composable
internal fun SheetHeader(
    title: String,
    subtitle: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = AppText.TitleM, color = TextPrimaryDs, maxLines = 1)
            Text(
                subtitle, style = AppText.BodyS, color = TextSecondaryDs,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        Row(
            modifier = Modifier
                .clip(Radius.Pill)
                .clickable(role = Role.Button, onClick = onAction)
                .minimumInteractiveComponentSize()
                .padding(start = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(actionLabel, style = AppText.LabelM, color = Sage600)
            Icon(AppIcons.ChevronRight, contentDescription = null, tint = Sage600, modifier = Modifier.size(16.dp))
        }
    }
}

/** Segmented kecil Sage-50 (Matte/Satin/Glossy, Lurus/Diagonal/Herringbone). */
@Composable
internal fun SegmentedPill(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: (Int) -> Boolean = { true },
) {
    Row(
        modifier = modifier
            .clip(Radius.Pill)
            .background(Sage50)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        options.forEachIndexed { i, label ->
            val sel = i == selectedIndex
            val enabled = isEnabled(i)
            Box(
                modifier = Modifier
                    .heightIn(min = 42.dp) // total 48dp
                    .then(if (sel) Modifier.softShadow(Radius.Pill, 6.dp) else Modifier)
                    .clip(Radius.Pill)
                    .background(if (sel) Surface else Color.Transparent)
                    .clickable(enabled = enabled, role = Role.RadioButton) { onSelect(i) }
                    .semantics { this.selected = sel }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    style = AppText.Caption,
                    color = when {
                        sel -> ForestInk
                        enabled -> TextSecondaryDs
                        else -> TextSecondaryDs.copy(alpha = 0.4f)
                    },
                    maxLines = 1
                )
            }
        }
    }
}

/** Kotak estimasi Sage-50 dengan ikon sparkles (Figma "Estimate"). Ketuk → rincian di Estimator. */
@Composable
internal fun EstimateBanner(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Sage50)
            .clickable(role = Role.Button, onClickLabel = "Lihat rincian di Estimator", onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(AppIcons.Sparkles, contentDescription = null, tint = Sage800, modifier = Modifier.size(16.dp))
        Text(text, style = AppText.BodyS, color = Sage800, modifier = Modifier.weight(1f))
        Icon(AppIcons.ChevronRight, contentDescription = null, tint = Sage800, modifier = Modifier.size(16.dp))
    }
}
