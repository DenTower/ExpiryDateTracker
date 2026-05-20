package com.example.expirydatetracker.presentation.components.scanner

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.expirydatetracker.R
import com.example.expirydatetracker.util.TextAnalyzer
import com.example.expirydatetracker.util.extractAllDates
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

enum class ScanMode {
    BARCODE,
    EXPIRY_DATE
}

private const val CONSENSUS_THRESHOLD = 3

private const val FRAME_WIDTH_FRACTION = 0.80f
private const val BARCODE_ASPECT_RATIO = 0.45f
private const val DATE_ASPECT_RATIO = 0.6f

@OptIn(ExperimentalGetImage::class)
@Composable
fun ScannerView(
    mode: ScanMode,
    scanningEnabled: Boolean,
    onCameraReady: (Camera) -> Unit = {},
    onBarcodeScanned: (String) -> Unit = {},
    onDateCandidatesUpdated: (List<String>) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val candidateCounts = remember(mode) { mutableMapOf<String, Int>() }
    var acceptedBarcode by remember(mode) { mutableStateOf<String?>(null) }
    val confirmedDates = remember(mode) { mutableListOf<String>() }
    val currentScanningEnabled by rememberUpdatedState(scanningEnabled)

    LaunchedEffect(scanningEnabled) {
        if (scanningEnabled) {
            candidateCounts.clear()
            acceptedBarcode = null
            confirmedDates.clear()
        }
    }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> hasCameraPermission = granted }
    )
    LaunchedEffect(true) {
        if (!hasCameraPermission) launcher.launch(Manifest.permission.CAMERA)
    }

    if (hasCameraPermission) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    previewView.scaleType = PreviewView.ScaleType.FILL_CENTER
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()

                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }

                        val aspectRatio = if (mode == ScanMode.BARCODE) BARCODE_ASPECT_RATIO else DATE_ASPECT_RATIO

                        val imageAnalysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                            .also { analysis ->
                                when (mode) {
                                    ScanMode.BARCODE -> {
                                        val scanner = BarcodeScanning.getClient(
                                            BarcodeScannerOptions.Builder()
                                                .setBarcodeFormats(
                                                    Barcode.FORMAT_EAN_13,
                                                    Barcode.FORMAT_EAN_8
                                                )
                                                .build()
                                        )
                                        analysis.setAnalyzer(ContextCompat.getMainExecutor(ctx)) { imageProxy ->
                                            if (!currentScanningEnabled) {
                                                imageProxy.close()
                                                return@setAnalyzer
                                            }
                                            val cropped = cropToFrame(imageProxy, FRAME_WIDTH_FRACTION, aspectRatio)
                                            if (cropped != null) {
                                                val image = InputImage.fromBitmap(cropped, 0)
                                                scanner.process(image)
                                                    .addOnSuccessListener { barcodes ->
                                                        val barcode = barcodes.firstOrNull()?.rawValue
                                                        if (barcode == null || barcode == acceptedBarcode) return@addOnSuccessListener
                                                        if (!isValidEan(barcode)) return@addOnSuccessListener

                                                        val count = (candidateCounts[barcode] ?: 0) + 1
                                                        candidateCounts[barcode] = count

                                                        if (count >= CONSENSUS_THRESHOLD) {
                                                            acceptedBarcode = barcode
                                                            candidateCounts.clear()
                                                            onBarcodeScanned(barcode)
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
                                    ScanMode.EXPIRY_DATE -> {
                                        analysis.setAnalyzer(
                                            ContextCompat.getMainExecutor(ctx),
                                            TextAnalyzer(
                                                frameFraction = FRAME_WIDTH_FRACTION,
                                                frameAspectRatio = aspectRatio
                                            ) { fullText ->
                                                if (!currentScanningEnabled) return@TextAnalyzer
                                                val dates = extractAllDates(fullText)
                                                var changed = false
                                                for (date in dates) {
                                                    if (date in confirmedDates) continue
                                                    val count = (candidateCounts[date] ?: 0) + 1
                                                    candidateCounts[date] = count
                                                    if (count >= CONSENSUS_THRESHOLD) {
                                                        confirmedDates.add(date)
                                                        changed = true
                                                    }
                                                }
                                                if (changed) {
                                                    onDateCandidatesUpdated(confirmedDates.toList())
                                                }
                                            }
                                        )
                                    }
                                }
                            }

                        cameraProvider.unbindAll()
                        val camera = cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            imageAnalysis
                        )
                        onCameraReady(camera)
                    }, ContextCompat.getMainExecutor(ctx))

                    previewView
                }
            )

            // Scan frame overlay
            ScanFrameOverlay(mode = mode)
        }
    } else {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(stringResource(R.string.msg_camera_permission_required))
        }
    }
}

