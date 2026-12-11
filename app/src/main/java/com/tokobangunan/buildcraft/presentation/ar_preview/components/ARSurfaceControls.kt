package com.tokobangunan.buildcraft.presentation.ar_preview.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.presentation.ar_preview.GroutColor
import com.tokobangunan.buildcraft.presentation.ar_preview.WALL_HEIGHT_MAX_M
import com.tokobangunan.buildcraft.presentation.ar_preview.WALL_HEIGHT_MIN_M
import com.tokobangunan.buildcraft.presentation.ar_preview.fmt1
import com.tokobangunan.buildcraft.presentation.components.AppChip
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Border
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.Radius
import com.tokobangunan.buildcraft.presentation.theme.Sage50
import com.tokobangunan.buildcraft.presentation.theme.Sage800
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs

/** Peringatan warna wajib (Fase 4). */
internal const val PAINT_COLOUR_DISCLAIMER = "Warna di layar adalah perkiraan; cek kartu warna fisik di toko."

/**
 * Tahan untuk melihat ruangan asli (cat/keramik disembunyikan), lepas untuk kembali — perbandingan
 * sebelum/sesudah di ARCore. TalkBack: ketuk dua kali mengganti tampilan.
 */
@Composable
internal fun CompareHoldButton(onComparingChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    var pressed by remember { mutableStateOf(false) }
    val callback by rememberUpdatedState(onComparingChange)
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(Radius.Pill)
            .background(if (pressed) Forest else Sage50)
            .pointerInput(Unit) {
                detectTapGestures(onPress = {
                    pressed = true
                    callback(true)
                    tryAwaitRelease()
                    pressed = false
                    callback(false)
                })
            }
            .semantics {
                role = Role.Button
                contentDescription = "Tahan untuk melihat ruangan asli"
                stateDescription = if (pressed) "Menampilkan asli" else "Menampilkan desain"
                onClick(label = "Ganti sebelum/sesudah") {
                    pressed = !pressed
                    callback(pressed)
                    true
                }
            }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            if (pressed) "Asli" else "Tahan: lihat asli",
            style = AppText.LabelM,
            color = if (pressed) Color.White else Sage800,
            maxLines = 1
        )
    }
}

/**
 * Kontrol cat khusus ARCore: dinding terpilih, tinggi dinding, opasitas, sebelum/sesudah, peringatan.
 * @param showWallHeight ada dinding ARCore yang dicat (dinding manual punya tinggi sendiri).
 */
@Composable
internal fun PaintArControls(
    paintedWalls: Int,
    selectedWallLabel: String?,
    onRemoveSelectedWall: () -> Unit,
    onClearAll: () -> Unit,
    opacity: Float,
    onOpacityChange: (Float) -> Unit,
    onComparingChange: (Boolean) -> Unit,
    showWallHeight: Boolean = false,
    wallHeightM: Float = 3f,
    onWallHeightChange: (Float) -> Unit = {},
    realistic: Boolean = false,
    onRealisticChange: ((Boolean) -> Unit)? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (onRealisticChange != null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("Cat realistis", style = AppText.LabelM, color = TextPrimaryDs)
                    Text(
                        if (realistic) "Cat mengikuti tepi dinding asli & bayangannya, seperti foto ruangan bercat."
                        else "Mati: cat tampil sebagai bidang warna di atas dinding (mode lama).",
                        style = AppText.Caption,
                        color = TextSecondaryDs
                    )
                }
                Switch(
                    checked = realistic,
                    onCheckedChange = onRealisticChange,
                    colors = SwitchDefaults.colors(checkedTrackColor = Forest),
                    modifier = Modifier.semantics { contentDescription = "Cat realistis" }
                )
            }
        }
        Text(
            when {
                paintedWalls == 0 -> "Ketuk dinding untuk mengecat seluruh dinding dengan warna terpilih."
                selectedWallLabel != null -> "Dinding terpilih: $selectedWallLabel. Pilih warna lain untuk mengganti (accent wall)."
                else -> "$paintedWalls dinding dicat. Ketuk dinding untuk memilih/mengecat."
            },
            style = AppText.BodyS,
            color = TextPrimaryDs
        )
        if (showWallHeight) {
            Text(
                if (realistic) "Tinggi = batas atas cat dari lantai (mis. dinding booth ±2,5 m) & dasar hitungan luas."
                else "Cat menutup dinding dari lantai. Gerakkan kamera pelan menyusuri dinding sampai ke ujung-ujungnya " +
                    "agar lebarnya terbaca.",
                style = AppText.Caption,
                color = TextSecondaryDs
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Tinggi ${wallHeightM.toDouble().fmt1()} m",
                    style = AppText.Caption,
                    color = TextSecondaryDs,
                    modifier = Modifier.widthIn(min = 72.dp)
                )
                Slider(
                    value = wallHeightM,
                    onValueChange = { onWallHeightChange((it * 10f).let(Math::round) / 10f) },
                    valueRange = WALL_HEIGHT_MIN_M..WALL_HEIGHT_MAX_M,
                    colors = SliderDefaults.colors(thumbColor = Forest, activeTrackColor = Forest),
                    modifier = Modifier
                        .weight(1f)
                        .semantics { contentDescription = "Tinggi dinding ${wallHeightM.toDouble().fmt1()} meter" }
                )
            }
        }
        if (paintedWalls > 0) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (selectedWallLabel != null) {
                    AppChip(label = "Hapus cat dinding ini", selected = false, onClick = onRemoveSelectedWall)
                }
                AppChip(label = "Hapus semua", selected = false, onClick = onClearAll)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (realistic) {
                // Cat realistis selalu penuh (warna kartu cat); opasitas hanya untuk mode lama.
                Text(
                    "Tahan tombol untuk membandingkan dengan dinding asli.",
                    style = AppText.Caption,
                    color = TextSecondaryDs,
                    modifier = Modifier.weight(1f)
                )
            } else {
                Text("Opasitas", style = AppText.Caption, color = TextSecondaryDs)
                Slider(
                    value = opacity,
                    onValueChange = onOpacityChange,
                    valueRange = 0.3f..1f,
                    colors = SliderDefaults.colors(thumbColor = Forest, activeTrackColor = Forest),
                    modifier = Modifier
                        .weight(1f)
                        .semantics { contentDescription = "Opasitas cat ${(opacity * 100).toInt()} persen" }
                )
            }
            CompareHoldButton(onComparingChange = onComparingChange)
        }
        Text(PAINT_COLOUR_DISCLAIMER, style = AppText.Caption, color = TextSecondaryDs)
    }
}

