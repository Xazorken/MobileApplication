package com.tokobangunan.buildcraft.presentation.product_detail

import com.tokobangunan.buildcraft.presentation.theme.ForestInk
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.tokobangunan.buildcraft.presentation.stores.distanceLabel
import com.tokobangunan.buildcraft.presentation.stores.PurchaseLinksSection
import com.tokobangunan.buildcraft.data.store.PlacesStoreRepository
import com.tokobangunan.buildcraft.domain.store.StoreStock
import com.tokobangunan.buildcraft.domain.store.PurchaseLinkBuilder
import com.tokobangunan.buildcraft.domain.store.NearbyStore
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.R
import com.tokobangunan.buildcraft.data.model.AssetSources
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.RoomType
import com.tokobangunan.buildcraft.presentation.components.AppIconButton
import com.tokobangunan.buildcraft.presentation.components.AppIcons
import com.tokobangunan.buildcraft.presentation.components.AppTopBar
import com.tokobangunan.buildcraft.presentation.components.FurnitureImage
import com.tokobangunan.buildcraft.presentation.components.IconButtonStyle
import com.tokobangunan.buildcraft.presentation.components.Intents
import com.tokobangunan.buildcraft.presentation.components.displayName
import com.tokobangunan.buildcraft.presentation.components.fullName
import com.tokobangunan.buildcraft.presentation.components.priceLabel
import com.tokobangunan.buildcraft.presentation.components.parseHexColor
import com.tokobangunan.buildcraft.presentation.components.typeLabel
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Canvas
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.ForestSoft
import com.tokobangunan.buildcraft.presentation.theme.Radius
import com.tokobangunan.buildcraft.presentation.theme.Sand
import com.tokobangunan.buildcraft.presentation.theme.Surface
import com.tokobangunan.buildcraft.presentation.theme.TextOnDark
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs
import java.util.Locale

/** Foto ruangan Figma sebagai latar hero sesuai kategori ruangan perabotan. */
@DrawableRes
private fun heroRoomPhoto(room: RoomType): Int = when (room) {
    RoomType.RUANG_TAMU -> R.drawable.img_room_living
    RoomType.DAPUR -> R.drawable.img_room_dining
    else -> R.drawable.img_room_chair
}

/**
 * Detail Produk — Figma "02 · Detail Produk" (4:209), untuk perabotan produk nyata.
 */
@Composable
fun ProductDetailScreen(
    furniture: FurnitureItem,
    onBack: () -> Unit,
    onTryInAR: (FurnitureItem) -> Unit,
    onOpenStores: () -> Unit,
    /** Fase 6: toko nyata terdekat (Places) untuk "Tersedia di toko" & urutan link beli. */
    nearbyStores: List<NearbyStore> = emptyList(),
    /** Minta pencarian toko furnitur di latar (hanya bila izin lokasi & API key ada). */
    onNeedStores: () -> Unit = {},
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    var isFavorite by rememberSaveable(furniture.id) { mutableStateOf(false) }
    val stores = nearbyStores.filter { StoreStock.PERABOTAN in it.stock }
    val purchaseLinks = remember(furniture.id, nearbyStores) {
        PurchaseLinkBuilder.rank(PurchaseLinkBuilder.forFurniture(furniture), nearbyStores)
    }
    LaunchedEffect(furniture.id) { onNeedStores() }

    // Edge-to-edge (targetSdk 37): PriceBar kini berada di atas navigation bar.
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = Modifier.fillMaxSize().background(Canvas)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 104.dp + navBarBottom)
        ) {
            AppTopBar(
                title = "Detail Produk",
                onBack = onBack,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                AppIconButton(
                    icon = AppIcons.Share, contentDescription = "Bagikan",
                    onClick = {
                        Intents.shareText(
                            context,
                            "${furniture.fullName()} (${furniture.typeLabel()}) — ${furniture.priceLabel()}\n" +
                                (furniture.productUrl?.let { "$it\n" } ?: "") +
                                "Coba di ruanganmu dengan BuildCraft AR."
                        )
                    },
                    style = IconButtonStyle.Light, size = 42.dp
                )
                AppIconButton(
                    icon = if (isFavorite) AppIcons.HeartFilled else AppIcons.Heart,
                    contentDescription = if (isFavorite) "Hapus dari favorit" else "Tambah ke favorit",
                    onClick = { isFavorite = !isFavorite },
                    style = IconButtonStyle.Light, size = 42.dp,
                    tint = if (isFavorite) Sand else null
                )
            }

            HeroSection(furniture)

            SpecChips(furniture)

            SourceAndLink(furniture = furniture)

            PurchaseLinksSection(
                links = purchaseLinks,
                hasNearbyData = nearbyStores.any { it.chain != null },
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)
            )

            NearbyStores(
                stores = stores,
                onStoreClick = { Intents.openRoute(context, it.location.latitude, it.location.longitude, it.id) },
                onSeeAll = onOpenStores
            )
        }

        PriceBar(
            priceText = furniture.priceLabel(short = furniture.hasVerifiedPrice),
            verified = furniture.hasVerifiedPrice,
            onTryInAR = { onTryInAR(furniture) },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 20.dp)
        )
    }
}

