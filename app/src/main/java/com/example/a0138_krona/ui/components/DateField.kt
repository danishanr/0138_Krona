package com.example.a0138_krona.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.a0138_krona.util.formatDate
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

// Tanggal setelah hari ini tampil abu-abu dan tidak bisa dipilih.
@OptIn(ExperimentalMaterial3Api::class)
private object PastOrToday : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long) =
        utcTimeMillis <= LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    override fun isSelectableYear(year: Int) = year <= LocalDate.now().year
}

@Composable
fun DateField(
    label: String,
    value: LocalDate?,
    onValueChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    allowFuture: Boolean = false,
) {
    var isPickerOpen by rememberSaveable { mutableStateOf(false) }

    PickerField(
        label = label,
        value = value?.let(::formatDate).orEmpty(),
        icon = Icons.Outlined.CalendarMonth,
        enabled = enabled,
        onClick = { isPickerOpen = true },
        modifier = modifier,
    )

    if (isPickerOpen) {
        KronaDatePickerDialog(
            initialDate = value,
            allowFuture = allowFuture,
            onDateSelected = onValueChange,
            onDismiss = { isPickerOpen = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KronaDatePickerDialog(
    initialDate: LocalDate?,
    allowFuture: Boolean,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    // DatePicker menyimpan tanggal sebagai milidetik pada pukul 00.00 UTC.
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initialDate
            ?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli(),
        yearRange = 2000..2100, // sama dengan batas tanggal di backend
        selectableDates = if (allowFuture) DatePickerDefaults.AllDates else PastOrToday,
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = state.selectedDateMillis != null,
                onClick = {
                    state.selectedDateMillis?.let { millis ->
                        onDateSelected(
                            Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate(),
                        )
                    }
                    onDismiss()
                },
            ) {
                Text("Pilih")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    ) {
        DatePicker(state = state)
    }
}
