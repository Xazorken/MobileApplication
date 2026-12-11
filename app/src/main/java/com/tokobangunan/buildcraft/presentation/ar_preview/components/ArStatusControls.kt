package com.tokobangunan.buildcraft.presentation.ar_preview.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.domain.model.ArFallbackReason
import com.tokobangunan.buildcraft.domain.model.ManualWallIssue
import com.tokobangunan.buildcraft.domain.model.ManualWallStep
import com.tokobangunan.buildcraft.presentation.ar_preview.ARMode
import com.tokobangunan.buildcraft.presentation.components.AppChip
import com.tokobangunan.buildcraft.presentation.components.AppIconButton
import com.tokobangunan.buildcraft.presentation.components.AppIcons
import com.tokobangunan.buildcraft.presentation.components.IconButtonStyle
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Radius
import com.tokobangunan.buildcraft.presentation.theme.Sand
import com.tokobangunan.buildcraft.presentation.theme.TextOnDark

/*
 * Status sesi AR di atas kamera: kartu pemberitahuan (ARCore tidak tersedia, izin kamera),
 * panduan dinding manual, saran mode dari permukaan yang terlihat, dan tombol ganti mesin AR.
 */

/** Lebih gelap dari GlassFill agar teks panjang tetap terbaca di atas kamera. */
private val ArCardFill = Color.Black.copy(alpha = 0.66f)

/** Isi kartu pemberitahuan; [primary]/[secondary] adalah label tombol (null = tidak ada). */
internal data class ArNotice(
    val title: String,
    val body: String,
    val primary: String? = null,
    val secondary: String? = null,
)

/** Pesan sopan untuk mode klasik yang dipakai karena ARCore tidak tersedia. */
internal fun fallbackNotice(reason: ArFallbackReason): ArNotice? = when (reason) {
    ArFallbackReason.UNSUPPORTED -> ArNotice(
        title = "Mode AR tidak tersedia di perangkat ini",
        body = "Perangkat ini belum mendukung ARCore, jadi dinding dan lantai tidak bisa dideteksi " +
            "otomatis. Kamu tetap bisa mencoba cat, keramik, dan perabot di mode klasik.",
        secondary = "Mengerti",
    )
    ArFallbackReason.NOT_INSTALLED -> ArNotice(
        title = "Pasang Google Play Services for AR",
        body = "Agar dinding dan lantai terdeteksi otomatis, pasang Google Play Services for AR " +
            "(gratis di Play Store). Sementara itu, mode klasik tetap bisa dipakai.",
        primary = "Pasang",
        secondary = "Nanti",
    )
    ArFallbackReason.NEEDS_UPDATE -> ArNotice(
        title = "Perbarui Google Play Services for AR",
        body = "Versi yang terpasang terlalu lama untuk mode AR. Sementara itu, mode klasik tetap bisa dipakai.",
        primary = "Perbarui",
        secondary = "Nanti",
    )
    ArFallbackReason.INSTALL_DECLINED -> ArNotice(
        title = "Pemasangan dibatalkan",
        body = "Tidak apa-apa, mode klasik tetap bisa dipakai. Google Play Services for AR bisa " +
            "dipasang kapan saja.",
        primary = "Pasang",
        secondary = "Nanti",
    )
    ArFallbackReason.CHECK_FAILED -> ArNotice(
        title = "Dukungan AR belum bisa dicek",
        body = "Periksa koneksi internet, lalu coba lagi. Sementara itu, mode klasik dipakai.",
        primary = "Coba lagi",
        secondary = "Nanti",
    )
    ArFallbackReason.NONE, ArFallbackReason.USER_CHOICE -> null
}

/** Penjelasan sekali tampil saat mode AR (ARCore) aktif. */
/** Pemindaian dinding berlarut tanpa hasil; dinding polos sering tidak bisa dikenali ARCore. */
internal val WallNotFoundNotice = ArNotice(
    title = "Dinding belum terdeteksi",
    body = "Dinding putih polos sering tidak dikenali kamera, dan lantai tidak perlu dipindai. Ketuk dinding " +
        "yang ingin dicat, dinding langsung terpasang (paling akurat tepat di kaki dinding).",
    primary = "Dinding manual",
    secondary = "Nanti",
)

