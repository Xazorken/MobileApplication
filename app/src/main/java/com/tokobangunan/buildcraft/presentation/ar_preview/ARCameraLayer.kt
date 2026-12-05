package com.tokobangunan.buildcraft.presentation.ar_preview

import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.tokobangunan.buildcraft.domain.ar.ARFrameSurfaceAnalyzer
import com.tokobangunan.buildcraft.domain.ar.AROrientationTracker
import com.tokobangunan.buildcraft.domain.ar.ARSurfaceVisualizer
import com.tokobangunan.buildcraft.domain.model.ARPreviewState
import java.util.concurrent.Executors

/**
 * Lapisan kamera AR — TIDAK diubah dari versi sebelumnya (dipindah apa adanya dari
 * ARVisualizerScreen): CameraX preview + analyzer adaptif, sensor orientasi, dan overlay
 * Canvas (permukaan cat/keramik, perabot 3D, penggaris, tirai before/after) beserta
 * gesture ketuk/seret. Kontrol UI Figma digambar di atas lapisan ini.
 */
@Composable
internal fun ARCameraLayer(
    viewModel: ARVisualizerViewModel,
    state: ARPreviewState,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Pelacak orientasi perangkat (Sensor Fusion) & Executor background untuk Computer Vision CameraX
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val orientationTracker = remember(context) {
        AROrientationTracker(context) { _, _ ->
            // Sensor di-poll langsung oleh ARFrameSurfaceAnalyzer untuk sinkronisasi sempurna,
            // sekaligus menjaga fallback jika frame kamera lambat
        }
    }

    DisposableEffect(lifecycleOwner) {
        orientationTracker.start()
        onDispose {
            orientationTracker.stop()
            analysisExecutor.shutdown()
        }
    }

    // Interpolasi 60fps yang sangat halus untuk garis batas Tembok vs Lantai & kemiringan horizon
    val smoothedHorizonY by animateFloatAsState(
        targetValue = state.adaptiveHorizonYNorm,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "adaptiveHorizonY"
    )
    val smoothedRollDeg by animateFloatAsState(
        targetValue = state.rollDegrees,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "adaptiveRollDeg"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. CameraX Live View + Real-Time Adaptive Surface Analyzer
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

                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                        .also { analysis ->
                            analysis.setAnalyzer(
                                analysisExecutor,
                                ARFrameSurfaceAnalyzer(orientationTracker) { result ->
                                    ContextCompat.getMainExecutor(ctx).execute {
                                        viewModel.updateAdaptiveTracking(
                                            horizonYNorm = result.horizonYNorm,
                                            rollDegrees = result.rollDegrees,
                                            wallBrightness = result.wallBrightness,
                                            floorBrightness = result.floorBrightness,
                                            dominantSurface = result.dominantSurface,
                                            planeConfidence = result.planeConfidence
                                        )
                                    }
                                }
                            )
                        }

                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            imageAnalysis
                        )
                    } catch (_: Exception) {
                        // Fallback jika kamera perangkat tidak tersedia dalam emulator
                    }
                }, ContextCompat.getMainExecutor(ctx))

                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        // 2. Custom AR Hardware-Accelerated Canvas Overlay (Adaptive Tembok + Lantai, Proyeksi 3D Perabotan IKEA & Virtual Ruler Presisi)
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
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            viewModel.onDragStart(
                                startOffset.x / size.width,
                                startOffset.y / size.height
                            )
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            viewModel.onDragMove(
                                change.position.x / size.width,
                                change.position.y / size.height
                            )
                        },
                        onDragEnd = {
                            viewModel.onDragEnd()
                        },
                        onDragCancel = {
                            viewModel.onDragEnd()
                        }
                    )
                }
        ) {
            ARSurfaceVisualizer.renderAROverlay(
                drawScope = this,
                state = state,
                smoothedHorizonYNorm = smoothedHorizonY,
                smoothedRollDegrees = smoothedRollDeg
            )
        }
    }
}
