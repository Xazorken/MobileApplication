package com.tokobangunan.buildcraft.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Radius
import com.tokobangunan.buildcraft.presentation.theme.Sage50
import com.tokobangunan.buildcraft.presentation.theme.Sand
import com.tokobangunan.buildcraft.presentation.theme.Surface
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs

/**
 * Kartu katalog (Figma: ProductCard 3:42) untuk cat, keramik, atau perabotan.
 * [image] = isi area gambar 128dp (foto produk atau swatch warna/tekstur).
 */
@Composable
fun ProductCard(
    name: String,
    category: String,
    price: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFavorite: Boolean = false,
    onFavoriteClick: (() -> Unit)? = null,
    image: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(Radius.Card)
            .background(Surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(128.dp)
                .clip(RoundedCornerShape(Radius.lg))
        ) {
            Box(Modifier.fillMaxSize()) { image() }
            if (onFavoriteClick != null) {
                // Visual 28dp (Figma "Fav"), area sentuh 48dp.
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(48.dp)
                        .clickable(role = Role.Checkbox, onClick = onFavoriteClick),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(Radius.md))
                            .background(Surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isFavorite) AppIcons.HeartFilled else AppIcons.Heart,
                            contentDescription = if (isFavorite) "Hapus dari favorit" else "Tambah ke favorit",
                            tint = if (isFavorite) Sand else TextPrimaryDs,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = name, style = AppText.TitleS, color = TextPrimaryDs,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = category, style = AppText.BodyS, color = TextSecondaryDs,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = price,
                style = AppText.Caption,
                color = TextPrimaryDs,
                maxLines = 1,
                modifier = Modifier
                    .clip(Radius.Pill)
                    .background(Sage50)
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            )
        }
    }
}