internal val ArCoreIntroNotice = ArNotice(
    title = "Mode AR aktif",
    body = "Ketuk dinding untuk mengecat seluruh dinding, ketuk lantai untuk memasang keramik (nat " +
        "lantai asli dibaca otomatis), atau taruh perabot 3D berukuran asli. Warna di layar tetap perkiraan.",
    // Aksi utama = tutup kartu; pindah ke mode klasik hanya pilihan sekunder (tidak tertekan tanpa sengaja).
    primary = "Mengerti",
    secondary = "Mode klasik",
)

/** Kartu kaca gelap: judul, isi, sorotan opsional, dan maksimal dua aksi teks (≥ 48dp). */
@Composable
internal fun ArNoticeCard(
    notice: ArNotice,
    modifier: Modifier = Modifier,
    highlight: String? = null,
    onPrimary: () -> Unit = {},
    onSecondary: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.lg))
            .background(ArCardFill)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp)
    ) {
        Text(notice.title, style = AppText.LabelM, color = TextOnDark, modifier = Modifier.padding(end = 8.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            notice.body,
            style = AppText.BodyS,
            color = TextOnDark.copy(alpha = 0.86f),
            modifier = Modifier.padding(end = 8.dp)
        )
        if (highlight != null) {
            Spacer(Modifier.height(6.dp))
            Text(highlight, style = AppText.BodyS, color = Sand, modifier = Modifier.padding(end = 8.dp))
        }
        if (notice.primary != null || notice.secondary != null) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                notice.secondary?.let { ArTextAction(it, onSecondary, emphasized = false) }
                notice.primary?.let { ArTextAction(it, onPrimary, emphasized = true) }
            }
        } else {
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ArTextAction(label: String, onClick: () -> Unit, emphasized: Boolean) {
    Text(
        text = label,
        style = AppText.LabelM,
        color = if (emphasized) Sand else TextOnDark.copy(alpha = 0.8f),
        modifier = Modifier
            .clip(Radius.Pill)
            .clickable(role = Role.Button, onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 12.dp)
    )
}

/** Panduan langkah "Tentukan dinding manual" (dua ketukan di garis lantai–dinding). */
@Composable
internal fun ManualWallGuide(
    step: ManualWallStep,
    issue: ManualWallIssue?,
    canFinish: Boolean,
    onFinish: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val notice = when {
        step == ManualWallStep.PICK_SECOND && canFinish -> ArNotice(
            title = "Dinding terpasang • perkiraan 3 m",
            body = "Dinding dipasang menghadap Anda. Ketuk Selesai, atau ketuk ujung lain dinding " +
                "di kaki dinding untuk lebar dan arah yang tepat.",
            primary = "Selesai",
            secondary = "Batal",
        )
        step == ManualWallStep.PICK_SECOND -> ArNotice(
            title = "Dinding manual • titik 2 dari 2",
            body = "Ketuk ujung lain dinding, masih di garis pertemuan lantai dan dinding.",
            secondary = "Batal",
        )
        else -> ArNotice(
            title = "Dinding manual",
            body = "Ketuk sekali tepat di kaki dinding (garis pertemuan lantai dan dinding). Bila lantai " +
                "belum bertitik putih, jarak dihitung dari Tinggi HP di tombol samping.",
            secondary = "Batal",
        )
    }
    ArNoticeCard(
        notice = notice,
        modifier = modifier,
        highlight = issue?.message(),
        onPrimary = onFinish,
        onSecondary = onCancel,
    )
}

private fun ManualWallIssue.message(): String = when (this) {
    ManualWallIssue.NO_FLOOR_AT_TAP ->
        "Ketukan terlalu tinggi atau terlalu jauh (maks. 8 m). Ketuk tepat di kaki dinding, di garis " +
            "pertemuan lantai dan dinding."
    ManualWallIssue.TOO_SHORT -> "Kedua titik terlalu dekat (minimal 30 cm). Ketuk ujung dinding yang lain."
    ManualWallIssue.TOO_WIDE -> "Jarak kedua titik lebih dari 15 m. Ketuk ulang titik kedua."
    ManualWallIssue.TRACKING_LOST -> "Pelacakan belum stabil. Gerakkan ponsel perlahan, lalu ketuk lagi."
}

/** Saran mode dari permukaan di tengah layar, mis. "Dinding terdeteksi • coba mode [Cat]". */
@Composable
internal fun ArModeSuggestionRow(
    surfaceLabel: String,
    modes: List<ARMode>,
    onSelect: (ARMode) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlassPill(text = "$surfaceLabel • coba mode", icon = AppIcons.Sparkles)
        modes.forEach { m ->
            AppChip(label = m.label, selected = false, onClick = { onSelect(m) }, leadingIcon = m.icon(), onGlass = true)
        }
        AppIconButton(
            icon = AppIcons.X,
            contentDescription = "Tutup saran mode",
            onClick = onDismiss,
            style = IconButtonStyle.Glass,
            size = 32.dp,
            iconSize = 14.dp
        )
    }
}

