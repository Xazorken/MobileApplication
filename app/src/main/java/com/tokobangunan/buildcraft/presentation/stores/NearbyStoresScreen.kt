package com.tokobangunan.buildcraft.presentation.stores

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.presentation.components.AppChip
import com.tokobangunan.buildcraft.presentation.components.AppIconButton
import com.tokobangunan.buildcraft.presentation.components.AppIcons
import com.tokobangunan.buildcraft.presentation.components.AppTopBar
import com.tokobangunan.buildcraft.presentation.components.IconButtonStyle
import com.tokobangunan.buildcraft.presentation.components.Intents
import com.tokobangunan.buildcraft.presentation.components.StoreCard
import com.tokobangunan.buildcraft.presentation.components.parseHexColor
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Canvas as CanvasColor
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.Sage50
import com.tokobangunan.buildcraft.presentation.theme.Sage600
import com.tokobangunan.buildcraft.presentation.theme.Sage800
import com.tokobangunan.buildcraft.presentation.theme.Sand
import com.tokobangunan.buildcraft.presentation.theme.Surface
import com.tokobangunan.buildcraft.presentation.theme.TextOnDark
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs
import kotlinx.coroutines.launch
import java.util.Locale

/** Filter chip Figma: Semua | Bahan Bangunan | Furnitur. */
enum class StoreFilter(val label: String) {
    SEMUA("Semua"), BAHAN("Bahan Bangunan"), FURNITUR("Furnitur");

    fun matches(store: Store): Boolean = when (this) {
        SEMUA -> true
        BAHAN -> StoreStock.CAT in store.stock || StoreStock.KERAMIK in store.stock
        FURNITUR -> StoreStock.PERABOTAN in store.stock
    }
}

/** Item desain pengguna (dari proyek tersimpan / perabot AR) untuk baris "Untuk desainmu". */
data class DesignItem(val label: String, val colorHex: String)

private val idLocale = Locale("id", "ID")

/**
 * Toko Terdekat — Figma 06 · Toko Terdekat.
 * Toko & lokasi adalah DATA CONTOH ([StoreData]); aksi Rute/Telepon/Beli Online membuka aplikasi sistem.
 */
@Composable
fun NearbyStoresScreen(
    initialFilter: StoreFilter,
    designItems: List<DesignItem>,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var filter by rememberSaveable { mutableStateOf(initialFilter) }
    var sortByRating by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val stores = StoreData.stores
        .filter(filter::matches)
        .let { list -> if (sortByRating) list.sortedByDescending { it.rating } else list.sortedBy { it.distanceKm } }
    val headerCount = if (designItems.isEmpty()) 3 else 4

    Column(
        Modifier
            .fillMaxSize()
            .background(CanvasColor)
            .statusBarsPadding()
    ) {
        AppTopBar(
            title = "Toko Terdekat",
            onBack = onBack,
            modifier = Modifier.padding(horizontal = 4.dp),
            actions = {
                AppIconButton(
                    icon = AppIcons.Sliders,
                    contentDescription = if (sortByRating) "Urutkan berdasarkan jarak" else "Urutkan berdasarkan rating",
                    onClick = {
                        sortByRating = !sortByRating
                        Toast.makeText(
                            context,
                            if (sortByRating) "Diurutkan: rating tertinggi" else "Diurutkan: jarak terdekat",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    style = IconButtonStyle.Light,
                    size = 42.dp
                )
            }
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "location") { LocationCard() }
            item(key = "map") {
                StoreMap(
                    stores = stores.filter { it.distanceKm <= StoreData.radiusKm },
                    onPinClick = { store ->
                        val idx = stores.indexOf(store)
                        if (idx >= 0) scope.launch { listState.animateScrollToItem(headerCount + idx) }
                    }
                )
            }
            item(key = "filters") {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StoreFilter.entries.forEach { f ->
                        AppChip(label = f.label, selected = filter == f, onClick = { filter = f })
                    }
                }
            }
            if (designItems.isNotEmpty()) {
                item(key = "design") { DesignRow(designItems) }
            }
            if (stores.isEmpty()) {
                item(key = "empty") {
                    Text(
                        "Belum ada toko untuk kategori ini di sekitarmu",
                        style = AppText.BodyS, color = TextSecondaryDs,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            }
            items(stores, key = { it.id }) { store ->
                StoreCard(
                    store = store.name,
                    meta = "${String.format(idLocale, "%.1f", store.distanceKm)} km • Buka hingga ${store.openUntil}",
                    rating = String.format(idLocale, "%.1f", store.rating),
                    onRoute = { Intents.openMapsSearch(context, store.name) },
                    onCall = { Intents.dial(context, store.phone) },
                    onBuyOnline = { Intents.openUrl(context, store.onlineUrl) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item(key = "bottom") { Box(Modifier.navigationBarsPadding()) }
        }
    }
}

@Composable
private fun LocationCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Surface)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(Sage50),
            contentAlignment = Alignment.Center
        ) {
            Icon(AppIcons.Navigation, contentDescription = null, tint = Sage800, modifier = Modifier.size(16.dp))
        }
        Column(Modifier.weight(1f)) {
            Text("Lokasimu sekarang", style = AppText.Caption, color = TextSecondaryDs)
            Text(StoreData.currentAddress, style = AppText.LabelM, color = TextPrimaryDs, maxLines = 1)
        }
        // Lokasi belum dari GPS → ditandai "Contoh" (Figma: "Live")
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Sand.copy(alpha = 0.16f))
                .padding(horizontal = 9.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(Sand))
            Text("Contoh", style = AppText.Caption, color = Sage800)
        }
    }
}

