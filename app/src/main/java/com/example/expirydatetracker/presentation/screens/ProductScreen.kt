package com.example.expirydatetracker.presentation.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.QrCode
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.annotation.StringRes
import coil.compose.AsyncImage
import com.example.expirydatetracker.R
import com.example.expirydatetracker.domain.model.Product
import com.example.expirydatetracker.domain.model.ProductStatus
import com.example.expirydatetracker.presentation.viewmodel.ProductViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

private enum class DateInputMode(@StringRes val labelRes: Int) {
    EXPIRY_DATE(R.string.date_mode_date),
    DAYS_FROM_TODAY(R.string.date_mode_days_held),
    DAYS_FROM_DATE(R.string.date_mode_date_and_days)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductScreen(
    mode: String,
    productId: Long?,
    barcode: String?,
    viewModel: ProductViewModel,
    onBack: () -> Unit,
    onScanDate: () -> Unit
) {
    val products by viewModel.products.collectAsState()
    val scannedProduct by viewModel.scannedProduct.collectAsState()
    val scannedDate by viewModel.scannedDate.collectAsState()

    val sourceProduct = when (mode) {
        "edit" -> products.find { it.id == productId }
        "scan" -> scannedProduct
        else -> null
    }

    val effectiveBarcode = sourceProduct?.barcode ?: barcode

    var name by remember(sourceProduct) { mutableStateOf(sourceProduct?.name ?: "") }
    var imageUri by remember(sourceProduct) { mutableStateOf(sourceProduct?.imageUrl ?: "") }
    var resolvedDate by remember(sourceProduct) {
        mutableStateOf(
            sourceProduct?.expiryDate?.format(DateTimeFormatter.ISO_LOCAL_DATE) ?: ""
        )
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { imageUri = it.toString() }
    }

    LaunchedEffect(scannedDate) {
        scannedDate?.let {
            resolvedDate = normalizeDate(it)
            viewModel.clearScannedDate()
        }
    }

    val title = when (mode) {
        "add" -> stringResource(R.string.title_add_product)
        "edit" -> stringResource(R.string.title_edit_product)
        "scan" -> stringResource(R.string.title_product_found)
        else -> stringResource(R.string.title_product)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    if(mode == "edit") {
                        IconButton(onClick = {
                            sourceProduct?.let {
                                viewModel.deleteProduct(it.id)
                                onBack()
                            }
                        }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = stringResource(R.string.cd_delete),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Photo section
            SectionCard(
                icon = Icons.Outlined.AddAPhoto,
                title = stringResource(R.string.section_photo)
            ) {
                if(imageUri.isNotBlank()) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = imageUri,
                            contentDescription = null,
                            modifier = Modifier
                                .size(140.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    imagePicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            contentScale = ContentScale.Crop
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                2.dp,
                                MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(12.dp)
                            )
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .clickable {
                                imagePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Outlined.AddAPhoto,
                                contentDescription = null,
                                modifier = Modifier.size(32.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                stringResource(R.string.msg_tap_to_add_photo),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }

            // Product info section
            SectionCard(
                icon = Icons.Outlined.Edit,
                title = stringResource(R.string.section_info)
            ) {
                if(effectiveBarcode != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        Icon(
                            Icons.Outlined.QrCode,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = effectiveBarcode,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(bottom = 12.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.label_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }

            // Expiry date section
            SectionCard(
                icon = Icons.Outlined.CalendarMonth,
                title = stringResource(R.string.section_expiry_date)
            ) {
                val parsedDate = runCatching {
                    LocalDate.parse(resolvedDate, DateTimeFormatter.ISO_LOCAL_DATE)
                }.getOrNull()

                var dateMode by remember { mutableStateOf(DateInputMode.EXPIRY_DATE) }
                var showDatePicker by remember { mutableStateOf(false) }
                var showBaseDatePicker by remember { mutableStateOf(false) }
                var daysText by remember(parsedDate) {
                    mutableStateOf(
                        if(parsedDate == null) ""
                        else ChronoUnit.DAYS.between(LocalDate.now(), parsedDate).toString()
                    )
                }
                var baseDateIso by remember { mutableStateOf("") }
                var shelfLifeText by remember { mutableStateOf("") }

                // Sync fields when switching modes
                LaunchedEffect(dateMode) {
                    if(parsedDate != null) {
                        when (dateMode) {
                            DateInputMode.DAYS_FROM_TODAY -> {
                                val days = ChronoUnit.DAYS.between(LocalDate.now(), parsedDate)
                                daysText = days.toString()
                            }

                            DateInputMode.DAYS_FROM_DATE -> {
                                val base = runCatching {
                                    LocalDate.parse(baseDateIso, DateTimeFormatter.ISO_LOCAL_DATE)
                                }.getOrNull()
                                if(base != null) {
                                    shelfLifeText =
                                        ChronoUnit.DAYS.between(base, parsedDate).toString()
                                }
                            }

                            DateInputMode.EXPIRY_DATE -> {}
                        }
                    }
                }

                // Date preview
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if(parsedDate != null)
                                    MaterialTheme.colorScheme.primaryContainer
                                else
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = daysText.ifEmpty { stringResource(R.string.placeholder_question) } + " " + stringResource(R.string.unit_days_short),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if(parsedDate != null)
                                MaterialTheme.colorScheme.onPrimaryContainer
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = parsedDate
                                ?.format(DateTimeFormatter.ofPattern(stringResource(R.string.date_format_full)))
                                ?: stringResource(R.string.msg_not_set),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if(parsedDate != null)
                                MaterialTheme.colorScheme.onSurface
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
                Spacer(Modifier.height(12.dp))

                // Mode chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DateInputMode.entries.forEach { mode ->
                        FilterChip(
                            selected = dateMode == mode,
                            onClick = { dateMode = mode },
                            label = { Text(stringResource(mode.labelRes)) }
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                when (dateMode) {
                    DateInputMode.EXPIRY_DATE -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showDatePicker = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.btn_pick))
                            }
                            OutlinedButton(
                                onClick = onScanDate,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.btn_scan))
                            }
                        }
                    }

                    DateInputMode.DAYS_FROM_TODAY -> {
                        OutlinedTextField(
                            value = daysText,
                            onValueChange = { input ->
                                daysText = input
                                val days = input.toLongOrNull()
                                if(days != null) {
                                    val newDate = LocalDate.now().plusDays(days)
                                    resolvedDate = newDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
                                    val base = runCatching {
                                        LocalDate.parse(
                                            baseDateIso,
                                            DateTimeFormatter.ISO_LOCAL_DATE
                                        )
                                    }.getOrNull()
                                    if(base != null) {
                                        shelfLifeText =
                                            ChronoUnit.DAYS.between(base, newDate).toString()
                                    }
                                }
                            },
                            label = { Text(stringResource(R.string.label_days_count)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            )
                        )
                    }

                    DateInputMode.DAYS_FROM_DATE -> {
                        val parsedBaseDate = runCatching {
                            LocalDate.parse(baseDateIso, DateTimeFormatter.ISO_LOCAL_DATE)
                        }.getOrNull()

                        OutlinedButton(
                            onClick = { showBaseDatePicker = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                Icons.Outlined.CalendarMonth,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                parsedBaseDate
                                    ?.format(DateTimeFormatter.ofPattern(stringResource(R.string.date_format_full)))
                                    ?: stringResource(R.string.btn_pick_production_date)
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        OutlinedTextField(
                            value = shelfLifeText,
                            onValueChange = { input ->
                                shelfLifeText = input
                                val days = input.toLongOrNull()
                                if(days != null && parsedBaseDate != null) {
                                    val newDate = parsedBaseDate.plusDays(days)
                                    resolvedDate = newDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
                                    daysText =
                                        ChronoUnit.DAYS.between(LocalDate.now(), newDate).toString()
                                }
                            },
                            label = { Text(stringResource(R.string.label_shelf_life_days)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            )
                        )
                    }
                }

                // Expiry date picker dialog
                if(showDatePicker) {
                    val initialMillis = parsedDate
                        ?.atStartOfDay(ZoneId.of("UTC"))
                        ?.toInstant()
                        ?.toEpochMilli()
                    val datePickerState = rememberDatePickerState(
                        initialSelectedDateMillis = initialMillis
                    )

                    DatePickerDialog(
                        onDismissRequest = { showDatePicker = false },
                        confirmButton = {
                            TextButton(onClick = {
                                datePickerState.selectedDateMillis?.let { millis ->
                                    val picked = Instant.ofEpochMilli(millis)
                                        .atZone(ZoneId.of("UTC"))
                                        .toLocalDate()
                                    resolvedDate = picked.format(DateTimeFormatter.ISO_LOCAL_DATE)
                                    daysText =
                                        ChronoUnit.DAYS.between(LocalDate.now(), picked).toString()
                                    val base = runCatching {
                                        LocalDate.parse(
                                            baseDateIso,
                                            DateTimeFormatter.ISO_LOCAL_DATE
                                        )
                                    }.getOrNull()
                                    if(base != null) {
                                        shelfLifeText =
                                            ChronoUnit.DAYS.between(base, picked).toString()
                                    }
                                }
                                showDatePicker = false
                            }) {
                                Text(stringResource(R.string.btn_ok))
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDatePicker = false }) {
                                Text(stringResource(R.string.btn_cancel))
                            }
                        }
                    ) {
                        DatePicker(state = datePickerState)
                    }
                }

                // Base date picker dialog (for DAYS_FROM_DATE mode)
                if(showBaseDatePicker) {
                    val baseMillis = runCatching {
                        LocalDate.parse(baseDateIso, DateTimeFormatter.ISO_LOCAL_DATE)
                            .atStartOfDay(ZoneId.of("UTC"))
                            .toInstant()
                            .toEpochMilli()
                    }.getOrNull()
                    val baseDatePickerState = rememberDatePickerState(
                        initialSelectedDateMillis = baseMillis
                    )

                    DatePickerDialog(
                        onDismissRequest = { showBaseDatePicker = false },
                        confirmButton = {
                            TextButton(onClick = {
                                baseDatePickerState.selectedDateMillis?.let { millis ->
                                    val picked = Instant.ofEpochMilli(millis)
                                        .atZone(ZoneId.of("UTC"))
                                        .toLocalDate()
                                    baseDateIso = picked.format(DateTimeFormatter.ISO_LOCAL_DATE)
                                    val days = shelfLifeText.toLongOrNull()
                                    if(days != null) {
                                        val newDate = picked.plusDays(days)
                                        resolvedDate =
                                            newDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
                                        daysText = ChronoUnit.DAYS.between(LocalDate.now(), newDate)
                                            .toString()
                                    } else if(parsedDate != null) {
                                        shelfLifeText =
                                            ChronoUnit.DAYS.between(picked, parsedDate).toString()
                                    }
                                }
                                showBaseDatePicker = false
                            }) {
                                Text(stringResource(R.string.btn_ok))
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showBaseDatePicker = false }) {
                                Text(stringResource(R.string.btn_cancel))
                            }
                        }
                    ) {
                        DatePicker(state = baseDatePickerState)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Action buttons
            Button(
                enabled = name.isNotBlank(),
                onClick = {
                    val date = runCatching {
                        LocalDate.parse(resolvedDate, DateTimeFormatter.ISO_LOCAL_DATE)
                    }.getOrNull()
                    val result = sourceProduct?.copy(
                        name = name,
                        imageUrl = imageUri.ifBlank { null },
                        expiryDate = date
                    ) ?: Product(
                        id = 0,
                        barcode = effectiveBarcode,
                        name = name,
                        imageUrl = null,
                        expiryDate = date,
                        status = ProductStatus.FRESH
                    )
                    if(mode == "edit") {
                        viewModel.updateProduct(result)
                    } else {
                        viewModel.addProduct(result)
                    }
                    if(mode == "scan") viewModel.clearScannedProduct()
                    onBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    when (mode) {
                        "add" -> stringResource(R.string.btn_add)
                        else -> stringResource(R.string.btn_save)
                    },
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun SectionCard(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            content()
        }
    }
}

private fun normalizeDate(raw: String): String {
    val separators = Regex("""[./-]""")
    val parts = raw.split(separators)

    return when (parts.size) {
        3 -> {
            val day = parts[0].padStart(2, '0')
            val month = parts[1].padStart(2, '0')
            val year = if(parts[2].length == 2) "20${parts[2]}" else parts[2]
            "$year-$month-$day"
        }

        2 -> {
            val month = parts[0].padStart(2, '0')
            val year = if(parts[1].length == 2) "20${parts[1]}" else parts[1]
            "$year-$month-01"
        }

        else -> raw
    }
}
