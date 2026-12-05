package com.tokobangunan.buildcraft.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Radius
import com.tokobangunan.buildcraft.presentation.theme.Sage50
import com.tokobangunan.buildcraft.presentation.theme.Sage800
import com.tokobangunan.buildcraft.presentation.theme.Sand
import com.tokobangunan.buildcraft.presentation.theme.Surface
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs

/**
 * Kartu toko (Figma: StoreCard 3:146) dengan aksi Rute / Telepon / Beli Online.
 */
@Composable
fun StoreCard(
    store: String,
    meta: String,
    rating: String,
    onRoute: () -> Unit,
    onCall: () -> Unit,
    onBuyOnline: () -> Unit,
    modifier: Modifier = Modifier,
    logoIcon: ImageVector = AppIcons.MapPin,
    extraContent: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .clip(Radius.Card)
            .background(Surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(Radius.md))
                    .background(Sage50),
                contentAlignment = Alignment.Center
            ) {
                Icon(logoIcon, contentDescription = null, tint = Sage800, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(store, style = AppText.TitleS, color = TextPrimaryDs, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(meta, style = AppText.BodyS, color = TextSecondaryDs, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(AppIcons.StarFilled, contentDescription = "Rating", tint = Sand, modifier = Modifier.size(14.dp))
                Text(rating, style = AppText.LabelM, color = TextPrimaryDs)
            }
        }
        extraContent?.invoke()
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val compact = PaddingValues(horizontal = 8.dp)
            PrimaryButton(
                label = "Rute", onClick = onRoute, icon = AppIcons.Navigation,
                style = PillButtonStyle.Secondary, height = 40.dp, contentPadding = compact,
                modifier = Modifier.weight(1f)
            )
            PrimaryButton(
                label = "Telepon", onClick = onCall, icon = AppIcons.Phone,
                style = PillButtonStyle.Secondary, height = 40.dp, contentPadding = compact,
                modifier = Modifier.weight(1f)
            )
            PrimaryButton(
                label = "Beli Online", onClick = onBuyOnline, icon = AppIcons.External,
                style = PillButtonStyle.Primary, height = 40.dp, contentPadding = compact,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
