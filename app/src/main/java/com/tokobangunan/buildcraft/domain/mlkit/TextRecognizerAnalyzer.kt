package com.tokobangunan.buildcraft.domain.mlkit

import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

/**
 * CameraX ImageAnalysis.Analyzer untuk Google ML Kit Text Recognition (OCR).
 * Membaca teks pada label kemasan produk (merk cat, kode warna, ukuran keramik)
 * untuk pencarian instan dalam katalog toko bangunan.
 */
@ExperimentalGetImage
class TextRecognizerAnalyzer(
    private val onTextRecognized: (text: String) -> Unit
) : ImageAnalysis.Analyzer {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    private var isScanningActive = true

    fun setScanningActive(active: Boolean) {
        isScanningActive = active
    }

    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null && isScanningActive) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    val detectedText = visionText.text.trim()
                    if (detectedText.isNotBlank()) {
                        onTextRecognized(detectedText)
                    }
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }
}