/** Peta ilustrasi (Figma "Map", 328×196) digambar dengan Canvas + pin toko. */
@Composable
private fun StoreMap(stores: List<Store>, onPinClick: (Store) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(328f / 196f)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFFE8F0ED))
            .semantics { contentDescription = "Peta toko dalam radius ${StoreData.radiusKm} km" }
    ) {
        Canvas(Modifier.fillMaxSize()) { drawIllustratedMap() }

        // Pin toko pada posisi ternormalisasi (mapX, mapY), dijaga tetap di dalam peta
        Layout(
            modifier = Modifier.fillMaxSize(),
            content = { stores.forEach { StorePin(it, onClick = { onPinClick(it) }) } }
        ) { measurables, constraints ->
            val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
            layout(constraints.maxWidth, constraints.maxHeight) {
                placeables.forEachIndexed { i, p ->
                    val s = stores[i]
                    val x = (s.mapX * constraints.maxWidth - p.width / 2).toInt()
                        .coerceIn(0, (constraints.maxWidth - p.width).coerceAtLeast(0))
                    val y = (s.mapY * constraints.maxHeight - p.height / 2).toInt()
                        .coerceIn(0, (constraints.maxHeight - p.height).coerceAtLeast(0))
                    p.place(x, y)
                }
            }
        }

        Text(
            "Radius ${StoreData.radiusKm} km",
            style = AppText.Caption,
            color = Sage800,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 12.dp, y = (-12).dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.9f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

private fun DrawScope.drawIllustratedMap() {
    val s = size.width / 328f
    fun band(cx: Float, cy: Float, w: Float, h: Float, deg: Float, color: Color) {
        rotate(deg, pivot = Offset(cx * s, cy * s)) {
            drawRect(color, topLeft = Offset((cx - w / 2) * s, (cy - h / 2) * s), size = Size(w * s, h * s))
        }
    }
    // Taman
    drawRoundRect(
        Color(0xFFCCE0D4), topLeft = Offset(200 * s, 10 * s), size = Size(110 * s, 70 * s),
        cornerRadius = CornerRadius(18 * s)
    )
    // Sungai & jalan
    band(162f, 239.5f, 420f, 18f, 14f, Color(0xFFC7DEE8))
    band(178.8f, 46.7f, 420f, 12f, -8f, Color.White)
    band(178.4f, 165.9f, 420f, 8f, 6f, Color.White)
    band(122.9f, 95.9f, 12f, 260f, -12f, Color.White)
    band(211.4f, 98.7f, 8f, 260f, 10f, Color.White)
    band(171.4f, 32.6f, 300f, 6f, -30f, Color.White)
    // Radius & posisi pengguna
    val center = Offset(164 * s, 98 * s)
    drawCircle(Forest.copy(alpha = 0.05f), radius = 85 * s, center = center)
    drawCircle(
        Sage600.copy(alpha = 0.8f), radius = 85 * s, center = center,
        style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
    )
    drawCircle(Color.White, radius = 9 * s, center = center)
    drawCircle(Forest, radius = 6.5f * s, center = center)
}

@Composable
private fun StorePin(store: Store, onClick: () -> Unit) {
    val furnitureOnly = store.stock == setOf(StoreStock.PERABOTAN)
    Row(
        modifier = Modifier
            .shadow(6.dp, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(Color.White)
            .clickable(role = Role.Button, onClickLabel = "Lihat ${store.name}", onClick = onClick)
            .padding(start = 6.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(20.dp).clip(CircleShape).background(Forest), contentAlignment = Alignment.Center) {
            Icon(
                if (furnitureOnly) AppIcons.Sofa else AppIcons.Bag,
                contentDescription = null, tint = TextOnDark, modifier = Modifier.size(11.dp)
            )
        }
        Text(store.shortName, style = AppText.Caption, color = TextPrimaryDs)
    }
}

@Composable
private fun DesignRow(items: List<DesignItem>) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Untuk desainmu:", style = AppText.Caption, color = TextSecondaryDs)
        Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
            items.take(3).forEach {
                Box(
                    Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(parseHexColor(it.colorHex))
                        .border(1.5.dp, Color.White, CircleShape)
                )
            }
        }
        Text(
            items.joinToString(", ") { it.label },
            style = AppText.Caption, color = TextPrimaryDs,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}
