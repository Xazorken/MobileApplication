package com.tokobangunan.buildcraft.presentation.stores

import com.tokobangunan.buildcraft.presentation.theme.ForestInk
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.domain.store.RankedPurchaseLink
import com.tokobangunan.buildcraft.domain.store.StoreChain
import com.tokobangunan.buildcraft.presentation.components.AppIcons
import com.tokobangunan.buildcraft.presentation.components.Intents
import com.tokobangunan.buildcraft.presentation.components.PillButtonStyle
import com.tokobangunan.buildcraft.presentation.components.PrimaryButton
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.Sage50
import com.tokobangunan.buildcraft.presentation.theme.Sage800
import com.tokobangunan.buildcraft.presentation.theme.Surface
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs
import java.util.Locale

private val idLocale = Locale.forLanguageTag("id-ID")

/**
 * Daftar link beli (Fase 6 §5a–c): halaman produk resmi dulu, lalu "Cari produk serupa" di situs
 * resmi toko — urut dari cabang terdekat. Dibuka di Chrome Custom Tabs.
 *
 * @param hasNearbyData false bila belum ada data toko terdekat (urutan belum berdasarkan jarak).
 */
@Composable
fun PurchaseLinksSection(
    links: List<RankedPurchaseLink>,
    hasNearbyData: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Beli produk ini", style = AppText.TitleS, color = TextPrimaryDs)
        if (links.isEmpty()) {
            Text("Belum ada link pembelian untuk produk ini.", style = AppText.BodyS, color = TextSecondaryDs)
        }
        links.forEach { ranked ->
            PurchaseLinkRow(ranked, onClick = { Intents.openInCustomTab(context, ranked.link.url) })
        }
        Text(
            if (hasNearbyData) {
                "Link \"produk serupa\" membuka pencarian di situs resmi toko, diurutkan dari cabang " +
                    "terdekat. Stok & harga mengikuti toko."
            } else {
                "Link \"produk serupa\" membuka pencarian di situs resmi toko. Buka Toko Terdekat dengan " +
                    "izin lokasi untuk mengurutkannya dari cabang terdekat."
            },
            style = AppText.Caption,
            color = TextSecondaryDs
        )
    }
}

@Composable
private fun PurchaseLinkRow(ranked: RankedPurchaseLink, onClick: () -> Unit) {
    val link = ranked.link
    val chain = StoreChain.ofLink(link)
    val title = if (link.similar) "Cari produk serupa di ${link.storeName}" else "Halaman produk resmi • ${link.storeName}"
    val subtitle = when {
        !link.similar -> "Link resmi dari pembuat produk"
        chain?.isMarketplace == true -> "Marketplace • pilih toko resmi/terverifikasi"
        ranked.nearestStoreM != null -> "Cabang terdekat ${distanceLabel(ranked.nearestStoreM)}"
        else -> "Situs resmi ${link.storeName}"
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (link.similar) Surface else Sage50)
            .clickable(role = Role.Button, onClickLabel = "Buka ${link.storeName}", onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (link.similar) AppIcons.Bag else AppIcons.External,
            contentDescription = null,
            tint = if (link.similar) Sage800 else ForestInk,
            modifier = Modifier.size(18.dp)
        )
        Column(Modifier.weight(1f)) {
            Text(title, style = AppText.LabelM, color = TextPrimaryDs, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = AppText.Caption, color = TextSecondaryDs, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(AppIcons.ChevronRight, contentDescription = null, tint = TextSecondaryDs, modifier = Modifier.size(16.dp))
    }
}

/** Lembar bawah "Beli" untuk kartu katalog & panel AR cat/keramik. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchaseLinksSheet(
    productName: String,
    links: List<RankedPurchaseLink>,
    hasNearbyData: Boolean,
    onOpenStores: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        // Tanpa status setengah terbuka (Material3 1.5: pengganti skipPartiallyExpanded).
        sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded)),
        containerColor = androidx.compose.ui.graphics.Color(0xFFF3F6F5),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(productName, style = AppText.BodyS, color = TextSecondaryDs, maxLines = 2, overflow = TextOverflow.Ellipsis)
            PurchaseLinksSection(links, hasNearbyData)
            PrimaryButton(
                label = "Lihat toko terdekat",
                icon = AppIcons.MapPin,
                onClick = {
                    onDismiss()
                    onOpenStores()
                },
                style = PillButtonStyle.Secondary,
                modifier = Modifier.fillMaxWidth()
            )
            Box(Modifier.padding(bottom = 8.dp))
        }
    }
}

internal fun distanceLabel(meters: Double): String =
    if (meters < 1000) "${meters.toInt()} m" else String.format(idLocale, "%.1f km", meters / 1000)
