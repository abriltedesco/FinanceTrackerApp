package com.financetracker.ui.carga

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.financetracker.R
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

/** Primero se elige el día (sin días futuros) y después la hora. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorFecha(value: Long, onSelect: (Long) -> Unit, onDismiss: () -> Unit) {
    val zone = ZoneId.systemDefault()
    val current = Instant.ofEpochMilli(value).atZone(zone)
    var day by remember { mutableStateOf<LocalDate?>(null) }

    // El calendario de Material trabaja con la medianoche UTC de cada día.
    val today = LocalDate.now(zone)
    val dateState = rememberDatePickerState(
        initialSelectedDateMillis = current.toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) =
                utcTimeMillis <= today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

            override fun isSelectableYear(year: Int) = year <= today.year
        },
    )
    val timeState = rememberTimePickerState(current.hour, current.minute, is24Hour = true)
    val cancel = @Composable { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancelar)) } }

    val selectedDay = day
    if (selectedDay == null) {
        DatePickerDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(
                    onClick = {
                        dateState.selectedDateMillis?.let {
                            day = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                        }
                    },
                ) { Text(stringResource(R.string.aceptar)) }
            },
            dismissButton = cancel,
        ) {
            DatePicker(dateState)
        }
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(
                    onClick = {
                        val time = LocalTime.of(timeState.hour, timeState.minute)
                        onSelect(selectedDay.atTime(time).atZone(zone).toInstant().toEpochMilli())
                    },
                ) { Text(stringResource(R.string.aceptar)) }
            },
            dismissButton = cancel,
            text = { TimePicker(timeState) },
        )
    }
}
