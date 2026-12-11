package com.tokobangunan.buildcraft.presentation.home

import com.tokobangunan.buildcraft.presentation.theme.ForestInk
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.R
import com.tokobangunan.buildcraft.data.model.Category
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.presentation.ar_preview.ARMode
import com.tokobangunan.buildcraft.presentation.catalog.CatalogViewModel
import com.tokobangunan.buildcraft.presentation.components.AppIconButton
import com.tokobangunan.buildcraft.presentation.components.AppIcons
import com.tokobangunan.buildcraft.presentation.components.FurnitureImage
import com.tokobangunan.buildcraft.presentation.components.IconButtonStyle
import com.tokobangunan.buildcraft.presentation.components.ProductCard
import com.tokobangunan.buildcraft.presentation.components.displayName
import com.tokobangunan.buildcraft.presentation.components.priceLabel
import com.tokobangunan.buildcraft.presentation.components.typeLabel
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Canvas
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.HeroGradientTop
import com.tokobangunan.buildcraft.presentation.theme.Radius
import com.tokobangunan.buildcraft.presentation.theme.Sage50
import com.tokobangunan.buildcraft.presentation.theme.Sage600
import com.tokobangunan.buildcraft.presentation.theme.Sage800
import com.tokobangunan.buildcraft.presentation.theme.Sand
import com.tokobangunan.buildcraft.presentation.theme.Surface
import com.tokobangunan.buildcraft.presentation.theme.TextOnDark
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs
import java.util.Calendar

/** Ruang kosong di bawah konten agar tidak tertutup FloatingBottomNav. */
private val BottomNavClearance = 104.dp

/**
 * Beranda — Figma "01 · Beranda" (4:70).
 *
 * @param favorites rekomendasi perabotan produk nyata dari ARVisualizerViewModel.
 */
@Composable
fun HomeScreen(
    catalogViewModel: CatalogViewModel,
    favorites: List<FurnitureItem>,
    furnitureCount: Int,
    cartItemCount: Int,
    onStartDesign: (ARMode) -> Unit,
    onOpenFurniture: (FurnitureItem) -> Unit,
    onSeeAllFavorites: () -> Unit,
    onOpenCart: () -> Unit,
    userName: String = "Calvin",
) {
    val products by catalogViewModel.products.collectAsState()
    val context = LocalContext.current
    val favoriteIds = rememberSaveable(saver = listSaver(), init = { mutableStateListOf<String>() })

    val paintCount = remember(products) {
        products.count { it.category == Category.CAT_INTERIOR || it.category == Category.CAT_EKSTERIOR }
    }
    val tileCount = remember(products) {
        products.count { it.category == Category.KERAMIK_LANTAI || it.category == Category.KERAMIK_DINDING }
    }

    // Edge-to-edge (targetSdk 37): gradien latar tetap sampai ke balik status bar, konten diberi jarak
    // dari status bar dan dari FloatingBottomNav yang kini berada di atas navigation bar.
    val systemBars = WindowInsets.systemBars.asPaddingValues()

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to HeroGradientTop,
                    0.55f to Canvas,
                    1f to Canvas
                )
            ),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = systemBars.calculateTopPadding(),
            bottom = BottomNavClearance + systemBars.calculateBottomPadding()
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        fullWidth {
            HomeHeader(
                userName = userName,
                cartItemCount = cartItemCount,
                onNotifications = {
                    Toast.makeText(context, "Belum ada notifikasi baru", Toast.LENGTH_SHORT).show()
                },
                onOpenCart = onOpenCart
            )
        }
        fullWidth { HeroTitle() }
        fullWidth {
            InspirationRow(onClick = { onStartDesign(ARMode.PERABOTAN) })
        }
        fullWidth {
            Row(
                modifier = Modifier.padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StartDesignCard(
                    title = "Cat Dinding",
                    subtitle = "$paintCount warna",
                    icon = AppIcons.Paint,
                    onClick = { onStartDesign(ARMode.CAT) },
                    modifier = Modifier.weight(1f)
                )
                StartDesignCard(
                    title = "Keramik",
                    subtitle = "$tileCount motif",
                    icon = AppIcons.Tiles,
                    onClick = { onStartDesign(ARMode.KERAMIK) },
                    modifier = Modifier.weight(1f)
                )
                StartDesignCard(
                    title = "Perabotan",
                    subtitle = "3D & AR",
                    icon = AppIcons.Sofa,
                    onClick = { onStartDesign(ARMode.PERABOTAN) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        fullWidth {
            SectionHeader(
                title = "Favorit Minggu Ini",
                action = if (furnitureCount > favorites.size) "Lihat semua" else null,
                onAction = onSeeAllFavorites
            )
        }
        items(favorites, key = { it.id }) { item ->
            val isFav = item.id in favoriteIds
            ProductCard(
                name = item.displayName(),
                category = item.typeLabel(),
                price = item.priceLabel(short = true),
                onClick = { onOpenFurniture(item) },
                isFavorite = isFav,
                onFavoriteClick = { if (isFav) favoriteIds.remove(item.id) else favoriteIds.add(item.id) },
                image = { FurnitureImage(item) }
            )
        }
    }
}

private fun androidx.compose.foundation.lazy.grid.LazyGridScope.fullWidth(
    content: @Composable () -> Unit
) = item(span = { GridItemSpan(maxLineSpan) }) { content() }

private fun listSaver() = androidx.compose.runtime.saveable.listSaver<
    androidx.compose.runtime.snapshots.SnapshotStateList<String>, String>(
    save = { it.toList() },
    restore = { mutableStateListOf(*it.toTypedArray()) }
)

private fun greeting(): String = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
    in 4..10 -> "Selamat pagi,"
    in 11..14 -> "Selamat siang,"
    in 15..17 -> "Selamat sore,"
    else -> "Selamat malam,"
}

@Composable
private fun HomeHeader(
    userName: String,
    cartItemCount: Int,
    onNotifications: () -> Unit,
    onOpenCart: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(42.dp).clip(CircleShape).background(Sand),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = userName.split(" ").filter { it.isNotBlank() }.take(2)
                        .joinToString("") { it.first().uppercase() }.ifEmpty { "?" },
                    style = AppText.LabelM,
                    color = TextOnDark
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(greeting(), style = AppText.BodyS, color = TextSecondaryDs)
                Text(userName, style = AppText.TitleS, color = TextPrimaryDs)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
            AppIconButton(
                icon = AppIcons.Bell, contentDescription = "Notifikasi",
                onClick = onNotifications, style = IconButtonStyle.Light, size = 42.dp
            )
            AppIconButton(
                icon = AppIcons.Bag, contentDescription = "Keranjang",
                onClick = onOpenCart, style = IconButtonStyle.Light, size = 42.dp,
                badgeCount = cartItemCount
            )
        }
    }
}

