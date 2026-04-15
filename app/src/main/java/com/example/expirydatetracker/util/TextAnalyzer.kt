package com.example.expirydatetracker.util

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class TextAnalyzer(
    private val frameFraction: Float = 1f,
    private val frameAspectRatio: Float = 1f,
    private val onTextFound: (String) -> Unit
) : ImageAnalysis.Analyzer {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = if (frameFraction < 1f) {
                val cropped = cropToFrame(imageProxy)
                if (cropped != null) {
                    InputImage.fromBitmap(cropped, 0)
                } else {
                    InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                }
            } else {
                InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            }

            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    onTextFound(visionText.text)
                }
                .addOnFailureListener {
                    it.printStackTrace()
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }

    private fun cropToFrame(imageProxy: ImageProxy): Bitmap? {
        val imgWidth = imageProxy.width
        val imgHeight = imageProxy.height
        val rotation = imageProxy.imageInfo.rotationDegrees

        val fullBitmap = imageProxy.toBitmap()
        val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
        val rotated = Bitmap.createBitmap(fullBitmap, 0, 0, imgWidth, imgHeight, matrix, true)

        val rw = rotated.width
        val rh = rotated.height
        val cropW = (rw * frameFraction).toInt()
        val cropH = (cropW * frameAspectRatio).toInt()
        val cropX = (rw - cropW) / 2
        val cropY = (rh - cropH) / 2

        if (cropX < 0 || cropY < 0 || cropX + cropW > rw || cropY + cropH > rh) return null
        return Bitmap.createBitmap(rotated, cropX, cropY, cropW, cropH)
    }
}

private val DATE_PATTERNS = listOf(
    Regex("""\b(\d{2})[./-](\d{2})[./-](\d{4})\b"""),   // dd.MM.yyyy
    Regex("""\b(\d{2})[./-](\d{2})[./-](\d{2})\b"""),    // dd.MM.yy
//    Regex("""\b(\d{2})[./-](\d{4})\b"""),                  // MM.yyyy or MM/yyyy
)

private val EXPIRY_KEYWORDS = listOf(
    "exp", "bb", "best before", "use by", "best by",
    "годен", "срок", "до", "годен до", "срок годности"
)

fun extractExpiry(text: String): String? {
    val lines = text.lines()

    // First pass: look for dates near keywords
    for ((index, line) in lines.withIndex()) {
        val lower = line.lowercase()
        if (EXPIRY_KEYWORDS.any { it in lower }) {
            // Check this line and the next one for a date
            val candidates = lines.subList(index, minOf(index + 2, lines.size))
            for (candidate in candidates) {
                val date = findDate(candidate)
                if (date != null) return date
            }
        }
    }

    // Fallback: return the first date found anywhere
    for (line in lines) {
        val date = findDate(line)
        if (date != null) return date
    }

    return null
}

fun extractAllDates(text: String): List<String> {
    val dates = mutableSetOf<String>()
    for (line in text.lines()) {
        for (pattern in DATE_PATTERNS) {
            pattern.findAll(line).forEach { dates.add(it.value) }
        }
    }
    return dates.toList()
}

private fun findDate(text: String): String? {
    for (pattern in DATE_PATTERNS) {
        val match = pattern.find(text)
        if (match != null) return match.value
    }
    return null
}