/** Tombol ganti mesin: ARCore (ARSceneView) ⇄ mode klasik (CameraX + Canvas). */
@Composable
internal fun ArEngineSwitch(arActive: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val description = if (arActive) "Beralih ke mode klasik tanpa ARCore" else "Beralih ke mode AR dengan ARCore"
    GlassPill(
        text = if (arActive) "Mode klasik" else "Mode AR",
        icon = if (arActive) AppIcons.Camera else AppIcons.Cube,
        onClick = onClick,
        modifier = modifier.semantics { contentDescription = description }
    )
}

/** Tombol mode "Tentukan dinding manual" (khusus mode Cat di ARCore). */
@Composable
internal fun ManualWallButton(
    step: ManualWallStep,
    onStart: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (step) {
        ManualWallStep.OFF -> GlassPill(
            text = "Dinding manual",
            icon = AppIcons.Ruler,
            onClick = onStart,
            modifier = modifier.semantics { contentDescription = "Tentukan dinding manual dengan dua ketukan" }
        )
        ManualWallStep.DONE -> GlassPill(
            text = "Hapus dinding manual",
            icon = AppIcons.Trash,
            onClick = onRemove,
            modifier = modifier
        )
        // Saat memilih titik, tombol "Batal" ada di kartu panduan.
        ManualWallStep.PICK_FIRST, ManualWallStep.PICK_SECOND -> Unit
    }
}

/** Layar tunggu hitam selagi dukungan ARCore dicek atau kamera berpindah pemakai. */
@Composable
internal fun ArLoadingState(text: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = TextOnDark, strokeWidth = 3.dp, modifier = Modifier.size(32.dp))
        Spacer(Modifier.height(12.dp))
        Text(text, style = AppText.BodyS, color = TextOnDark)
    }
}

/** Izin kamera untuk mode klasik (ARSceneView punya kartu izinnya sendiri). */
@Composable
internal fun CameraPermissionCard(
    needsSettings: Boolean,
    onRequest: () -> Unit,
    onOpenSettings: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize().padding(contentPadding), contentAlignment = Alignment.Center) {
        ArNoticeCard(
            notice = ArNotice(
                title = "Izin kamera diperlukan",
                body = if (needsSettings) {
                    "Akses kamera untuk aplikasi ini dimatikan. Aktifkan di Pengaturan agar pratinjau bisa tampil."
                } else {
                    "Pratinjau memakai kamera untuk melihat ruanganmu. Tidak ada yang direkam atau diunggah."
                },
                primary = if (needsSettings) "Buka Pengaturan" else "Izinkan kamera",
            ),
            onPrimary = if (needsSettings) onOpenSettings else onRequest
        )
    }
}
