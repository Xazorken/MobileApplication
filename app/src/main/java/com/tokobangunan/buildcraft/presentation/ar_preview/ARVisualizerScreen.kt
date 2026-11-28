package com.tokobangunan.buildcraft.presentation.ar_preview

import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.RoomType
import com.tokobangunan.buildcraft.data.model.SurfaceType
import com.tokobangunan.buildcraft.domain.ar.ARSurfaceVisualizer
import com.tokobangunan.buildcraft.presentation.theme.AmberPrimary
import com.tokobangunan.buildcraft.presentation.theme.NavyBackground
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ARVisualizerScreen(
    viewModel: ARVisualizerViewModel,
    onTransferToEstimator: (Product, Double, Double) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    var selectedBottomTab by remember { mutableIntStateOf(1) } // 0: Material Cat/Keramik, 1: Rekomendasi Perabotan IKEA
    var showRoomSelectorDialog by remember { mutableStateOf(false) }
    var isBottomCardExpanded by remember { mutableStateOf(true) }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. CameraX Live View
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }

                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview)
                    } catch (_: Exception) {
                        // Fallback jika kamera perangkat tidak tersedia dalam emulator
                    }
                }, ContextCompat.getMainExecutor(ctx))

                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        // 2. Custom AR Hardware-Accelerated Canvas Overlay (Warna Cat, Grid Keramik, Proyeksi 3D Perabotan IKEA & Virtual Ruler)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val normX = offset.x / size.width
                        val normY = offset.y / size.height
                        viewModel.onScreenTapped(normX, normY)
                    }
                }
        ) {
            ARSurfaceVisualizer.renderAROverlay(this, state)
        }

        // 3. Floating Top Bar: Frosted Glassmorphism AI Room Detection
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, Color(0x38FFFFFF)), // Luminous frosted glass border
                colors = CardDefaults.cardColors(containerColor = Color(0xD90F172A)), // Frosted semi-transparent dark navy
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Chip AI Deteksi Ruangan
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF0F766E).copy(alpha = 0.85f))
                                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(8.dp))
                                .clickable { showRoomSelectorDialog = !showRoomSelectorDialog }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AmberPrimary, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Ruangan: ${state.detectedRoom.displayName}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        // Surface Switcher (Lantai / Dinding) & Simulation Toggle
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    val next = if (state.surfaceType == SurfaceType.LANTAI) SurfaceType.DINDING else SurfaceType.LANTAI
                                    viewModel.toggleSurfaceType(next)
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = if (state.surfaceType == SurfaceType.LANTAI) Icons.Default.GridOn else Icons.Default.FormatPaint,
                                    contentDescription = "Ganti Surface",
                                    tint = AmberPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Switch(
                                checked = state.isSimulationActive,
                                onCheckedChange = { viewModel.setSimulationActive(it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = AmberPrimary)
                            )
                        }
                    }

                    // Teks Heuristik AI Deteksi
                    Text(
                        text = "AI Vision: ${state.detectedRoomFeatures} (${(state.detectedRoomConfidence * 100).toInt()}% akurat)",
                        fontSize = 10.sp,
                        color = Color(0xFFCBD5E1),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            // Quick Room Selector Chips jika diklik
            if (showRoomSelectorDialog) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        RoomType.RUANG_TAMU,
                        RoomType.KAMAR_TIDUR,
                        RoomType.DAPUR,
                        RoomType.RUANG_KERJA,
                        RoomType.KAMAR_MANDI,
                        RoomType.TERAS
                    ).forEach { room ->
                        FilterChip(
                            selected = state.detectedRoom == room,
                            onClick = {
                                viewModel.setDetectedRoom(room)
                                showRoomSelectorDialog = false
                            },
                            label = { Text(room.displayName, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberPrimary,
                                selectedLabelColor = NavyBackground,
                                containerColor = Color(0xD91E293B),
                                labelColor = Color.White
                            ),
                            border = BorderStroke(1.dp, Color(0x33FFFFFF))
                        )
                    }
                }
            }
        }

        // 4. Floating Banner: Kontrol Posisi Virtual Furniture 3D (Jika sedang ditempatkan)
        if (state.isFurniturePlacementActive && state.selectedFurniture != null) {
            val item = state.selectedFurniture!!
            Card(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 84.dp, start = 14.dp, end = 14.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color(0x55FFFFFF)),
                colors = CardDefaults.cardColors(containerColor = Color(0xD90284C7)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.ViewInAr, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Menampilkan 3D: ${item.name} (${item.measurementsRaw})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Ketuk lantai kamera untuk memindahkan posisi",
                            fontSize = 9.sp,
                            color = Color(0xFFE0F2FE)
                        )
                    }

                    // Tombol Putar Rotasi
                    IconButton(
                        onClick = { viewModel.rotateVirtualFurniture(45f) },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.RotateRight, contentDescription = "Putar", tint = Color.White)
                    }

                    IconButton(
                        onClick = { viewModel.clearFurniturePlacement() },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color.White)
                    }
                }
            }
        }

        // 5. AR Virtual Ruler Floating Badge
        if (state.measuredDistanceM != null && !state.isFurniturePlacementActive) {
            Card(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 60.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0x40FFFFFF)),
                colors = CardDefaults.cardColors(containerColor = Color(0xD90F766E))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Jarak Terukur: ${state.measuredDistanceM} meter",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { viewModel.resetRuler() },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset Ruler", tint = Color.White)
                    }
                }
            }
        }

        // 6. Floating Bottom Panel: Glassmorphism Blur Card (Diberi margin bottom = 96dp agar TIDAK BERTUBRUKAN dengan bottom bar)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(start = 12.dp, end = 12.dp, bottom = 96.dp), // SAFE OFFSET DARI BOTTOM BAR
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, Color(0x38FFFFFF)), // Frosted luminous rim
            colors = CardDefaults.cardColors(containerColor = Color(0xDF0F172A)), // Frosted Glassmorphism blur backdrop
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                // Header Bar: Tab Selector & Expand/Collapse Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TabRow(
                        selectedTabIndex = selectedBottomTab,
                        containerColor = Color.Transparent,
                        contentColor = AmberPrimary,
                        modifier = Modifier.weight(1f),
                        indicator = { tabPositions ->
                            SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedBottomTab]),
                                color = AmberPrimary,
                                height = 3.dp
                            )
                        }
                    ) {
                        Tab(
                            selected = selectedBottomTab == 0,
                            onClick = {
                                selectedBottomTab = 0
                                isBottomCardExpanded = true
                            },
                            text = { Text("Material Cat/Keramik", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )
                        Tab(
                            selected = selectedBottomTab == 1,
                            onClick = {
                                selectedBottomTab = 1
                                isBottomCardExpanded = true
                            },
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Rekomendasi IKEA (${state.recommendedFurniture.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(AmberPrimary)
                                            .size(6.dp)
                                    )
                                }
                            }
                        )
                    }

                    // Tombol Minimize / Expand Panel
                    IconButton(
                        onClick = { isBottomCardExpanded = !isBottomCardExpanded },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = if (isBottomCardExpanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                            contentDescription = "Toggle Panel",
                            tint = Color.White
                        )
                    }
                }

                // Konten Panel yang Dapat Diciutkan (Expandable)
                AnimatedVisibility(
                    visible = isBottomCardExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(modifier = Modifier.padding(top = 10.dp)) {
                        if (selectedBottomTab == 0) {
                            // TAB 0: KONTROL BAHAN BANGUNAN (CAT & KERAMIK)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Pilihan Warna:", fontSize = 11.sp, color = Color.White)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("#F4F1EA", "#1D3557", "#8A9A86", "#D7C4A5", "#B85D43", "#7D8285").forEach { hex ->
                                        val color = try { Color(android.graphics.Color.parseColor(hex)) } catch (_: Exception) { Color.Gray }
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(color)
                                                .border(if (state.colorHex == hex) 2.dp else 0.dp, AmberPrimary, CircleShape)
                                                .pointerInput(Unit) {
                                                    detectTapGestures { viewModel.updateColor(hex) }
                                                }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Opasitas: ${(state.opacity * 100).toInt()}%", fontSize = 10.sp, color = Color(0xFF94A3B8))
                                Spacer(modifier = Modifier.width(8.dp))
                                Slider(
                                    value = state.opacity,
                                    onValueChange = { viewModel.setOpacity(it) },
                                    valueRange = 0.3f..1.0f,
                                    modifier = Modifier.weight(1f),
                                    colors = SliderDefaults.colors(thumbColor = AmberPrimary, activeTrackColor = AmberPrimary)
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Button(
                                onClick = {
                                    val product = state.selectedProduct
                                    if (product != null) {
                                        val measured = state.measuredDistanceM ?: 4.0
                                        onTransferToEstimator(product, measured, 3.0)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary, contentColor = NavyBackground),
                                enabled = state.selectedProduct != null
                            ) {
                                Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (state.measuredDistanceM != null) {
                                        "Pakai Ukuran AR (${state.measuredDistanceM}m) di Estimator"
                                    } else {
                                        "Hitung Biaya Material Ini"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            // TAB 1: REKOMENDASI PERABOTAN IKEA (Kaggle Dataset votiakov/ikea-products-sample)
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Kecocokan perabotan untuk ${state.detectedRoom.displayName}:",
                                        fontSize = 11.sp,
                                        color = Color(0xFFCBD5E1)
                                    )
                                    Text(
                                        text = "Dataset: IKEA Sample",
                                        fontSize = 9.sp,
                                        color = AmberPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Carousel Kartu Rekomendasi IKEA
                                LazyRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(horizontal = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(state.recommendedFurniture, key = { it.id }) { item ->
                                        IKEAFurnitureCard(
                                            item = item,
                                            formattedPrice = currencyFormatter.format(item.price),
                                            isSelected = state.selectedFurniture?.id == item.id && state.isFurniturePlacementActive,
                                            onPlaceInAR = { viewModel.selectFurnitureForARPlacement(item) },
                                            onAddToCart = { viewModel.addFurnitureToCart(item) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IKEAFurnitureCard(
    item: FurnitureItem,
    formattedPrice: String,
    isSelected: Boolean,
    onPlaceInAR: () -> Unit,
    onAddToCart: () -> Unit
) {
    val swatchColor = try {
        Color(android.graphics.Color.parseColor(item.colorHex))
    } catch (_: Exception) {
        Color.LightGray
    }

    Card(
        modifier = Modifier
            .width(220.dp)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color(0xFF06D6A0) else Color(0x33FFFFFF),
                shape = RoundedCornerShape(14.dp)
            ),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xCC090D16)) // Frosted dark tile backdrop
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Header: Nama IKEA & Badge Kecocokan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = item.type,
                        fontSize = 10.sp,
                        color = Color(0xFF94A3B8),
                        maxLines = 1
                    )
                }

                // Match score badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (item.matchScore >= 80) Color(0xFF065F46) else Color(0xFF1E3A8A))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${item.matchScore}% Cocok",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (item.matchScore >= 80) Color(0xFF34D399) else Color(0xFF93C5FD)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Swatch Warna & Dimensi Fisik
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${item.measurementsRaw} • ${item.color.take(15)}",
                    fontSize = 10.sp,
                    color = Color(0xFFCBD5E1)
                )
            }

            // Alasan Rekomendasi
            if (item.matchReason.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.matchReason,
                    fontSize = 9.sp,
                    color = AmberPrimary,
                    maxLines = 2,
                    lineHeight = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Harga & Rating
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formattedPrice,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF38BDF8)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = AmberPrimary, modifier = Modifier.size(12.dp))
                    Text(
                        text = "${item.rating} (${item.reviewCount})",
                        fontSize = 9.sp,
                        color = Color(0xFF94A3B8)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Action Buttons: Tempatkan di AR & Tambah Keranjang
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = onPlaceInAR,
                    modifier = Modifier.weight(1f).height(30.dp),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) Color(0xFF06D6A0) else AmberPrimary,
                        contentColor = NavyBackground
                    )
                ) {
                    Icon(Icons.Default.ViewInAr, contentDescription = null, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isSelected) "Aktif di AR" else "Lihat di AR", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onAddToCart,
                    modifier = Modifier.height(30.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = BorderStroke(1.dp, Color(0x55FFFFFF))
                ) {
                    Icon(Icons.Default.AddShoppingCart, contentDescription = "Tambah Keranjang", modifier = Modifier.size(12.dp))
                }
            }
        }
    }
}
