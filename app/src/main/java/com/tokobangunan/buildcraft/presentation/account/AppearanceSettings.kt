package com.tokobangunan.buildcraft.presentation.account

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.data.settings.ThemeMode
import com.tokobangunan.buildcraft.presentation.ar_preview.components.SegmentedPill
import com.tokobangunan.buildcraft.presentation.components.PillButtonStyle
import com.tokobangunan.buildcraft.presentation.components.PrimaryButton
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.Sage300
import com.tokobangunan.buildcraft.presentation.theme.TextOnDark
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs

/**
 * Akun › Tampilan (Fase 7): mode tema, warna dinamis Material You (Android 12+), dan tombol untuk
 * menampilkan lagi panduan AR 3 langkah. Disimpan di DataStore.
 */
@Composable
fun AppearanceSettings(
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onReplayArGuide: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "Tampilan",
            style = AppText.TitleS,
            color = TextPrimaryDs,
            modifier = Modifier.semantics { heading() }
        )
        Text("Tema", style = AppText.Caption, color = TextSecondaryDs)
        SegmentedPill(
            options = ThemeMode.entries.map { it.label },
            selectedIndex = themeMode.ordinal,
            onSelect = { onThemeModeChange(ThemeMode.entries[it]) },
        )
        val dynamicSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .toggleable(
                    value = dynamicColor && dynamicSupported,
                    enabled = dynamicSupported,
                    role = Role.Switch,
                    onValueChange = onDynamicColorChange
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text("Warna dinamis", style = AppText.LabelM, color = TextPrimaryDs)
                Text(
                    if (dynamicSupported) "Ikuti warna wallpaper (Material You). Mati = warna BuildCraft."
                    else "Butuh Android 12 atau lebih baru.",
                    style = AppText.Caption,
                    color = TextSecondaryDs
                )
            }
            Switch(
                checked = dynamicColor && dynamicSupported,
                onCheckedChange = null, // ditangani Row (target sentuh penuh)
                enabled = dynamicSupported,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = Forest,
                    checkedThumbColor = TextOnDark,
                    uncheckedBorderColor = Sage300,
                )
            )
        }
        PrimaryButton(
            label = "Tampilkan lagi panduan AR",
            onClick = onReplayArGuide,
            style = PillButtonStyle.Secondary,
            height = 48.dp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
