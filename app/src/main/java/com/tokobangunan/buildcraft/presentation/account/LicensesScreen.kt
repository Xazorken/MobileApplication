package com.tokobangunan.buildcraft.presentation.account

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.data.local.SeedData
import com.tokobangunan.buildcraft.data.model.AssetSources
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.presentation.components.AppIcons
import com.tokobangunan.buildcraft.presentation.components.AppTopBar
import com.tokobangunan.buildcraft.presentation.components.fullName
import com.tokobangunan.buildcraft.presentation.components.typeLabel
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Border
import com.tokobangunan.buildcraft.presentation.theme.Canvas
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.Surface
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs

/**
 * Akun › Tentang & Lisensi: atribusi wajib untuk model 3D dan foto produk nyata yang dibundel
 * di assets/ (lihat [AssetSources]), serta daftar aset per produk dari katalog seed.
 */
@Composable
fun LicensesScreen(
    onBack: () -> Unit,
    furniture: List<FurnitureItem> = SeedData.initialFurniture,
) {
    val uriHandler = LocalUriHandler.current
    val openUrl: (String) -> Unit = { url -> runCatching { uriHandler.openUri(url) } }
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(modifier = Modifier.fillMaxSize().background(Canvas).statusBarsPadding()) {
        AppTopBar(title = "Tentang & Lisensi", onBack = onBack, modifier = Modifier.padding(top = 4.dp))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp + navBarBottom),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "BuildCraft AR memakai model 3D dan foto produk nyata dari dataset terbuka berikut. " +
                        "Merek dan nama produk milik pemiliknya masing-masing; pemakaiannya tidak berarti " +
                        "ada dukungan atau kerja sama dengan pemilik merek.",
                    style = AppText.BodyS,
                    color = TextPrimaryDs
                )
            }
            items(AssetSources.all, key = { it.key }) { source ->
                SourceCard(source, onOpenUrl = openUrl)
            }
            item {
                Text(
                    "Warna di layar dapat berbeda dari produk asli (kalibrasi layar, pencahayaan ruangan " +
                        "dan pemrosesan kamera). Harga yang belum diverifikasi tidak ditampilkan sebagai angka.",
                    style = AppText.Caption,
                    color = TextSecondaryDs
                )
            }
            item {
                Text(
                    "Aset per produk (${furniture.size})",
                    style = AppText.TitleM,
                    color = TextPrimaryDs,
                    modifier = Modifier.padding(top = 8.dp).semantics { heading() }
                )
            }
            items(furniture, key = { it.id }) { item -> AssetRow(item, onOpenUrl = openUrl) }
        }
    }
}

@Composable
private fun SourceCard(source: AssetSources.Info, onOpenUrl: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Surface)
            .border(1.dp, Border, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            source.name,
            style = AppText.TitleM,
            color = TextPrimaryDs,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            "Lisensi: ${source.license}" + if (source.nonCommercial) " (non-komersial)" else "",
            style = AppText.LabelM,
            color = Forest
        )
        LabeledText("Kredit", source.requiredCredit)
        LabeledText("Perubahan", source.modifications)
        LabeledText("Catatan", source.notes)
        LinkRow("Teks lisensi ${source.license}", source.licenseUrl, onOpenUrl)
        LinkRow("Halaman dataset", source.url, onOpenUrl)
    }
}

@Composable
private fun LabeledText(label: String, text: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = AppText.Caption.copy(fontWeight = FontWeight.SemiBold), color = TextPrimaryDs)
        Text(text, style = AppText.Caption, color = TextSecondaryDs)
    }
}

@Composable
private fun LinkRow(label: String, url: String, onOpenUrl: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClickLabel = "Buka $label") { onOpenUrl(url) },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = AppText.LabelM, color = Forest, modifier = Modifier.weight(1f))
        Icon(AppIcons.External, contentDescription = null, tint = Forest, modifier = Modifier.size(14.dp))
    }
}

@Composable
private fun AssetRow(item: FurnitureItem, onOpenUrl: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Surface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(item.fullName(), style = AppText.LabelM, color = TextPrimaryDs)
        Text(
            "${item.typeLabel()} • SKU ${item.sku} • ${item.assetLicense ?: "lisensi PERLU DIVERIFIKASI"}",
            style = AppText.Caption,
            color = TextSecondaryDs
        )
        item.modelAsset?.let { Text("File: assets/$it", style = AppText.Caption, color = TextSecondaryDs) }
        item.attributionText?.let { Text(it, style = AppText.Caption, color = TextSecondaryDs) }
        item.productUrl?.let { url -> LinkRow("Halaman produk asli", url, onOpenUrl) }
    }
}
