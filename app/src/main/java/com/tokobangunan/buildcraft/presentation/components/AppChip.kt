package com.tokobangunan.buildcraft.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Border
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.GlassBorder
import com.tokobangunan.buildcraft.presentation.theme.GlassFill
import com.tokobangunan.buildcraft.presentation.theme.Radius
import com.tokobangunan.buildcraft.presentation.theme.Surface
import com.tokobangunan.buildcraft.presentation.theme.TextOnDark
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs

/**
 * Chip pil (Figma: Chip 3:35). Selected = forest, tidak = putih dengan border.
 * [onGlass] = varian di atas kamera (dipakai di layar AR).
 */
@Composable
fun AppChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    onGlass: Boolean = false,
) {
    val fill: Color
    val textColor: Color
    val borderColor: Color?
    when {
        selected && onGlass -> { fill = Surface; textColor = TextPrimaryDs; borderColor = null }
        selected -> { fill = Forest; textColor = TextOnDark; borderColor = null }
        onGlass -> { fill = GlassFill; textColor = TextOnDark; borderColor = GlassBorder }
        else -> { fill = Surface; textColor = TextPrimaryDs; borderColor = Border }
    }
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(Radius.Pill)
            .background(fill)
            .then(if (borderColor != null) Modifier.border(1.dp, borderColor, Radius.Pill) else Modifier)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        leadingContent?.invoke()
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, tint = textColor, modifier = Modifier.size(16.dp))
        }
        Text(text = label, style = AppText.LabelM, color = textColor, maxLines = 1)
    }
}
