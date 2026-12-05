package com.tokobangunan.buildcraft.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.Radius
import com.tokobangunan.buildcraft.presentation.theme.Sage50
import com.tokobangunan.buildcraft.presentation.theme.Sage800
import com.tokobangunan.buildcraft.presentation.theme.TextOnDark

/** Gaya tombol pil. Primary = Figma PrimaryButton (3:36); Secondary = tombol sage (StoreCard "Rute"). */
enum class PillButtonStyle { Primary, Secondary }

/**
 * Tombol pil utama 52dp (Figma: PrimaryButton). Gunakan [height] lebih kecil (mis. 40dp) untuk
 * varian kompak — area sentuh tetap ≥ 48dp lewat heightIn.
 */
@Composable
fun PrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    style: PillButtonStyle = PillButtonStyle.Primary,
    height: Dp = 52.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp),
) {
    val (fill, content) = when (style) {
        PillButtonStyle.Primary -> Forest to TextOnDark
        PillButtonStyle.Secondary -> Sage50 to Sage800
    }
    val textStyle = if (height >= 48.dp) AppText.TitleS else AppText.LabelM
    Row(
        modifier = modifier
            .heightIn(min = maxOf(height, 48.dp))
            .clip(Radius.Pill)
            .background(if (enabled) fill else fill.copy(alpha = 0.4f))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(contentPadding)
            .alpha(if (enabled) 1f else 0.7f),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                icon, contentDescription = null, tint = content,
                modifier = Modifier.size(if (height >= 48.dp) 18.dp else 16.dp)
            )
        }
        Text(text = label, style = textStyle, color = content, maxLines = 1)
    }
}
