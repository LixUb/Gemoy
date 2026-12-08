package com.rayy.gemoy.ui

import com.rayy.gemoy.data.SensorType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val idLocale: Locale = Locale.forLanguageTag("id-ID")

fun formatNumber(value: Double, decimals: Int): String =
    String.format(idLocale, "%.${decimals}f", value)

private fun SensorType.decimals(): Int = when (this) {
    SensorType.AIR_TEMP, SensorType.SOIL_TEMP -> 1
    else -> 0
}

fun SensorType.formatValue(value: Double): String = formatNumber(value, decimals())

/** Contoh: "68%", "28,5°C", "45 mm". */
fun SensorType.withUnit(value: Double): String =
    if (this == SensorType.RAINFALL) "${formatValue(value)} mm" else "${formatValue(value)}$unit"

fun SensorType.idealRangeText(): String =
    "${optLow.toInt()}–${optHigh.toInt()} ${if (this == SensorType.RAINFALL) "mm" else unit}"

fun formatTime(millis: Long): String =
    SimpleDateFormat("HH:mm", idLocale).format(Date(millis))

fun formatDayMonth(millis: Long): String =
    SimpleDateFormat("d MMM", idLocale).format(Date(millis))

fun formatDayName(millis: Long): String =
    SimpleDateFormat("EEE", idLocale).format(Date(millis))

fun greeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 4..10 -> "Selamat pagi"
        in 11..14 -> "Selamat siang"
        in 15..17 -> "Selamat sore"
        else -> "Selamat malam"
    }
}

/** Contoh: "1,25 ha" atau "0,08 ha (800 m²)" untuk petak kecil. */
fun formatArea(squareMeters: Double): String {
    val ha = squareMeters / 10_000.0
    return if (ha >= 1.0) "${formatNumber(ha, 2)} ha"
    else "${formatNumber(ha, 2)} ha (${formatNumber(squareMeters, 0)} m²)"
}

fun formatLength(meters: Double): String =
    if (meters >= 1000) "${formatNumber(meters / 1000, 2)} km" else "${formatNumber(meters, 0)} m"
