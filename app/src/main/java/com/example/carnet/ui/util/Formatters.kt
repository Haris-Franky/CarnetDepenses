package com.example.carnet.ui.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

private val symbols = DecimalFormatSymbols(Locale.FRANCE).apply {
    groupingSeparator = '\u00A0' // espace insécable
}

private val numberFormat
    get() = DecimalFormat("#,###", symbols)

fun formatAriary(amount: Long): String {
    val sign = if (amount < 0) "− " else ""
    return sign + numberFormat.format(abs(amount)) + " Ar"
}

fun formatSigned(amount: Long, isIncome: Boolean): String =
    (if (isIncome) "+ " else "− ") + formatAriary(amount)

fun formatDate(millis: Long): String =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.FRENCH))