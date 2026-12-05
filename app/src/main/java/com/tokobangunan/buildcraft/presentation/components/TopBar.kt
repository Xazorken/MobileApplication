package com.tokobangunan.buildcraft.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs

/**
 * Top bar Figma (Detail Produk / Toko Terdekat / Desain Ruangan):
 * tombol kembali kiri, judul Title/S di tengah, aksi di kanan.
 */
@Composable
fun AppTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp)
    ) {
        AppIconButton(
            icon = AppIcons.ArrowLeft,
            contentDescription = "Kembali",
            onClick = onBack,
            style = IconButtonStyle.Light,
            size = 42.dp,
            modifier = Modifier.align(Alignment.CenterStart)
        )
        Text(
            text = title,
            style = AppText.TitleS,
            color = TextPrimaryDs,
            modifier = Modifier.align(Alignment.Center).semantics { heading() }
        )
        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            content = actions
        )
    }
}
