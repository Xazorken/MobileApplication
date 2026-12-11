package com.tokobangunan.buildcraft.presentation.catalog

import com.tokobangunan.buildcraft.presentation.theme.TextOnDark
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.Border
import com.tokobangunan.buildcraft.presentation.theme.Surface as SurfaceColor
import com.tokobangunan.buildcraft.presentation.theme.Canvas
import com.tokobangunan.buildcraft.presentation.theme.Success
import com.tokobangunan.buildcraft.presentation.theme.Sage800
import com.tokobangunan.buildcraft.presentation.theme.ForestInk
import com.tokobangunan.buildcraft.presentation.theme.Forest
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.material.icons.outlined.ShoppingBag
import com.tokobangunan.buildcraft.presentation.stores.PurchaseLinksSheet
import com.tokobangunan.buildcraft.domain.store.StoreKind
import com.tokobangunan.buildcraft.domain.store.PurchaseLinkBuilder
import com.tokobangunan.buildcraft.domain.store.NearbyStore
import com.tokobangunan.buildcraft.presentation.components.priceLabel
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokobangunan.buildcraft.data.model.Category
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.RoomType
import java.text.NumberFormat
import java.util.Locale

/**
 * Layar Katalog Produk & Material Bangunan.
 * Disesuaikan harmonis dengan tema Beranda (Home):
 * 1. Dark Header (Search bar, kategori chips, filter ruangan)
 * 2. Curved White Body dengan kartu produk berbadge "AR" dan kalkulator estimasi.
 */
