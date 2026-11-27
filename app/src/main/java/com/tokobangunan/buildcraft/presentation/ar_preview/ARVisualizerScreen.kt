package com.tokobangunan.buildcraft.presentation.ar_preview

import android.content.res.Configuration
import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.SurfaceType
import com.tokobangunan.buildcraft.domain.ar.ARSurfaceVisualizer
import com.tokobangunan.buildcraft.presentation.theme.AmberPrimary
import com.tokobangunan.buildcraft.presentation.theme.NavyBackground
import com.tokobangunan.buildcraft.presentation.theme.SlateCard

@Composable
fun ARVisualizerScreen(
    viewModel: ARVisualizerViewModel,
    onTransferToEstimator: (Product, Double, Double) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    var isUiVisible by remember { mutableStateOf(true) }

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

        // 2. Custom AR Hardware-Accelerated Canvas Overlay (Warna Cat / Grid Keramik & Virtual Ruler)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val normX = offset.x / size.width
                        val normY = offset.y / size.height
                        viewModel.onScreenTappedForRuler(normX, normY)
                    }
                }
        ) {
            ARSurfaceVisualizer.renderAROverlay(this, state)
        }

        // ==================== UI OVERLAYS (Tampil jika isUiVisible = true) ====================
        if (isUiVisible) {
            if (isLandscape) {
                // Landscape Mode: Sleek Top Bar
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateCard.copy(alpha = 0.95f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.selectedProduct?.name ?: "Preview AR",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1
                            )
                            Text(
                                text = "Mode: ${state.surfaceType.displayName}",
                                fontSize = 9.sp,
                                color = AmberPrimary
                            )
                        }

                        // Quick Color Dots (Compact)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("#F4F1EA", "#1D3557", "#8A9A86", "#D7C4A5", "#B85D43").forEach { hex ->
                                val color = try { Color(android.graphics.Color.parseColor(hex)) } catch (_: Exception) { Color.Gray }
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .pointerInput(Unit) {
                                            detectTapGestures { viewModel.updateColor(hex) }
                                        }
                                )
                            }
                        }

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
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Switch(
                            checked = state.isSimulationActive,
                            onCheckedChange = { viewModel.setSimulationActive(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = AmberPrimary),
                            modifier = Modifier.scale(0.8f)
                        )

                        Button(
                            onClick = {
                                val product = state.selectedProduct
                                if (product != null) {
                                    val measured = state.measuredDistanceM ?: 4.0
                                    onTransferToEstimator(product, measured, 3.0)
                                }
                            },
                            modifier = Modifier.height(30.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary, contentColor = NavyBackground),
                            enabled = state.selectedProduct != null
                        ) {
                            Text("Hitung", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                // Portrait Mode: Top Bar & Bottom Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateCard.copy(alpha = 0.92f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.selectedProduct?.name ?: "Preview AR Permukaan",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Mode: ${state.surfaceType.displayName} • Sentuh layar untuk AR Ruler",
                                fontSize = 11.sp,
                                color = AmberPrimary
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    val next = if (state.surfaceType == SurfaceType.LANTAI) SurfaceType.DINDING else SurfaceType.LANTAI
                                    viewModel.toggleSurfaceType(next)
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (state.surfaceType == SurfaceType.LANTAI) Icons.Default.GridOn else Icons.Default.FormatPaint,
                                    contentDescription = "Ganti Surface",
                                    tint = Color.White
                                )
                            }

                            Switch(
                                checked = state.isSimulationActive,
                                onCheckedChange = { viewModel.setSimulationActive(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = AmberPrimary,
                                    checkedTrackColor = Color(0xFF0F766E)
                                )
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateCard.copy(alpha = 0.95f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Pilihan Warna / Motif:", fontSize = 12.sp, color = Color.White)

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("#F4F1EA", "#1D3557", "#8A9A86", "#D7C4A5", "#B85D43", "#7D8285").forEach { hex ->
                                    val color = try { Color(android.graphics.Color.parseColor(hex)) } catch (_: Exception) { Color.Gray }
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                            .pointerInput(Unit) {
                                                detectTapGestures { viewModel.updateColor(hex) }
                                            }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Opasitas: ${(state.opacity * 100).toInt()}%", fontSize = 11.sp, color = Color(0xFF94A3B8))
                            Spacer(modifier = Modifier.width(10.dp))
                            Slider(
                                value = state.opacity,
                                onValueChange = { viewModel.setOpacity(it) },
                                valueRange = 0.3f..1.0f,
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = AmberPrimary,
                                    activeTrackColor = AmberPrimary
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                val product = state.selectedProduct
                                if (product != null) {
                                    val measured = state.measuredDistanceM ?: 4.0
                                    onTransferToEstimator(product, measured, 3.0)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary, contentColor = NavyBackground),
                            enabled = state.selectedProduct != null
                        ) {
                            Icon(Icons.Default.Calculate, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (state.measuredDistanceM != null) {
                                    "Pakai Ukuran AR (${state.measuredDistanceM}m) di Estimator"
                                } else {
                                    "Hitung Biaya Material Ini"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // AR Virtual Ruler Badge
            if (state.measuredDistanceM != null) {
                Card(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(bottom = if (isLandscape) 40.dp else 80.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0284C7).copy(alpha = 0.95f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Jarak Terukur: ${state.measuredDistanceM} meter",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = { viewModel.resetRuler() },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reset Ruler", tint = Color.White)
                        }
                    }
                }
            }
        }

        // ==================== FLOATING TOGGLE UI BUTTON (Selalu Tampil) ====================
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp),
            contentAlignment = if (isLandscape) Alignment.BottomEnd else Alignment.TopEnd
        ) {
            FloatingActionButton(
                onClick = { isUiVisible = !isUiVisible },
                modifier = Modifier.size(if (isLandscape) 36.dp else 42.dp),
                containerColor = SlateCard.copy(alpha = 0.9f),
                contentColor = AmberPrimary
            ) {
                Icon(
                    imageVector = if (isUiVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (isUiVisible) "Sembunyikan UI" else "Tampilkan UI",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