/**
 * Kontrol keramik khusus ARCore: tebal & warna nat, titik awal kisi, sebelum/sesudah.
 * @param gridMessage status pembacaan garis nat lantai asli (null = belum dipasang).
 */
@Composable
internal fun TileArControls(
    hasOrigin: Boolean,
    gridMessage: String?,
    groutMm: Float,
    onGroutChange: (Float) -> Unit,
    groutColor: GroutColor,
    onGroutColorChange: (GroutColor) -> Unit,
    onResetOrigin: () -> Unit,
    onComparingChange: (Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            if (hasOrigin) "Ketuk lantai lagi untuk membaca ulang nat & menggeser titik awal."
            else "Ketuk lantai untuk memasang keramik (ukuran asli). Garis nat lantai asli dibaca otomatis.",
            style = AppText.BodyS,
            color = TextPrimaryDs
        )
        if (gridMessage != null) {
            Text(
                gridMessage,
                style = AppText.Caption,
                color = TextSecondaryDs,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Nat ${groutMm.toDouble().fmt1().removeSuffix(",0")} mm", style = AppText.Caption, color = TextSecondaryDs,
                modifier = Modifier.widthIn(min = 64.dp))
            Slider(
                value = groutMm,
                onValueChange = { onGroutChange((it * 2f).let(Math::round) / 2f) },
                valueRange = 1f..10f,
                colors = SliderDefaults.colors(thumbColor = Forest, activeTrackColor = Forest),
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = "Tebal nat ${groutMm.toDouble().fmt1()} milimeter" }
            )
            CompareHoldButton(onComparingChange = onComparingChange)
        }
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GroutColor.entries.forEach { c ->
                GroutSwatch(color = c, selected = c == groutColor, onClick = { onGroutColorChange(c) })
            }
            if (hasOrigin) AppChip(label = "Lepas keramik", selected = false, onClick = onResetOrigin)
        }
    }
}

@Composable
private fun GroutSwatch(color: GroutColor, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(Radius.Pill)
            .clickable(role = Role.RadioButton, onClickLabel = "Pilih nat ${color.label}", onClick = onClick)
            .then(if (selected) Modifier.border(2.dp, Forest, Radius.Pill) else Modifier.border(1.dp, Border, Radius.Pill))
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(Color(color.argb))
                .border(1.dp, Border, CircleShape)
        )
        Text(color.label, style = AppText.Caption, color = if (selected) Forest else TextSecondaryDs)
    }
}

/** Lencana kecil di kartu keramik: tekstur bukan foto produk. */
@Composable
internal fun IllustrationBadge(modifier: Modifier = Modifier) {
    Text(
        "Ilustrasi – bukan produk asli",
        style = AppText.Caption,
        color = Color.White,
        maxLines = 2,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xB3000000))
            .padding(horizontal = 4.dp, vertical = 2.dp)
    )
}