@Composable
fun CatalogScreen(
    viewModel: CatalogViewModel,
    onOpenAR: (Product) -> Unit,
    onOpenEstimator: (Product) -> Unit,
    onBack: () -> Unit,
    /** Fase 6: link beli diurutkan dari toko terdekat (hasil Places terakhir). */
    nearbyStores: List<NearbyStore> = emptyList(),
    onNeedStores: (StoreKind) -> Unit = {},
    onOpenStores: () -> Unit = {},
) {
    var buyProduct by remember { mutableStateOf<Product?>(null) }
    buyProduct?.let { product ->
        PurchaseLinksSheet(
            productName = product.name,
            links = PurchaseLinkBuilder.rank(PurchaseLinkBuilder.forProduct(product), nearbyStores),
            hasNearbyData = nearbyStores.any { it.chain != null },
            onOpenStores = onOpenStores,
            onDismiss = { buyProduct = null },
        )
    }
    val products by viewModel.products.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedRoom by viewModel.selectedRoom.collectAsState()

    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    val darkHeaderBg = Canvas
    val accentOrange = Forest

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(darkHeaderBg)
            // Edge-to-edge (targetSdk 37): area status bar tetap gelap & daftar tidak menggulir di baliknya.
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            bottom = 110.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        )
    ) {
        // === HEADER GELAP (DARK SECTION) ===
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                // Judul & Counter Produk dengan Tombol Kembali
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Kembali ke Beranda",
                                tint = TextPrimaryDs
                            )
                        }

                        Column {
                            Text(
                                text = "Katalog Material",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDs
                            )
                            Text(
                                text = "${products.size} pilihan material & perabotan",
                                fontSize = 12.sp,
                                color = TextSecondaryDs
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(accentOrange.copy(alpha = 0.2f))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Siap AR",
                            color = ForestInk,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Search Bar Rounded Putih (Sama seperti Homepage)
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                    placeholder = {
                        Text(
                            text = "Cari keramik, cat tembok, semen...",
                            color = TextSecondaryDs,
                            fontSize = 14.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Cari",
                            tint = TextSecondaryDs
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Hapus",
                                    tint = TextSecondaryDs
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(30.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = SurfaceColor,
                        unfocusedContainerColor = SurfaceColor,
                        focusedTextColor = TextPrimaryDs,
                        unfocusedTextColor = TextPrimaryDs,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(30.dp))
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Horizontal Filter Chips: Kategori Material
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { viewModel.onCategorySelected(null) },
                        label = { Text("Semua", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accentOrange,
                            selectedLabelColor = TextOnDark,
                            containerColor = SurfaceColor,
                            labelColor = TextPrimaryDs
                        ),
                        border = BorderStroke(1.dp, if (selectedCategory == null) accentOrange else Border)
                    )

                    Category.entries.forEach { cat ->
                        val isSelected = selectedCategory == cat
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.onCategorySelected(if (isSelected) null else cat) },
                            label = { Text(cat.displayName, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accentOrange,
                                selectedLabelColor = TextOnDark,
                                containerColor = SurfaceColor,
                                labelColor = TextPrimaryDs
                            ),
                            border = BorderStroke(1.dp, if (isSelected) accentOrange else Border)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Horizontal Filter Chips: Tipe Ruangan
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RoomType.entries.forEach { room ->
                        val isSelected = selectedRoom == room
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.onRoomSelected(room) },
                            label = { Text(room.displayName, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Forest,
                                selectedLabelColor = TextOnDark,
                                containerColor = SurfaceColor,
                                labelColor = TextSecondaryDs
                            ),
                            border = BorderStroke(1.dp, if (isSelected) Forest else Border)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        // === BODY SECTION BERLATAR PUTIH (CURVED WHITE SURFACE) ===
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceColor,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                ) {
                    if (products.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Tidak ada produk yang cocok dengan pencarian / filter ini.",
                                color = TextSecondaryDs,
                                fontSize = 13.sp
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            products.forEach { product ->
                                ProductCatalogCard(
                                    product = product,
                                    formattedPrice = if (product.hasVerifiedPrice) currencyFormatter.format(product.price) else product.priceLabel(),
                                    onOpenAR = { onOpenAR(product) },
                                    onOpenEstimator = { onOpenEstimator(product) },
                                    onBuy = {
                                        buyProduct = product
                                        onNeedStores(StoreKind.BAHAN)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Kartu Produk Katalog harmonis dengan desain Beranda.
 */
@Composable
fun ProductCatalogCard(
    product: Product,
    formattedPrice: String,
    onOpenAR: () -> Unit,
    onOpenEstimator: () -> Unit,
    onBuy: () -> Unit = {},
) {
    val swatchColor = try {
        Color(android.graphics.Color.parseColor(product.colorHex))
    } catch (_: Exception) {
        Border
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = BorderStroke(1.dp, Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Swatch Warna / Tekstur dengan Badge "AR"
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(swatchColor)
                        .border(1.dp, Border, RoundedCornerShape(12.dp))
                ) {
                    // Badge hitam melingkar "AR" di pojok kanan bawah swatch
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 3.dp, end = 3.dp)
                            .clip(CircleShape)
                            .background(Forest),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "AR",
                            color = TextOnDark,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Detail Produk
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDs,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${product.brand} • ${product.category.displayName}",
                        fontSize = 11.sp,
                        color = TextSecondaryDs
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$formattedPrice / ${product.unitLabel}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = ForestInk
                    )
                }

                // Badge Stok
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Success.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (product.stock > 0) "Stok: ${product.stock}" else "Stok: cek di toko",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Success
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Deskripsi Singkat
            Text(
                text = product.description,
                fontSize = 11.sp,
                color = TextSecondaryDs,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 15.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Tombol Aksi: Lihat di AR & Estimator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenAR,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Forest),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1.2f)
                ) {
                    Icon(
                        imageVector = Icons.Default.ViewInAr,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = TextOnDark
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Lihat di AR",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextOnDark
                    )
                }

                OutlinedButton(
                    onClick = onOpenEstimator,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Sage800),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Calculate,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Sage800
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Hitung",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Sage800
                    )
                }

                // Fase 6: link pembelian (produk resmi + toko terdekat)
                OutlinedButton(
                    onClick = onBuy,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ForestInk),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(0.9f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ShoppingBag,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = ForestInk
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Beli",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ForestInk
                    )
                }
            }
        }
    }
}
