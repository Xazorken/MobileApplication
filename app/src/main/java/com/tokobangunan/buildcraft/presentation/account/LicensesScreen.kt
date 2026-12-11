package com.tokobangunan.buildcraft.presentation.account

import com.tokobangunan.buildcraft.presentation.theme.ForestInk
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
import com.tokobangunan.buildcraft.data.local.SurfaceSeedData
import com.tokobangunan.buildcraft.data.model.AssetSources
import com.tokobangunan.buildcraft.data.model.Product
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
    // Satu baris per warna/keramik (lini Matt & Sheen berbagi kode warna dan halaman yang sama).
    surfaces: List<Product> = (SurfaceSeedData.tiles + SurfaceSeedData.paints).distinctBy { it.colorCode ?: it.id },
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
                    "BuildCraft AR memakai model 3D dan foto produk nyata dari dataset terbuka, serta data " +
                        "warna cat dan spesifikasi keramik dari situs resmi produsen, berikut ini. " +
                        "Merek dan nama produk milik pemiliknya masing-masing; pemakaiannya tidak berarti " +
                        "ada dukungan atau kerja sama dengan pemilik merek.",
                    style = AppText.BodyS,
                    color = TextPrimaryDs
                )
            }
            items(AssetSources.all, key = { it.key }) { source ->
                SourceCard(source, onOpenUrl = openUrl)
            }
            item(key = "google-places") {
                // Fase 6: data toko terdekat dari Google Places (New) & link toko resmi.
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
                        "Google Maps Platform — Places API (New)",
                        style = AppText.TitleM,
                        color = TextPrimaryDs,
                        modifier = Modifier.semantics { heading() }
                    )
                    LabeledText(
                        "Dipakai untuk",
                        "Nama, alamat, jarak, rating, jam buka, telepon dan situs toko di layar Toko Terdekat. " +
                            "Lokasimu dikirim ke Google hanya saat mencari toko dan tidak disimpan aplikasi."
                    )
                    LabeledText(
                        "Link toko",
                        "\"Cari produk serupa\" membuka halaman pencarian di situs resmi IKEA, Informa, Mitra10, " +
                            "Depo Bangunan, AZKO, Tokopedia dan Shopee. Tidak ada kerja sama dengan toko-toko " +
                            "tersebut; stok dan harga mengikuti situs toko."
                    )
                    LinkRow("Ketentuan Google Maps Platform", "https://cloud.google.com/maps-platform/terms", openUrl)
                    LinkRow("Kebijakan Privasi Google", "https://policies.google.com/privacy", openUrl)
                }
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
            item {
                Text(
                    "Data cat & keramik (${surfaces.size}) • dicek ${SurfaceSeedData.CHECKED_ON}",
                    style = AppText.TitleM,
                    color = TextPrimaryDs,
                    modifier = Modifier.padding(top = 8.dp).semantics { heading() }
                )
            }
            items(surfaces, key = { "surface-" + it.id }) { product -> SurfaceDataRow(product, onOpenUrl = openUrl) }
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
            color = ForestInk
        )
        LabeledText("Kredit", source.requiredCredit)
        LabeledText("Perubahan", source.modifications)
        LabeledText("Catatan", source.notes)
        source.licenseUrl?.let { LinkRow("Teks lisensi ${source.license}", it, onOpenUrl) }
        LinkRow(if (source.licenseUrl != null) "Halaman dataset" else "Halaman sumber resmi", source.url, onOpenUrl)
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
        Text(label, style = AppText.LabelM, color = ForestInk, modifier = Modifier.weight(1f))
        Icon(AppIcons.External, contentDescription = null, tint = ForestInk, modifier = Modifier.size(14.dp))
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

@Composable
private fun SurfaceDataRow(product: Product, onOpenUrl: (String) -> Unit) {
    val source = AssetSources.byKey(product.assetSource)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Surface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        val title = if (product.colorCode != null) {
            "Jotun ${product.name.substringAfter("— ")} • ${product.colorHex.uppercase()}"
        } else {
            product.name
        }
        Text(title, style = AppText.LabelM, color = TextPrimaryDs)
        Text(
            (if (product.colorCode != null) "Kode warna ${product.colorCode} • Majestic True Beauty Matt/Sheen" else "Kode ${product.sku}") +
                " • ${source?.name ?: "sumber PERLU DIVERIFIKASI"}",
            style = AppText.Caption,
            color = TextSecondaryDs
        )
        if (product.colorCode == null) {
            Text("Tekstur di AR: ilustrasi – bukan produk asli", style = AppText.Caption, color = TextSecondaryDs)
        }
        product.productUrl?.let { url -> LinkRow("Halaman resmi", url, onOpenUrl) }
    }
}
