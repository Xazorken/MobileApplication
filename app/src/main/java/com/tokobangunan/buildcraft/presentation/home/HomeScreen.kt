package com.tokobangunan.buildcraft.presentation.home

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokobangunan.buildcraft.data.model.Category
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.presentation.catalog.CatalogViewModel
import java.text.NumberFormat
import java.util.Locale

/**
 * Tampilan Home/Beranda BuildAR dengan struktur visual sesuai mock-up:
 * 1. Header gelap (Logo BuildAR, Avatar Profil, Keranjang, Search Bar, & Hero Banner Simulasi AR)
 * 2. Curved White Body (Grid 6 Kategori Material Bangunan & Carousel Rekomendasi Proyek)
 */
@Composable
fun HomeScreen(
    catalogViewModel: CatalogViewModel,
    cartItemCount: Int,
    onOpenAR: (Product?) -> Unit,
    onOpenEstimator: (Product?) -> Unit,
    onOpenScanner: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenAccount: () -> Unit,
    onSearchSubmit: (String) -> Unit,
    onCategorySelected: (Category?) -> Unit
) {
    val products by catalogViewModel.products.collectAsState()
    var searchInput by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    // Palet warna sesuai mockup
    val darkHeaderBg = Color(0xFF1E222B)
    val cardBannerBg = Color(0xFF262C38)
    val accentOrange = Color(0xFFFA5A2A)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(darkHeaderBg),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // === HEADER GELAP (DARK SECTION) ===
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // Top Bar: Logo BuildAR & Avatar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Logo & App Name
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Badge Icon Karakter / Konstruksi
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF2A313E))
                                .border(1.dp, Color(0xFF404A5C), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            BuildARLogoBadge(modifier = Modifier.size(24.dp))
                        }

                        // Teks Brand: "BuildAR"
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                                    append("Build")
                                }
                                withStyle(SpanStyle(color = accentOrange, fontWeight = FontWeight.Bold)) {
                                    append("AR")
                                }
                            },
                            fontSize = 22.sp,
                            letterSpacing = 0.5.sp
                        )
                    }

                    // Aksi Kanan: Cart Badge & Profil
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Tombol Keranjang Belanja
                        IconButton(onClick = onOpenCart) {
                            if (cartItemCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(containerColor = accentOrange) {
                                            Text(
                                                text = cartItemCount.toString(),
                                                color = Color.White,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ShoppingCart,
                                        contentDescription = "Keranjang Belanja",
                                        tint = Color.White
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = "Keranjang Belanja",
                                    tint = Color(0xFFCBD5E1)
                                )
                            }
                        }

                        // Avatar Profil Akun
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2A313E))
                                .border(1.dp, Color(0xFF64748B), CircleShape)
                                .clickable { onOpenAccount() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profil Akun",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Welcome Greeting
                Text(
                    text = "Selamat Datang di BuildAR!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Search Bar Rounded Putih
                OutlinedTextField(
                    value = searchInput,
                    onValueChange = { searchInput = it },
                    placeholder = {
                        Text(
                            text = "Cari Keramik, Cat, Alat...",
                            color = Color(0xFF94A3B8),
                            fontSize = 14.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Cari",
                            tint = Color(0xFF64748B)
                        )
                    },
                    trailingIcon = {
                        if (searchInput.isNotBlank()) {
                            IconButton(onClick = { searchInput = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Hapus",
                                    tint = Color(0xFF64748B)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                            onSearchSubmit(searchInput)
                        }
                    ),
                    shape = RoundedCornerShape(30.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedTextColor = Color(0xFF0F172A),
                        unfocusedTextColor = Color(0xFF0F172A),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(30.dp))
                )

                Spacer(modifier = Modifier.height(16.dp))

                // === HERO PROMO CARD: SIMULASI AR ===
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = cardBannerBg),
                    border = BorderStroke(1.dp, Color(0xFF38414E))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Teks & CTA Kiri
                        Column(
                            modifier = Modifier.weight(1.3f)
                        ) {
                            Text(
                                text = "Simulasi AR: Coba Warna Cat & Motif Keramik!",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 19.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = { onOpenAR(null) },
                                shape = RoundedCornerShape(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = accentOrange),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                            ) {
                                Text(
                                    text = "Mulai Simulasi",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        // Ilustrasi Grafis AR Phone Kanan
                        ARPhoneIllustration(
                            modifier = Modifier
                                .size(width = 110.dp, height = 80.dp)
                                .weight(0.9f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // === BODY SECTION BERLATAR PUTIH (CURVED WHITE SURFACE) ===
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                ) {
                    // === GRID 6 KATEGORI MATERIAL ===
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        CategoryGridItem(
                            title = "Keramik Lantai",
                            onClick = { onCategorySelected(Category.KERAMIK_LANTAI) }
                        ) {
                            FloorTilesIcon(modifier = Modifier.size(46.dp))
                        }

                        CategoryGridItem(
                            title = "Cat Dinding",
                            onClick = { onCategorySelected(Category.CAT_INTERIOR) }
                        ) {
                            PaintBucketIcon(modifier = Modifier.size(46.dp))
                        }

                        CategoryGridItem(
                            title = "Kamar Mandi",
                            onClick = { onCategorySelected(Category.KERAMIK_DINDING) }
                        ) {
                            BathtubIcon(modifier = Modifier.size(46.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        CategoryGridItem(
                            title = "Atap & Baja\nRingan",
                            onClick = { onCategorySelected(null) }
                        ) {
                            RoofTrussIcon(modifier = Modifier.size(46.dp))
                        }

                        CategoryGridItem(
                            title = "Alat Pertukangan",
                            onClick = { onCategorySelected(Category.SEMEN_GROUT) }
                        ) {
                            HandymanToolsIcon(modifier = Modifier.size(46.dp))
                        }

                        CategoryGridItem(
                            title = "Promo Spesial",
                            onClick = { onCategorySelected(null) }
                        ) {
                            SpecialPromoTagIcon(modifier = Modifier.size(46.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(26.dp))

                    // === REKOMENDASI UNTUK PROYEK ANDA ===
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Rekomendasi untuk Proyek Anda",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )

                        Text(
                            text = "Lihat Semua",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = accentOrange,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { onCategorySelected(null) }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Horizontal Scroll Card Produk Rekomendasi
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Card 1: Keramik Granit 60x60
                        val granitProduct = products.firstOrNull { it.id == "KRM-001" }
                        ProductRecommendationCard(
                            title = "Keramik Granit 60x60",
                            price = "IDR 185.000/m²",
                            type = "granit",
                            onClick = { onOpenAR(granitProduct) }
                        )

                        // Card 2: Cat Dulux EasyClean
                        val duluxProduct = products.firstOrNull { it.id == "CAT-001" }
                        ProductRecommendationCard(
                            title = "Cat Dulux EasyClean",
                            price = "IDR 350.000/Galon",
                            type = "cat_dulux",
                            onClick = { onOpenAR(duluxProduct) }
                        )

                        // Card 3: Roman Granit dCastello Bianco
                        val romanProduct = products.firstOrNull { it.id == "KRM-002" }
                        ProductRecommendationCard(
                            title = "Milan Travertine 40x40",
                            price = "IDR 98.000/Dus",
                            type = "travertine",
                            onClick = { onOpenAR(romanProduct) }
                        )

                        // Card 4: Cat Dulux Weathershield Eksterior
                        val weathershieldProduct = products.firstOrNull { it.id == "CAT-003" }
                        ProductRecommendationCard(
                            title = "Dulux Weathershield",
                            price = "IDR 380.000/Pail",
                            type = "cat_hijau",
                            onClick = { onOpenAR(weathershieldProduct) }
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // === FITUR CEPAT / SMART TOOLS CARDS ===
                    Text(
                        text = "Fitur Cerdas BuildAR",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Quick Card: Smart Estimator
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onOpenEstimator(null) },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFE0F2FE)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Calculate,
                                        contentDescription = "Estimator",
                                        tint = Color(0xFF0284C7)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Smart Estimator",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    text = "Hitung dus keramik & cat",
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }

                        // Quick Card: Barcode Scanner
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onOpenScanner() },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFFEF3C7)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.QrCodeScanner,
                                        contentDescription = "Scanner",
                                        tint = Color(0xFFD97706)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Scan Barcode/OCR",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    text = "Pindai label kemasan",
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// KOMPONEN VISUAL: KATEGORI & PRODUK
// ==========================================

@Composable
fun CategoryGridItem(
    title: String,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(96.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(vertical = 6.dp)
    ) {
        Box(
            modifier = Modifier.size(54.dp),
            contentAlignment = Alignment.Center
        ) {
            iconContent()
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF1E293B),
            textAlign = TextAlign.Center,
            lineHeight = 14.sp,
            maxLines = 2
        )
    }
}

@Composable
fun ProductRecommendationCard(
    title: String,
    price: String,
    type: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            // Gambar Produk dengan Badge "AR"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                // Ilustrasi Material Texture
                when (type) {
                    "granit" -> GranitTileTextureCanvas(modifier = Modifier.fillMaxSize())
                    "cat_dulux" -> PaintCanIllustrationCanvas(modifier = Modifier.fillMaxSize(), primaryColor = Color(0xFF1D4ED8))
                    "cat_hijau" -> PaintCanIllustrationCanvas(modifier = Modifier.fillMaxSize(), primaryColor = Color(0xFF15803D))
                    else -> TravertineTileTextureCanvas(modifier = Modifier.fillMaxSize())
                }

                // Badge Hitam Lingkaran "AR" di pojok kanan bawah
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 4.dp, end = 4.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0F172A)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "AR",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Nama Produk
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Harga Produk
            Text(
                text = price,
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF64748B),
                maxLines = 1
            )
        }
    }
}

// ==========================================
// VECTOR & CANVAS ARTWORKS
// ==========================================

/**
 * Badge Karakter Pekerja / Tukang Bangunan BuildAR
 */
@Composable
fun BuildARLogoBadge(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        // Helm proyek oranye
        drawArc(
            color = Color(0xFFFA5A2A),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            size = Size(size.width * 0.7f, size.height * 0.5f),
            topLeft = Offset(size.width * 0.15f, size.height * 0.15f)
        )
        // Badan / Baju putih
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(size.width * 0.2f, size.height * 0.5f),
            size = Size(size.width * 0.6f, size.height * 0.4f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}

/**
 * Banner Ilustrasi Smartphone AR Preview
 */
@Composable
fun ARPhoneIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Background mini room
        drawRoundRect(
            color = Color(0xFF1B202B),
            topLeft = Offset(w * 0.15f, h * 0.1f),
            size = Size(w * 0.8f, h * 0.85f),
            cornerRadius = CornerRadius(12f, 12f)
        )

        // Dinding berpetak / swatch cat
        drawRect(
            color = Color(0xFF0284C7),
            topLeft = Offset(w * 0.55f, h * 0.2f),
            size = Size(w * 0.15f, h * 0.25f)
        )
        drawRect(
            color = Color(0xFFF59E0B),
            topLeft = Offset(w * 0.73f, h * 0.2f),
            size = Size(w * 0.15f, h * 0.25f)
        )

        // Hand holding phone
        drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(w * 0.25f, h * 0.15f),
            size = Size(w * 0.35f, h * 0.75f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawRoundRect(
            color = Color(0xFF38BDF8),
            topLeft = Offset(w * 0.28f, h * 0.22f),
            size = Size(w * 0.29f, h * 0.6f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Crosshair AR di layar HP
        drawLine(
            color = Color.White,
            start = Offset(w * 0.425f, h * 0.45f),
            end = Offset(w * 0.425f, h * 0.55f),
            strokeWidth = 2f
        )
        drawLine(
            color = Color.White,
            start = Offset(w * 0.37f, h * 0.5f),
            end = Offset(w * 0.48f, h * 0.5f),
            strokeWidth = 2f
        )
    }
}

/**
 * Ikon Kategori 1: Keramik Lantai
 */
@Composable
fun FloorTilesIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Tile 1 (Atas Isometrik)
        val path1 = Path().apply {
            moveTo(w * 0.5f, h * 0.15f)
            lineTo(w * 0.85f, h * 0.32f)
            lineTo(w * 0.5f, h * 0.5f)
            lineTo(w * 0.15f, h * 0.32f)
            close()
        }
        drawPath(path1, color = Color(0xFFE2E8F0))
        drawPath(path1, color = Color(0xFF94A3B8), style = Stroke(width = 2f))

        // Tile 2 (Tumpukan Bawah)
        val path2 = Path().apply {
            moveTo(w * 0.15f, h * 0.52f)
            lineTo(w * 0.5f, h * 0.7f)
            lineTo(w * 0.85f, h * 0.52f)
            lineTo(w * 0.85f, h * 0.62f)
            lineTo(w * 0.5f, h * 0.82f)
            lineTo(w * 0.15f, h * 0.62f)
            close()
        }
        drawPath(path2, color = Color(0xFFCBD5E1))
        drawPath(path2, color = Color(0xFF64748B), style = Stroke(width = 1.5f))

        // Garis Nat Keramik
        drawLine(
            color = Color(0xFF64748B),
            start = Offset(w * 0.5f, h * 0.15f),
            end = Offset(w * 0.5f, h * 0.5f),
            strokeWidth = 1.5f
        )
        drawLine(
            color = Color(0xFF64748B),
            start = Offset(w * 0.15f, h * 0.32f),
            end = Offset(w * 0.85f, h * 0.32f),
            strokeWidth = 1.5f
        )
    }
}

/**
 * Ikon Kategori 2: Cat Dinding (Kaleng Cat)
 */
@Composable
fun PaintBucketIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Badan Kaleng Cat
        drawRoundRect(
            color = Color(0xFF1E3A8A),
            topLeft = Offset(w * 0.2f, h * 0.25f),
            size = Size(w * 0.6f, h * 0.6f),
            cornerRadius = CornerRadius(6f, 6f)
        )

        // Label Putih di tengah
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.22f, h * 0.4f),
            size = Size(w * 0.56f, h * 0.3f),
            cornerRadius = CornerRadius(2f, 2f)
        )

        // Tutup Kaleng
        drawRoundRect(
            color = Color(0xFF93C5FD),
            topLeft = Offset(w * 0.16f, h * 0.18f),
            size = Size(w * 0.68f, h * 0.1f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Handle Logam Melengkung
        drawArc(
            color = Color(0xFF64748B),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.15f, h * 0.05f),
            size = Size(w * 0.7f, h * 0.4f),
            style = Stroke(width = 2.5f)
        )
    }
}

/**
 * Ikon Kategori 3: Kamar Mandi (Bathtub)
 */
@Composable
fun BathtubIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Bak Mandi
        val tubPath = Path().apply {
            moveTo(w * 0.15f, h * 0.45f)
            lineTo(w * 0.85f, h * 0.45f)
            cubicTo(w * 0.85f, h * 0.8f, w * 0.75f, h * 0.85f, w * 0.5f, h * 0.85f)
            cubicTo(w * 0.25f, h * 0.85f, w * 0.15f, h * 0.8f, w * 0.15f, h * 0.45f)
            close()
        }
        drawPath(tubPath, color = Color(0xFF0284C7))
        drawPath(tubPath, color = Color(0xFF0369A1), style = Stroke(width = 2f))

        // Pipa Shower Melengkung
        val pipePath = Path().apply {
            moveTo(w * 0.25f, h * 0.45f)
            lineTo(w * 0.25f, h * 0.2f)
            cubicTo(w * 0.25f, h * 0.12f, w * 0.4f, h * 0.12f, w * 0.4f, h * 0.22f)
        }
        drawPath(pipePath, color = Color(0xFF94A3B8), style = Stroke(width = 3f))

        // Kepala Shower
        drawCircle(
            color = Color(0xFF64748B),
            radius = 5f,
            center = Offset(w * 0.4f, h * 0.23f)
        )
    }
}

/**
 * Ikon Kategori 4: Atap & Baja Ringan
 */
@Composable
fun RoofTrussIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Segitiga Atap Biru
        val roofPath = Path().apply {
            moveTo(w * 0.5f, h * 0.15f)
            lineTo(w * 0.88f, h * 0.55f)
            lineTo(w * 0.12f, h * 0.55f)
            close()
        }
        drawPath(roofPath, color = Color(0xFF1D4ED8))
        drawPath(roofPath, color = Color(0xFF1E3A8A), style = Stroke(width = 2f))

        // Kuda-kuda Baja Ringan (Garis Struktur)
        drawLine(
            color = Color(0xFF94A3B8),
            start = Offset(w * 0.25f, h * 0.55f),
            end = Offset(w * 0.25f, h * 0.85f),
            strokeWidth = 3f
        )
        drawLine(
            color = Color(0xFF94A3B8),
            start = Offset(w * 0.75f, h * 0.55f),
            end = Offset(w * 0.75f, h * 0.85f),
            strokeWidth = 3f
        )
        drawLine(
            color = Color(0xFF94A3B8),
            start = Offset(w * 0.25f, h * 0.85f),
            end = Offset(w * 0.75f, h * 0.55f),
            strokeWidth = 2f
        )
    }
}

