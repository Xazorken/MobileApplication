package com.tokobangunan.buildcraft.presentation.ar_preview.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.presentation.ar_preview.ARMode
import com.tokobangunan.buildcraft.presentation.components.AppIcons
import com.tokobangunan.buildcraft.presentation.components.PillButtonStyle
import com.tokobangunan.buildcraft.presentation.components.PrimaryButton
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.Sage300
import com.tokobangunan.buildcraft.presentation.theme.Sage50
import com.tokobangunan.buildcraft.presentation.theme.Sage800
import com.tokobangunan.buildcraft.presentation.theme.Surface
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs

private data class GuideStep(val mode: ARMode, val icon: ImageVector, val title: String, val body: String)

private val Steps = listOf(
    GuideStep(
        ARMode.PERABOTAN, AppIcons.Sofa, "Taruh perabot asli",
        "Arahkan kamera ke lantai sampai titik-titik muncul, lalu ketuk untuk menaruh perabot skala 1:1. " +
            "Geser untuk memindah, dua jari untuk memutar."
    ),
    GuideStep(
        ARMode.CAT, AppIcons.Paint, "Cat dinding",
        "Pilih warna Jotun, lalu ketuk dinding. Dinding polos sulit dikenali ARCore — pakai \"Dinding manual\" " +
            "dengan mengetuk kaki dinding."
    ),
    GuideStep(
        ARMode.KERAMIK, AppIcons.Tiles, "Pasang keramik",
        "Pilih keramik Roman, lalu ketuk lantai. Bila lantai sudah berkeramik, grid diselaraskan dengan nat " +
            "aslinya. Simpan hasilnya lewat ikon ringkasan di kanan atas."
    ),
)

/**
 * Panduan singkat 3 langkah (satu per aset) saat AR dibuka pertama kali (Fase 7). Status "sudah
 * dilihat" disimpan di DataStore oleh pemanggil lewat [onDone].
 *
 * @param onStepMode mode AR ikut berganti sesuai langkah, agar kamera langsung menampilkan aset itu.
 */
@Composable
internal fun ArOnboarding(
    onStepMode: (ARMode) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    val last = index == Steps.lastIndex
    BackHandler { if (index > 0) index-- else onDone() }

    Box(
        modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            // Menahan ketukan agar tidak menaruh objek AR di belakang panduan.
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            Modifier
                .navigationBarsPadding()
                .padding(16.dp)
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Surface)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedContent(targetState = index, label = "ar-guide") { i ->
                val step = Steps[i]
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
                ) {
                    Box(
                        Modifier.size(64.dp).clip(CircleShape).background(Sage50),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(step.icon, contentDescription = null, tint = Sage800, modifier = Modifier.size(30.dp))
                    }
                    Text(
                        "Langkah ${i + 1} dari ${Steps.size}",
                        style = AppText.Caption,
                        color = TextSecondaryDs
                    )
                    Text(
                        step.title,
                        style = AppText.TitleM,
                        color = TextPrimaryDs,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(step.body, style = AppText.BodyS, color = TextSecondaryDs, textAlign = TextAlign.Center)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Steps.indices.forEach { i ->
                    Box(
                        Modifier
                            .size(if (i == index) 18.dp else 6.dp, 6.dp)
                            .clip(CircleShape)
                            .background(if (i == index) Forest else Sage300)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                PrimaryButton(
                    label = if (last) "Tutup" else "Lewati",
                    onClick = onDone,
                    style = PillButtonStyle.Secondary,
                    height = 48.dp,
                    modifier = Modifier.weight(1f)
                )
                PrimaryButton(
                    label = if (last) "Mulai" else "Lanjut",
                    icon = if (last) AppIcons.Check else null,
                    onClick = {
                        if (last) onDone() else {
                            index++
                            onStepMode(Steps[index].mode)
                        }
                    },
                    height = 48.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
    // Langkah pertama → mode Perabotan.
    androidx.compose.runtime.LaunchedEffect(Unit) { onStepMode(Steps[index].mode) }
}
