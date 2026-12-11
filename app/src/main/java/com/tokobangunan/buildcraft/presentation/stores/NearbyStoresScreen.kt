package com.tokobangunan.buildcraft.presentation.stores

import com.tokobangunan.buildcraft.presentation.theme.LightPalette
import com.tokobangunan.buildcraft.presentation.theme.ForestInk
import android.Manifest
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tokobangunan.buildcraft.data.store.PlacesStoreRepository
import com.tokobangunan.buildcraft.domain.store.GeoMath
import com.tokobangunan.buildcraft.domain.store.GeoPoint
import com.tokobangunan.buildcraft.domain.store.NearbyStore
import com.tokobangunan.buildcraft.domain.store.StoreHoursMath
import com.tokobangunan.buildcraft.domain.store.StoreStock
import com.tokobangunan.buildcraft.presentation.components.AppChip
import com.tokobangunan.buildcraft.presentation.components.AppIconButton
import com.tokobangunan.buildcraft.presentation.components.AppIcons
import com.tokobangunan.buildcraft.presentation.components.AppTopBar
import com.tokobangunan.buildcraft.presentation.components.IconButtonStyle
import com.tokobangunan.buildcraft.presentation.components.Intents
import com.tokobangunan.buildcraft.presentation.components.PillButtonStyle
import com.tokobangunan.buildcraft.presentation.components.PrimaryButton
import com.tokobangunan.buildcraft.presentation.components.StoreCard
import com.tokobangunan.buildcraft.presentation.components.parseHexColor
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Canvas as CanvasColor
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.Sage50
import com.tokobangunan.buildcraft.presentation.theme.Sage600
import com.tokobangunan.buildcraft.presentation.theme.Sage800
import com.tokobangunan.buildcraft.presentation.theme.Sand
import com.tokobangunan.buildcraft.presentation.theme.Success
import com.tokobangunan.buildcraft.presentation.theme.Surface
import com.tokobangunan.buildcraft.presentation.theme.TextOnDark
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.TimeZone

/** Item desain pengguna (dari proyek tersimpan / perabot AR) untuk baris "Untuk desainmu". */
data class DesignItem(val label: String, val colorHex: String)

private val idLocale = Locale.forLanguageTag("id-ID")
private val SEARCH_RADIUS_KM = (PlacesStoreRepository.SEARCH_RADIUS_M / 1000).toInt()
private val LOCATION_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION,
)

/**
 * Toko Terdekat — Figma 06 · Toko Terdekat, dengan data nyata (Fase 6): lokasi GPS
 * (FusedLocationProvider) + toko dari Google Places (New). Tanpa izin lokasi atau API key, layar
 * tetap bisa dipakai lewat pencarian di Google Maps.
 */