/**
 * Ikon Kategori 5: Alat Pertukangan (Palu Silang)
 */
@Composable
fun HandymanToolsIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Gagang Kayu Palu 1
        drawLine(
            color = Color(0xFFB45309),
            start = Offset(w * 0.2f, h * 0.8f),
            end = Offset(w * 0.75f, h * 0.25f),
            strokeWidth = 4f
        )
        // Kepala Besi Palu 1
        drawLine(
            color = Color(0xFF475569),
            start = Offset(w * 0.65f, h * 0.15f),
            end = Offset(w * 0.85f, h * 0.35f),
            strokeWidth = 9f
        )

        // Gagang Kayu Palu 2 (Silang)
        drawLine(
            color = Color(0xFFB45309),
            start = Offset(w * 0.8f, h * 0.8f),
            end = Offset(w * 0.25f, h * 0.25f),
            strokeWidth = 4f
        )
        // Kepala Besi Palu 2
        drawLine(
            color = Color(0xFF475569),
            start = Offset(w * 0.15f, h * 0.35f),
            end = Offset(w * 0.35f, h * 0.15f),
            strokeWidth = 9f
        )
    }
}

/**
 * Ikon Kategori 6: Promo Spesial (Tag Diskon Oranye)
 */
@Composable
fun SpecialPromoTagIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Tag Diskon Oranye Miring
        val tagPath = Path().apply {
            moveTo(w * 0.25f, h * 0.2f)
            lineTo(w * 0.65f, h * 0.2f)
            lineTo(w * 0.85f, h * 0.5f)
            lineTo(w * 0.45f, h * 0.85f)
            lineTo(w * 0.15f, h * 0.5f)
            close()
        }
        drawPath(tagPath, color = Color(0xFFFA5A2A))
        drawPath(tagPath, color = Color(0xFFC2410C), style = Stroke(width = 1.5f))

        // Lubang Tag Putih
        drawCircle(
            color = Color.White,
            radius = 4f,
            center = Offset(w * 0.32f, h * 0.35f)
        )

        // Garis dekoratif diskon %
        drawLine(
            color = Color.White,
            start = Offset(w * 0.45f, h * 0.65f),
            end = Offset(w * 0.65f, h * 0.4f),
            strokeWidth = 2.5f
        )
    }
}