@Composable
private fun HeroTitle() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "COBA DULU,\nBARU BELI",
            style = AppText.DisplayXL,
            color = ForestInk,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = "Lihat cat, keramik, dan perabotan langsung di ruanganmu",
            style = AppText.BodyS,
            color = TextSecondaryDs,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp, bottom = 4.dp)
        )
    }
}

private data class InspirationPhoto(@DrawableRes val res: Int, val width: Dp, val corner: Dp, val label: String)

private val inspirationPhotos = listOf(
    InspirationPhoto(R.drawable.img_room_living, 168.dp, 64.dp, "Inspirasi ruang tamu"),
    InspirationPhoto(R.drawable.img_room_dining, 96.dp, 48.dp, "Inspirasi ruang makan"),
    InspirationPhoto(R.drawable.img_room_chair, 72.dp, 36.dp, "Inspirasi sudut kursi"),
)

/** Baris foto ruangan berbentuk pil yang meluber ke tepi kanan layar (Figma "Inspirasi"). */
@Composable
private fun InspirationRow(onClick: () -> Unit) {
    // Grid punya padding 20dp; tarik baris ini ke tepi kanan layar.
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .layoutBleedEnd(20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(end = 20.dp)
    ) {
        items(inspirationPhotos) { photo ->
            Image(
                painter = painterResource(photo.res),
                contentDescription = photo.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(photo.width)
                    .height(124.dp)
                    .clip(RoundedCornerShape(photo.corner))
                    .clickable(role = Role.Button, onClick = onClick)
            )
        }
    }
}

/** Melebarkan elemen sejauh [bleed] ke kanan melewati padding induk. */
private fun Modifier.layoutBleedEnd(bleed: Dp): Modifier = this.then(
    Modifier.layout { measurable, constraints ->
        val extra = bleed.roundToPx()
        val placeable = measurable.measure(
            constraints.copy(
                maxWidth = constraints.maxWidth + extra,
                minWidth = constraints.minWidth
            )
        )
        layout(constraints.maxWidth, placeable.height) { placeable.place(0, 0) }
    }
)

@Composable
private fun StartDesignCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Radius.xl))
            .background(Surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(Radius.sm)).background(Sage50),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Sage800, modifier = Modifier.size(18.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(title, style = AppText.LabelM, color = TextPrimaryDs, maxLines = 1)
            Text(subtitle, style = AppText.Caption, color = TextSecondaryDs, maxLines = 1)
        }
    }
}

@Composable
private fun SectionHeader(title: String, action: String?, onAction: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = AppText.TitleM, color = TextPrimaryDs, modifier = Modifier.semantics { heading() })
        if (action != null) {
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clip(Radius.Pill)
                    .clickable(role = Role.Button, onClick = onAction)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(action, style = AppText.BodyS, color = Sage600)
            }
        }
    }
}