@Composable
private fun HeroSection(furniture: FurnitureItem) {
    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .height(400.dp)
            .clip(RoundedCornerShape(Radius.sheet))
    ) {
        Image(
            painter = painterResource(heroRoomPhoto(furniture.roomCategory)),
            contentDescription = "Contoh ruangan ${furniture.roomCategory.displayName}",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // AR badge
        Row(
            modifier = Modifier
                .padding(14.dp)
                .clip(Radius.Pill)
                .background(Surface.copy(alpha = 0.88f))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(AppIcons.Cube, contentDescription = null, tint = ForestInk, modifier = Modifier.size(14.dp))
            Text(
                if (furniture.modelAsset != null) "Model 3D tersedia" else "Model 3D belum tersedia",
                style = AppText.Caption, color = ForestInk
            )
        }
        // Foto latar adalah ilustrasi ruangan Figma, bukan foto produk ini.
        Text(
            "Ilustrasi ruangan",
            style = AppText.Caption,
            color = TextPrimaryDs,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(14.dp)
                .clip(Radius.Pill)
                .background(Surface.copy(alpha = 0.88f))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        )
        // Info card (glass terang)
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.card))
                .background(Surface.copy(alpha = 0.86f))
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(92.dp).clip(RoundedCornerShape(Radius.lg))) {
                FurnitureImage(furniture, iconSize = 32.dp)
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = furniture.brand,
                    style = AppText.Caption,
                    color = TextSecondaryDs,
                    maxLines = 1
                )
                Text(
                    text = furniture.displayName(),
                    style = AppText.DisplayM,
                    color = TextPrimaryDs,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${furniture.typeLabel()} • ${furniture.roomCategory.displayName}",
                    style = AppText.BodyS,
                    color = TextSecondaryDs,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Varian warna: data hanya punya satu warna → satu swatch terpilih.
                    Box(
                        Modifier
                            .size(18.dp)
                            .border(1.5.dp, Forest, CircleShape)
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(furniture.colorHex))
                    )
                    Text(furniture.color, style = AppText.Caption, color = TextSecondaryDs, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun SpecChips(furniture: FurnitureItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SpecChip(AppIcons.Ruler, furniture.dimensionLabel)
        SpecChip(AppIcons.Layers, furniture.material.substringBefore(",").trim())
        furniture.assetLicense?.let { license -> SpecChip(AppIcons.Cube, "Model 3D • $license") }
    }
}

/** Sumber aset + lisensi, dan tautan ke halaman produk resmi (bukan klaim stok toko lokal). */
@Composable
private fun SourceAndLink(furniture: FurnitureItem) {
    val source = AssetSources.byKey(furniture.assetSource)
    Column(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(furniture.description, style = AppText.BodyS, color = TextPrimaryDs)
        Text("Ukuran resmi: ${furniture.measurementsRaw}", style = AppText.Caption, color = TextSecondaryDs)
        if (source != null) {
            Text(
                "Sumber model 3D: ${source.name} (${source.license})" +
                    if (source.nonCommercial) " — hanya non-komersial" else "",
                style = AppText.Caption,
                color = TextSecondaryDs
            )
        }
        // Halaman produk resmi kini link pertama di PurchaseLinksSection (Fase 6).
    }
}

@Composable
private fun SpecChip(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier
            .clip(Radius.Pill)
            .background(Surface)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = TextPrimaryDs, modifier = Modifier.size(14.dp))
        Text(text, style = AppText.Caption, color = TextPrimaryDs, maxLines = 1)
    }
}

@Composable
private fun NearbyStores(stores: List<NearbyStore>, onStoreClick: (NearbyStore) -> Unit, onSeeAll: () -> Unit) {
    Column(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(Radius.Pill)
                .clickable(role = Role.Button, onClick = onSeeAll),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(AppIcons.MapPin, contentDescription = null, tint = TextPrimaryDs, modifier = Modifier.size(14.dp))
            Text(
                if (stores.isEmpty()) "Cari toko furnitur terdekat"
                else "${stores.size} toko furnitur dalam radius ${(PlacesStoreRepository.SEARCH_RADIUS_M / 1000).toInt()} km",
                style = AppText.LabelM,
                color = TextPrimaryDs
            )
            Icon(AppIcons.ChevronRight, contentDescription = null, tint = TextSecondaryDs, modifier = Modifier.size(16.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            stores.take(2).forEach { store ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(Radius.lg))
                        .background(Surface)
                        .clickable(role = Role.Button, onClickLabel = "Rute ke ${store.name}") { onStoreClick(store) }
                        .padding(start = 12.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(store.name, style = AppText.Caption, color = TextPrimaryDs, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            distanceLabel(store.distanceM),
                            style = AppText.Caption, color = TextSecondaryDs
                        )
                    }
                    Icon(AppIcons.Navigation, contentDescription = null, tint = TextPrimaryDs, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
private fun PriceBar(priceText: String, verified: Boolean, onTryInAR: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(Radius.Pill)
            .background(Forest)
            .padding(start = 24.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            if (verified) {
                Text(priceText, style = AppText.DisplayL, color = TextOnDark, maxLines = 1)
                Text(
                    "/unit", style = AppText.BodyS, color = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            } else {
                // Harga belum dicek di sumber resmi: jangan tampilkan angka karangan.
                Text(priceText, style = AppText.LabelM, color = TextOnDark, maxLines = 2)
            }
        }
        Spacer(Modifier.size(8.dp))
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .clip(Radius.Pill)
                .background(ForestSoft)
                .clickable(role = Role.Button, onClick = onTryInAR)
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(AppIcons.Cube, contentDescription = null, tint = TextOnDark, modifier = Modifier.size(16.dp))
            Text("Coba di AR", style = AppText.LabelM, color = TextOnDark)
        }
    }
}
