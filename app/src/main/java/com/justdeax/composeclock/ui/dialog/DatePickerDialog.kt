package com.justdeax.composeclock.ui.dialog

import android.content.Context
import android.text.format.DateFormat
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.justdeax.composeclock.R
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerDialog(
    timeInMinutes: Int,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val minSelectableDate = remember(timeInMinutes) {
        val now = LocalTime.now()
        val alarmTime = LocalTime.of(timeInMinutes / 60, timeInMinutes % 60)

        if (now.isAfter(alarmTime)) {
            LocalDate.now().plusDays(1)
        } else {
            LocalDate.now()
        }
    }

    val minDateUtcMillis = remember(minSelectableDate) {
        minSelectableDate
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = minDateUtcMillis,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis >= minDateUtcMillis
            }
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val selectedDate = java.time.Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                        onDateSelected(selectedDate)
                    }
                    onDismiss()
                },
                enabled = datePickerState.selectedDateMillis != null
            ) {
                Text(stringResource(R.string.apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dismiss))
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

fun getFormattedStringFromDate(context: Context, date: LocalDate?, isNamedDate: Boolean): String {
    if (date == null) return context.getString(R.string.not_scheduled)

    val today = LocalDate.now()
    return when {
        isNamedDate && date.isEqual(today) -> context.getString(R.string.today)
        isNamedDate && date.isEqual(today.plusDays(1)) -> context.getString(R.string.tomorrow)
        else -> {
            val currentLocale = Locale.getDefault()
            val pattern = DateFormat.getBestDateTimePattern(currentLocale, "MMMMd")
            val formatter = DateTimeFormatter.ofPattern(pattern, currentLocale)

            date.format(formatter)
        }
    }
}
