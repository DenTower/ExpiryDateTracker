package com.example.expirydatetracker.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.expirydatetracker.R
import com.example.expirydatetracker.domain.model.ProductResult
import com.example.expirydatetracker.presentation.components.common.ErrorMessage
import com.example.expirydatetracker.presentation.components.scanner.ScanMode
import com.example.expirydatetracker.presentation.components.scanner.ScannerView
import com.example.expirydatetracker.presentation.viewmodel.ProductViewModel
import com.example.expirydatetracker.util.extractAllDates
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import io.ktor.util.collections.getValue
import io.ktor.util.collections.setValue
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScanScreen(
    target: String,
    onBack: () -> Unit,
    onNavigateToProduct: (mode: String, productId: Long?, barcode: String?) -> Unit,
    viewModel: ProductViewModel = hiltViewModel()
) {
    val scanMode = if(target == "date") ScanMode.EXPIRY_DATE else ScanMode.BARCODE

    val productResult by viewModel.productResult.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val scanningEnabled = when (scanMode) {
        ScanMode.BARCODE -> productResult == null && !isLoading
        ScanMode.EXPIRY_DATE -> true
    }

    val confirmedDates = remember { mutableStateListOf<String>() }

    var camera by remember { mutableStateOf<Camera?>(null) }
    var scannedCode by remember { mutableStateOf("") }
    var flashOn by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if(uri == null) return@rememberLauncherForActivityResult
        val image = InputImage.fromFilePath(context, uri)

        scope.launch {
            when (scanMode) {
                ScanMode.BARCODE -> {
                    val scanner = BarcodeScanning.getClient(
                        BarcodeScannerOptions.Builder()
                            .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8)
                            .build()
                    )
                    val barcodes = scanner.process(image).await()
                    val barcode = barcodes.firstOrNull()?.rawValue
                    if(barcode != null) {
                        scannedCode = barcode
                        viewModel.getProductByBarcode(barcode)
                    }
                }

                ScanMode.EXPIRY_DATE -> {
                    val recognizer =
                        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                    val result = recognizer.process(image).await()
                    val dates = extractAllDates(result.text)
                    if(dates.isNotEmpty()) {
                        confirmedDates.clear()
                        confirmedDates.addAll(dates)
                    }
                }
            }
        }
    }

    val title = when (scanMode) {
        ScanMode.BARCODE -> stringResource(R.string.title_scan_barcode)
        ScanMode.EXPIRY_DATE -> stringResource(R.string.title_scan_expiry_date)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ScannerView(
            mode = scanMode,
            scanningEnabled = scanningEnabled,
            onCameraReady = { camera = it },
            onBarcodeScanned = { barcode ->
                scannedCode = barcode
                viewModel.getProductByBarcode(barcode)
            },
            onDateCandidatesUpdated = { dates ->
                confirmedDates.clear()
                confirmedDates.addAll(dates)
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 4.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                if(scanMode == ScanMode.BARCODE) viewModel.clearResult()
                onBack()
            }) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = Color.White
                )
            }
//            Text(
//                text = title,
//                style = MaterialTheme.typography.titleMedium,
//                color = Color.White
//            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(28.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    camera?.let {
                        if(it.cameraInfo.hasFlashUnit()) {
                            flashOn = !flashOn
                            it.cameraControl.enableTorch(flashOn)
                        }
                    }
                },
                colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)
            ) {
                Icon(
                    if(flashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                    contentDescription = stringResource(R.string.cd_flashlight),
                    modifier = Modifier
                        .size(48.dp)
                )
            }

            IconButton(
                onClick = {
                    galleryLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)
            ) {
                Icon(
                    Icons.Outlined.Photo,
                    contentDescription = stringResource(R.string.cd_gallery),
                    modifier = Modifier
                        .size(48.dp)
                )
            }
        }

        // Barcode results: centered
        if(scanMode == ScanMode.BARCODE) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isLoading -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = Color.Black.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .padding(4.dp)
                            ) {
                                Text(scannedCode)
                            }
                            Spacer(Modifier.height(4.dp))
                            CircularProgressIndicator(color = Color.White)
                        }
                    }

                    else -> when (val result = productResult) {
                        is ProductResult.Found -> {
                            viewModel.acceptScannedProduct()
                            onNavigateToProduct("scan", null, null)
                        }

                        is ProductResult.NotFound -> {}

                        is ProductResult.Error -> ErrorMessage(
                            message = result.message,
                            onRetry = { viewModel.clearResult() }
                        )

                        null -> {}
                    }
                }
            }
        }

        // Hint label above scan frame
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val screenW = maxWidth
            val screenH = maxHeight
            val frameW = screenW * 0.80f
            val frameH = frameW * if(scanMode == ScanMode.BARCODE) 0.45f else 0.6f
            val frameTop = (screenH - frameH) / 2

            Text(
                text = if(scanMode == ScanMode.BARCODE)
                    stringResource(R.string.hint_aim_at_barcode)
                else
                    stringResource(R.string.hint_aim_at_date),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = frameTop - 36.dp)
            )
        }

        // Date chips: below scan frame
        if(scanMode == ScanMode.EXPIRY_DATE && confirmedDates.isNotEmpty()) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize()
            ) {
                val screenW = maxWidth
                val screenH = maxHeight
                val frameW = screenW * 0.80f
                val frameH = frameW * 0.6f
                val frameBottom = (screenH + frameH) / 2

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = frameBottom + 16.dp)
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = stringResource(R.string.hint_choose_expiry_date),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )

                    Spacer(Modifier.height(12.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(
                            8.dp,
                            Alignment.CenterHorizontally
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (date in confirmedDates.takeLast(4)) {
                            FilterChip(
                                selected = false,
                                onClick = {
                                    viewModel.setScannedDate(date)
                                    onBack()
                                },
                                label = {
                                    Text(
                                        date,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color.Black.copy(alpha = 0.6f)
                                ),
                                border = null
                            )
                        }
                    }
                }
            }
        }

        // Fullscreen Not Found overlay
        val result = productResult
        if (result is ProductResult.NotFound) {
            BackHandler {
                viewModel.clearResult()
                onBack()
            }
            NotFoundVariant2(
                barcode = result.barcode,
                onRetry = { viewModel.clearResult() },
                onAddManually = {
                    val barcode = result.barcode
                    viewModel.clearResult()
                    onNavigateToProduct("add", null, barcode)
                },
                onBack = {
                    viewModel.clearResult()
                    onBack()
                }
            )
        }
    }
}
