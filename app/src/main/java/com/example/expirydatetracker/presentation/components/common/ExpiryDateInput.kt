package com.example.expirydatetracker.presentation.components.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.annotation.StringRes
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import com.example.expirydatetracker.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter

enum class ExpiryInputMode(@StringRes val labelRes: Int) {
    DATE(R.string.date_mode_date),
    DAYS_FROM_TODAY(R.string.date_mode_days_from_today),
    DATE_PLUS_DAYS(R.string.date_mode_date_plus_days)
}

private class DateMaskTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter { it.isDigit() }.take(8)

        val out = StringBuilder()

        digits.forEachIndexed { index, c ->
            out.append(c)
            if ((index == 1 || index == 3) && index != digits.lastIndex) {
                out.append('.')
            }
        }

        val offsetMapping = object : OffsetMapping {

            override fun originalToTransformed(offset: Int): Int {
                return when {
                    offset <= 2 -> offset
                    offset <= 4 -> offset + 1
                    else -> offset + 2
                }.coerceAtMost(out.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                return when {
                    offset <= 2 -> offset
                    offset <= 5 -> offset - 1
                    else -> offset - 2
                }.coerceIn(0, digits.length)
            }
        }

        return TransformedText(
            AnnotatedString(out.toString()),
            offsetMapping
        )
    }
}

private fun filterDateInput(input: String): String {
    val digits = input.filter { it.isDigit() }.take(8)

    val day = digits.take(2).toIntOrNull()
    val month = digits.drop(2).take(2).toIntOrNull()

    val corrected = StringBuilder(digits)

    // День
    if (day != null && corrected.length >= 2) {
        if (day == 0) corrected.replace(0, 2, "01")
        if (day > 31) corrected.replace(0, 2, "31")
    }

    // Месяц
    if (month != null && corrected.length >= 4) {
        val start = 2
        val end = 4
        if (month == 0) corrected.replace(start, end, "01")
        if (month > 12) corrected.replace(start, end, "12")
    }

    return corrected.toString()
}

private fun digitsToIsoDate(digits: String): String? {
    if (digits.length != 8) return null

    val day = digits.substring(0, 2).toIntOrNull() ?: return null
    val month = digits.substring(2, 4).toIntOrNull() ?: return null
    val year = digits.substring(4, 8).toIntOrNull() ?: return null

    return try {
        LocalDate.of(year, month, day)
            .format(DateTimeFormatter.ISO_LOCAL_DATE)
    } catch (e: Exception) {
        null
    }
}

private fun isoToDigits(isoDate: String): String {
    val parts = isoDate.split("-")
    if (parts.size != 3) return ""
    return parts[2] + parts[1] + parts[0]
}

private fun resolveBasePlusDays(baseDigits: String, daysStr: String): String? {
    val iso = digitsToIsoDate(baseDigits) ?: return null
    val baseDate = runCatching {
        LocalDate.parse(iso)
    }.getOrNull() ?: return null

    val days = daysStr.toLongOrNull() ?: return null

    return baseDate.plusDays(days)
        .format(DateTimeFormatter.ISO_LOCAL_DATE)
}

@Composable
fun ExpiryDateInput(
    initialDate: String,
    onDateResolved: (String) -> Unit
) {
    var mode by remember { mutableStateOf(ExpiryInputMode.DATE) }

    var dateDigits by remember(initialDate) { mutableStateOf(isoToDigits(initialDate)) }
    var baseDateDigits by remember { mutableStateOf("") }
    var daysText by remember { mutableStateOf("") }

    val dateMask = remember { DateMaskTransformation() }

    Column {

        Row {
            ExpiryInputMode.entries.forEach { inputMode ->
                FilterChip(
                    selected = mode == inputMode,
                    onClick = { mode = inputMode },
                    label = { Text(stringResource(inputMode.labelRes)) }
                )
                Spacer(Modifier.width(8.dp))
            }
        }

        Spacer(Modifier.height(8.dp))

        when (mode) {

            ExpiryInputMode.DATE -> {
                OutlinedTextField(
                    value = dateDigits,
                    onValueChange = { input ->
                        val filtered = filterDateInput(input)
                        dateDigits = filtered

                        digitsToIsoDate(filtered)?.let {
                            onDateResolved(it)
                        }
                    },
                    label = { Text(stringResource(R.string.label_expiry_date)) },
                    placeholder = { Text(stringResource(R.string.placeholder_date_pattern)) },
                    singleLine = true,
                    visualTransformation = dateMask,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            ExpiryInputMode.DAYS_FROM_TODAY -> {
                OutlinedTextField(
                    value = daysText,
                    onValueChange = { input ->
                        daysText = input

                        val days = input.toLongOrNull()
                        if (days != null) {
                            val resolved = LocalDate.now()
                                .plusDays(days)
                                .format(DateTimeFormatter.ISO_LOCAL_DATE)

                            dateDigits = isoToDigits(resolved)
                            onDateResolved(resolved)
                        }
                    },
                    label = { Text(stringResource(R.string.label_days_until_expiry)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            ExpiryInputMode.DATE_PLUS_DAYS -> {

                OutlinedTextField(
                    value = baseDateDigits,
                    onValueChange = { input ->
                        val filtered = filterDateInput(input)
                        baseDateDigits = filtered

                        resolveBasePlusDays(filtered, daysText)?.let {
                            dateDigits = isoToDigits(it)
                            onDateResolved(it)
                        }
                    },
                    label = { Text(stringResource(R.string.label_production_date)) },
                    placeholder = { Text(stringResource(R.string.placeholder_date_pattern)) },
                    singleLine = true,
                    visualTransformation = dateMask,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = daysText,
                    onValueChange = { input ->
                        daysText = input

                        resolveBasePlusDays(baseDateDigits, input)?.let {
                            dateDigits = isoToDigits(it)
                            onDateResolved(it)
                        }
                    },
                    label = { Text(stringResource(R.string.label_shelf_life_days)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}