@Composable
private fun ScanFrameOverlay(mode: ScanMode) {
    val aspectRatio = if (mode == ScanMode.BARCODE) BARCODE_ASPECT_RATIO else DATE_ASPECT_RATIO
    val cornerColor = Color.White

    Canvas(modifier = Modifier.fillMaxSize()) {
        val frameWidth = size.width * FRAME_WIDTH_FRACTION
        val frameHeight = frameWidth * aspectRatio
        val left = (size.width - frameWidth) / 2f
        val top = (size.height - frameHeight) / 2f
        val right = left + frameWidth
        val bottom = top + frameHeight

        val radius = 16f

        // Dark overlay with cutout for the scan frame
        val framePath = Path().apply {
            addRoundRect(
                RoundRect(
                    left = left, top = top, right = right, bottom = bottom,
                    cornerRadius = CornerRadius(radius, radius)
                )
            )
        }
        clipPath(framePath, clipOp = ClipOp.Difference) {
            drawRect(Color.Black.copy(alpha = 0.5f), size = size)
        }

        // Corner markers
        val len = 40f
        val stroke = 16f

        // Top-left
        drawLine(cornerColor, Offset(left - stroke / 2, top), Offset(left + len, top), stroke)
        drawLine(cornerColor, Offset(left, top), Offset(left, top + len), stroke)
        // Top-right
        drawLine(cornerColor, Offset(right + stroke / 2, top), Offset(right - len, top), stroke)
        drawLine(cornerColor, Offset(right, top), Offset(right, top + len), stroke)
        // Bottom-left
        drawLine(cornerColor, Offset(left - stroke / 2, bottom), Offset(left + len, bottom), stroke)
        drawLine(cornerColor, Offset(left, bottom), Offset(left, bottom - len), stroke)
        // Bottom-right
        drawLine(cornerColor, Offset(right + stroke / 2, bottom), Offset(right - len, bottom), stroke)
        drawLine(cornerColor, Offset(right, bottom), Offset(right, bottom - len), stroke)
    }
}

/**
 * Crops the ImageProxy to the frame region and returns a Bitmap.
 * The frame is centered: [frameFraction] of width, height = width * aspectRatio.
 */
@OptIn(ExperimentalGetImage::class)
private fun cropToFrame(
    imageProxy: ImageProxy,
    frameFraction: Float,
    aspectRatio: Float
): Bitmap? {
    val mediaImage = imageProxy.image ?: return null

    // ImageProxy dimensions (before rotation)
    val imgWidth = imageProxy.width
    val imgHeight = imageProxy.height
    val rotation = imageProxy.imageInfo.rotationDegrees

    // Convert to bitmap
    val fullBitmap = imageProxy.toBitmap()

    // Apply rotation
    val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
    val rotated = Bitmap.createBitmap(fullBitmap, 0, 0, imgWidth, imgHeight, matrix, true)

    val rw = rotated.width
    val rh = rotated.height

    val cropW = (rw * frameFraction).toInt()
    val cropH = (cropW * aspectRatio).toInt()
    val cropX = (rw - cropW) / 2
    val cropY = (rh - cropH) / 2

    if (cropX < 0 || cropY < 0 || cropX + cropW > rw || cropY + cropH > rh) return null

    return Bitmap.createBitmap(rotated, cropX, cropY, cropW, cropH)
}

private fun isValidEan(code: String): Boolean {
    if (code.length != 8 && code.length != 13) return false
    if (!code.all { it.isDigit() }) return false
    val digits = code.map { it.digitToInt() }
    val checksum = digits.dropLast(1).mapIndexed { i, d ->
        if (i % 2 == 0) d else d * 3
    }.sum()
    return (10 - checksum % 10) % 10 == digits.last()
}