/**
 * Tekstur Keramik Granit Abu-abu 60x60
 */
@Composable
fun GranitTileTextureCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        // Latar marmer granit abu-abu lembut
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1), Color(0xFF94A3B8))
            )
        )
        // Serat urat marmer halus
        val veinPath = Path().apply {
            moveTo(0f, size.height * 0.3f)
            cubicTo(size.width * 0.4f, size.height * 0.25f, size.width * 0.6f, size.height * 0.7f, size.width, size.height * 0.6f)
        }
        drawPath(veinPath, color = Color(0x5564748B), style = Stroke(width = 2f))
    }
}

/**
 * Tekstur Travertine Krem 40x40
 */
@Composable
fun TravertineTileTextureCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFDE68A), Color(0xFFF3E8FF), Color(0xFFFEF3C7))
            )
        )
        // Pori-pori batu travertine halus
        drawCircle(Color(0x33B45309), radius = 3f, center = Offset(size.width * 0.3f, size.height * 0.4f))
        drawCircle(Color(0x33B45309), radius = 4f, center = Offset(size.width * 0.7f, size.height * 0.6f))
        drawCircle(Color(0x33B45309), radius = 2.5f, center = Offset(size.width * 0.5f, size.height * 0.8f))
    }
}

/**
 * Ilustrasi Kaleng Cat Dulux / Nippon
 */
@Composable
fun PaintCanIllustrationCanvas(modifier: Modifier = Modifier, primaryColor: Color) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Background netral
        drawRect(Color(0xFFF1F5F9))

        // Silinder Kaleng Cat
        drawRoundRect(
            color = primaryColor,
            topLeft = Offset(w * 0.2f, h * 0.2f),
            size = Size(w * 0.6f, h * 0.65f),
            cornerRadius = CornerRadius(8f, 8f)
        )

        // Garis putih kaleng
        drawRect(
            color = Color.White,
            topLeft = Offset(w * 0.2f, h * 0.42f),
            size = Size(w * 0.6f, h * 0.25f)
        )

        // Tutup Kaleng
        drawRoundRect(
            color = Color(0xFF94A3B8),
            topLeft = Offset(w * 0.16f, h * 0.14f),
            size = Size(w * 0.68f, h * 0.1f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}
