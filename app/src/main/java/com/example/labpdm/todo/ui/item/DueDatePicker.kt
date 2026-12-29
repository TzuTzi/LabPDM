package com.example.labpdm.todo.ui.item

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.labpdm.todo.ui.parseDueDate
import com.example.labpdm.todo.ui.toDueDate
import com.example.labpdm.todo.ui.toPickerDate
import java.util.Calendar
import java.util.Date

// asks for the day first, then for the time
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DueDatePicker(dueDate: String?, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    val initial = parseDueDate(dueDate) ?: Date()
    val initialTime = Calendar.getInstance().apply { time = initial }
    val dateState = rememberDatePickerState(initialSelectedDateMillis = toPickerDate(initial))
    val timeState = rememberTimePickerState(
        initialHour = initialTime[Calendar.HOUR_OF_DAY],
        initialMinute = initialTime[Calendar.MINUTE],
        is24Hour = true
    )
    var pickingTime by rememberSaveable { mutableStateOf(false) }

    if (!pickingTime) {
        DatePickerDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(
                    enabled = dateState.selectedDateMillis != null,
                    onClick = { pickingTime = true }
                ) { Text("Next") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
        ) { DatePicker(state = dateState) }
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let {
                        onPick(toDueDate(it, timeState.hour, timeState.minute))
                    }
                    onDismiss()
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
            text = { TimePicker(state = timeState) }
        )
    }
}