@Composable
fun NearbyStoresScreen(
    viewModel: NearbyStoresViewModel,
    initialFilter: StoreFilter,
    designItems: List<DesignItem>,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var askedOnce by rememberSaveable { mutableStateOf(false) }
    var permanentlyDenied by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(initialFilter) { viewModel.setFilter(initialFilter) }
    // Izin bisa diberikan di Pengaturan lalu kembali ke layar ini.
    LifecycleResumeEffect(Unit) {
        viewModel.refreshPermission()
        onPauseOrDispose { }
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        askedOnce = true
        viewModel.refreshPermission()
        // Ditolak & sistem tidak lagi menampilkan dialog → hanya bisa lewat Pengaturan.
        permanentlyDenied = result.values.none { it } && activity != null &&
            LOCATION_PERMISSIONS.none { ActivityCompat.shouldShowRequestPermissionRationale(activity, it) }
    }

    val here = (state.location as? LocationState.Fixed)?.point
    val stores = state.visibleStores
    val searchFallback = {
        Intents.openMapsSearch(
            context,
            if (state.filter == StoreFilter.FURNITUR) "toko furnitur terdekat" else "toko bangunan terdekat"
        )
    }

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
                    contentDescription = if (state.sortByRating) "Urutkan berdasarkan jarak" else "Urutkan berdasarkan rating",
                    onClick = {
                        viewModel.toggleSort()
                        Toast.makeText(
                            context,
                            if (!state.sortByRating) "Diurutkan: rating tertinggi" else "Diurutkan: jarak terdekat",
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
            item(key = "location") { LocationCard(state.location, state.address) }

            when (state.location) {
                LocationState.NoPermission -> item(key = "permission") {
                    NoticeCard(
                        title = "Izinkan lokasi untuk toko terdekat",
                        body = "Lokasi dipakai untuk mencari toko bangunan & furnitur di sekitarmu lewat Google " +
                            "Maps, menghitung jarak, dan mengurutkan link beli. Lokasi tidak disimpan. Tanpa izin, " +
                            "kamu tetap bisa mencari toko langsung di Google Maps.",
                        primary = if (permanentlyDenied) "Buka Pengaturan" else "Izinkan lokasi",
                        onPrimary = {
                            if (permanentlyDenied) Intents.openAppSettings(context)
                            else permissionLauncher.launch(LOCATION_PERMISSIONS)
                        },
                        secondary = "Cari di Google Maps",
                        onSecondary = searchFallback,
                        footnote = if (askedOnce && permanentlyDenied)
                            "Izin lokasi ditolak. Aktifkan di Pengaturan › Izin › Lokasi." else null,
                    )
                }
                LocationState.Unavailable -> item(key = "no-fix") {
                    NoticeCard(
                        title = "Lokasi belum didapat",
                        body = "Pastikan Lokasi (GPS) di panel cepat aktif. Di dalam gedung, lokasi bisa butuh " +
                            "waktu lebih lama.",
                        primary = "Cari di Google Maps",
                        onPrimary = searchFallback,
                    )
                }
                else -> Unit
            }

            if (!state.placesConfigured && state.location !is LocationState.NoPermission) {
                item(key = "no-key") {
                    NoticeCard(
                        title = "Pencarian toko belum diaktifkan",
                        body = "Kunci API Google Places belum diatur di build ini (secrets.properties › " +
                            "PLACES_API_KEY). Sementara itu, cari toko langsung di Google Maps.",
                        primary = "Cari di Google Maps",
                        onPrimary = searchFallback,
                    )
                }
            }

            if (here != null && state.placesConfigured) {
                item(key = "map") {
                    StoreMap(
                        here = here,
                        stores = stores.filter { it.distanceM <= PlacesStoreRepository.SEARCH_RADIUS_M },
                        onPinClick = { store ->
                            val idx = stores.indexOf(store)
                            if (idx >= 0) scope.launch { listState.animateScrollToItem(listState.layoutInfo.totalItemsCount - stores.size - 2 + idx) }
                        }
                    )
                }
            }

            item(key = "filters") {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StoreFilter.entries.forEach { f ->
                        AppChip(label = f.label, selected = state.filter == f, onClick = { viewModel.setFilter(f) })
                    }
                }
            }
            if (designItems.isNotEmpty()) {
                item(key = "design") { DesignRow(designItems) }
            }

            when (val list = state.stores) {
                StoreListState.Loading -> item(key = "loading") {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp)
                            .semantics { liveRegion = LiveRegionMode.Polite },
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(Modifier.size(20.dp), color = ForestInk, strokeWidth = 2.dp)
                        Text("Mencari toko terdekat…", style = AppText.BodyS, color = TextSecondaryDs)
                    }
                }
                is StoreListState.Failed -> item(key = "error") {
                    NoticeCard(
                        title = "Toko belum bisa dimuat",
                        body = list.message,
                        primary = "Coba lagi",
                        onPrimary = viewModel::retry,
                        secondary = "Cari di Google Maps",
                        onSecondary = searchFallback,
                    )
                }
                is StoreListState.Loaded -> if (stores.isEmpty()) {
                    item(key = "empty") {
                        Text(
                            "Belum ada toko untuk kategori ini dalam radius $SEARCH_RADIUS_KM km.",
                            style = AppText.BodyS, color = TextSecondaryDs,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    }
                }
                StoreListState.Idle -> Unit
            }

            items(stores, key = { it.id }) { store ->
                StoreCard(
                    store = store.name,
                    meta = storeMeta(store),
                    rating = store.rating?.let { r ->
                        String.format(idLocale, "%.1f", r) + (store.ratingCount?.let { " ($it)" } ?: "")
                    } ?: "–",
                    onRoute = {
                        Intents.openRoute(context, store.location.latitude, store.location.longitude, store.id)
                    },
                    onCall = {
                        val phone = store.phone
                        if (phone != null) Intents.dial(context, phone)
                        else Toast.makeText(context, "Nomor telepon toko tidak tersedia", Toast.LENGTH_SHORT).show()
                    },
                    onBuyOnline = {
                        val url = store.websiteUrl
                        if (url != null) Intents.openInCustomTab(context, url)
                        else Toast.makeText(context, "Situs toko tidak tersedia", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    extraContent = store.address?.let { address ->
                        {
                            Text(
                                address, style = AppText.Caption, color = TextSecondaryDs,
                                maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                )
            }

            if (stores.isNotEmpty()) {
                item(key = "attribution") {
                    // Atribusi wajib untuk data Places yang tampil tanpa peta Google.
                    Text(
                        "Data toko: Google Maps",
                        style = AppText.Caption,
                        color = TextSecondaryDs,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            item(key = "bottom") { Box(Modifier.navigationBarsPadding()) }
        }
    }
}

/** "1,2 km • Buka hingga 21.00" — jam buka hanya bila Places mengirimnya. */
private fun storeMeta(store: NearbyStore): String {
    val distance = if (store.distanceM < 1000) "${store.distanceM.toInt()} m"
    else String.format(idLocale, "%.1f km", store.distanceM / 1000)
    val now = System.currentTimeMillis()
    val offset = store.utcOffsetMinutes ?: (TimeZone.getDefault().getOffset(now) / 60_000)
    val (day, minute) = StoreHoursMath.localDayMinute(now, offset)
    val hours = StoreHoursMath.label(StoreHoursMath.status(store.openingPeriods, day, minute))
    return listOfNotNull(distance, hours).joinToString(" • ")
}

/** Label pin: nama jaringan (IKEA, Mitra10, …) atau kata pertama nama toko. */
private fun NearbyStore.shortName(): String =
    chain?.displayName ?: name.split(" ").take(2).joinToString(" ").take(14)

@Composable
private fun LocationCard(location: LocationState, address: String?) {
    val (text, live) = when (location) {
        LocationState.NoPermission -> "Izin lokasi belum diberikan" to false
        LocationState.Searching -> "Mencari lokasimu…" to false
        LocationState.Unavailable -> "Lokasi belum tersedia" to false
        is LocationState.Fixed -> (address ?: String.format(
            idLocale, "%.5f, %.5f", location.point.latitude, location.point.longitude
        )) to true
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Surface)
            .padding(12.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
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
            Text(text, style = AppText.LabelM, color = TextPrimaryDs, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (live) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Success.copy(alpha = 0.12f))
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(Success))
                Text("Live", style = AppText.Caption, color = Sage800)
            }
        }
    }
}

/** Kartu pemberitahuan (izin, lokasi, API key, error) dengan maksimal dua aksi ≥ 48dp. */
@Composable
private fun NoticeCard(
    title: String,
    body: String,
    primary: String,
    onPrimary: () -> Unit,
    secondary: String? = null,
    onSecondary: () -> Unit = {},
    footnote: String? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(title, style = AppText.TitleS, color = TextPrimaryDs)
        Text(body, style = AppText.BodyS, color = TextSecondaryDs)
        footnote?.let { Text(it, style = AppText.Caption, color = Sage800) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PrimaryButton(
                label = primary, onClick = onPrimary, style = PillButtonStyle.Primary,
                modifier = Modifier.weight(1f)
            )
            if (secondary != null) {
                PrimaryButton(
                    label = secondary, onClick = onSecondary, style = PillButtonStyle.Secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Peta ilustrasi (Figma "Map", 328×196) dengan pin toko pada posisi NYATA relatif terhadap
 * pengguna: lingkaran putus-putus = radius pencarian.
 */
@Composable
private fun StoreMap(here: GeoPoint, stores: List<NearbyStore>, onPinClick: (NearbyStore) -> Unit) {
    val radiusM = PlacesStoreRepository.SEARCH_RADIUS_M
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(328f / 196f)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFFE8F0ED))
            .semantics { contentDescription = "Peta ${stores.size} toko dalam radius $SEARCH_RADIUS_KM km" }
    ) {
        val forest = Forest
        val ring = Sage600
        Canvas(Modifier.fillMaxSize()) { drawIllustratedMap(forest, ring) }

        // Posisi pin: pusat peta (164, 98) = pengguna; radius 85 satuan peta = radius pencarian.
        val positions = stores.map { store ->
            val (east, north) = GeoMath.offsetMeters(here, store.location)
            ((164f + (east / radiusM * 85).toFloat()) / 328f) to ((98f - (north / radiusM * 85).toFloat()) / 196f)
        }
        Layout(
            modifier = Modifier.fillMaxSize(),
            content = { stores.forEach { StorePin(it, onClick = { onPinClick(it) }) } }
        ) { measurables, constraints ->
            val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
            layout(constraints.maxWidth, constraints.maxHeight) {
                placeables.forEachIndexed { i, p ->
                    val (nx, ny) = positions[i]
                    val x = (nx * constraints.maxWidth - p.width / 2).toInt()
                        .coerceIn(0, (constraints.maxWidth - p.width).coerceAtLeast(0))
                    val y = (ny * constraints.maxHeight - p.height / 2).toInt()
                        .coerceIn(0, (constraints.maxHeight - p.height).coerceAtLeast(0))
                    p.place(x, y)
                }
            }
        }

        Text(
            "Radius $SEARCH_RADIUS_KM km • ilustrasi",
            style = AppText.Caption,
            color = LightPalette.sage800,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 12.dp, y = (-12).dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.9f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

private fun DrawScope.drawIllustratedMap(forest: Color, ring: Color) {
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
    drawCircle(forest.copy(alpha = 0.05f), radius = 85 * s, center = center)
    drawCircle(
        ring.copy(alpha = 0.8f), radius = 85 * s, center = center,
        style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
    )
    drawCircle(Color.White, radius = 9 * s, center = center)
    drawCircle(forest, radius = 6.5f * s, center = center)
}

@Composable
private fun StorePin(store: NearbyStore, onClick: () -> Unit) {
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
        // Peta ilustrasi tetap terang di tema gelap → teks pin memakai warna palet terang.
        Text(store.shortName(), style = AppText.Caption, color = LightPalette.textPrimary, maxLines = 1)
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
