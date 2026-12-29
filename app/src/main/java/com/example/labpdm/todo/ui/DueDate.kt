package com.example.labpdm.todo.ui

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

// the server stores due dates in UTC ("2026-12-04T15:30:00.000Z"); the user sees local time

private val utc: TimeZone get() = TimeZone.getTimeZone("UTC")

fun parseDueDate(dueDate: String?): Date? = dueDate?.let {
    runCatching { SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSX", Locale.US).parse(it) }.getOrNull()
}

fun formatDueDate(dueDate: String?): String {
    val date = parseDueDate(dueDate) ?: return dueDate ?: "-"
    return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(date)
}

private fun toIso(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        .apply { timeZone = utc }
        .format(Date(millis))

// the date picker works with midnight UTC of the chosen day
fun toPickerDate(date: Date): Long {
    val local = Calendar.getInstance().apply { time = date }
    return GregorianCalendar(utc).apply {
        clear()
        set(local[Calendar.YEAR], local[Calendar.MONTH], local[Calendar.DAY_OF_MONTH])
    }.timeInMillis
}

fun toDueDate(pickerDate: Long, hour: Int, minute: Int): String {
    val day = GregorianCalendar(utc).apply { timeInMillis = pickerDate }
    val local = Calendar.getInstance().apply {
        clear()
        set(day[Calendar.YEAR], day[Calendar.MONTH], day[Calendar.DAY_OF_MONTH], hour, minute)
    }
    return toIso(local.timeInMillis)
}
