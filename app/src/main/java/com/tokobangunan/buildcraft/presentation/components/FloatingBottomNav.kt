package com.tokobangunan.buildcraft.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.Radius
import com.tokobangunan.buildcraft.presentation.theme.Surface
import com.tokobangunan.buildcraft.presentation.theme.TextOnDark
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.softShadow

data class BottomNavItem(
    val key: String,
    val label: String,
    val icon: ImageVector,
)

/**
 * Bottom nav mengambang (Figma: BottomNav 3:145). Item aktif = pil forest dengan label;
 * item lain hanya ikon. Setiap item ≥ 48dp.
 */
@Composable
fun FloatingBottomNav(
    items: List<BottomNavItem>,
    selectedKey: String?,
    onSelect: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .softShadow(Radius.Pill, elevation = 16.dp)
            .clip(Radius.Pill)
            .background(Surface)
            .padding(6.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { item ->
            val selected = item.key == selectedKey
            val bg by animateColorAsState(if (selected) Forest else Color.Transparent, label = "navBg")
            val fg by animateColorAsState(if (selected) TextOnDark else TextPrimaryDs, label = "navFg")
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(Radius.Pill)
                    .background(bg)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(item) })
                    .padding(horizontal = if (selected) 16.dp else 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    item.icon,
                    contentDescription = if (selected) null else item.label,
                    tint = fg,
                    modifier = Modifier.size(20.dp)
                )
                AnimatedVisibility(
                    visible = selected,
                    enter = fadeIn() + expandHorizontally(),
                    exit = fadeOut() + shrinkHorizontally()
                ) {
                    Text(item.label, style = AppText.LabelM, color = fg, maxLines = 1)
                }
            }
        }
    }
}
