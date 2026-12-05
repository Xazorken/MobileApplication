package com.tokobangunan.buildcraft.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.GlassBorder
import com.tokobangunan.buildcraft.presentation.theme.GlassFill
import com.tokobangunan.buildcraft.presentation.theme.Sand
import com.tokobangunan.buildcraft.presentation.theme.Surface
import com.tokobangunan.buildcraft.presentation.theme.TextOnDark
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.softShadow

/** Varian IconButton Figma (3:30). */
enum class IconButtonStyle {
    /** Di atas kamera / foto: translucent gelap + garis putih tipis. */
    Glass,
    /** Di atas permukaan terang: putih + Shadow/Soft. */
    Light,
    /** Aksi utama: hijau forest. */
    Dark
}

/**
 * Tombol ikon bulat 44dp (Figma: IconButton). Area sentuh selalu ≥ 48dp.
 */
@Composable
fun AppIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: IconButtonStyle = IconButtonStyle.Light,
    size: Dp = 44.dp,
    iconSize: Dp = 20.dp,
    badgeCount: Int = 0,
    tint: Color? = null,
) {
    val (fill, iconTint) = when (style) {
        IconButtonStyle.Glass -> GlassFill to TextOnDark
        IconButtonStyle.Light -> Surface to TextPrimaryDs
        IconButtonStyle.Dark -> Forest to TextOnDark
    }
    Box(
        modifier = modifier.minimumInteractiveComponentSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .then(if (style == IconButtonStyle.Light) Modifier.softShadow(CircleShape) else Modifier)
                .clip(CircleShape)
                .background(fill)
                .then(
                    if (style == IconButtonStyle.Glass) Modifier.border(1.dp, GlassBorder, CircleShape)
                    else Modifier
                )
                .clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint ?: iconTint,
                modifier = Modifier.size(iconSize)
            )
        }
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-2).dp, y = 2.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(Sand),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                    style = AppText.Caption.copy(fontSize = 9.sp, lineHeight = 10.sp),
                    color = TextOnDark
                )
            }
        }
    }
}
