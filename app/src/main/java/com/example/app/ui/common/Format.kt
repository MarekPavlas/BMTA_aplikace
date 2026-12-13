package com.example.app.ui.common

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/** Pomocné funkce pro formátování hodnot do češtiny. */
object Format {

    private val czech: Locale = Locale.forLanguageTag("cs-CZ")
    private val dateFormatter = DateTimeFormatter.ofPattern("d. M. yyyy", czech)
    private val longDateFormatter = DateTimeFormatter.ofPattern("EEEE d. M. yyyy", czech)

    fun date(epochDay: Long): String = date(LocalDate.ofEpochDay(epochDay))

    fun date(date: LocalDate): String = date.format(dateFormatter)

    /** Např. "Sobota 6. 12. 2026". */
    fun longDate(epochDay: Long): String =
        LocalDate.ofEpochDay(epochDay)
            .format(longDateFormatter)
            .replaceFirstChar { it.titlecase(czech) }

    /** 45 → "45 min", 60 → "1 h", 85 → "1 h 25 min". */
    fun duration(minutes: Int): String {
        val hours = minutes / 60
        val rest = minutes % 60
        return when {
            hours == 0 -> "$rest min"
            rest == 0 -> "$hours h"
            else -> "$hours h $rest min"
        }
    }

    fun number(value: Double, maxDecimals: Int = 1): String =
        NumberFormat.getNumberInstance(czech).apply {
            maximumFractionDigits = maxDecimals
            minimumFractionDigits = 0
        }.format(value)

    fun distance(km: Double): String = "${number(km, 2)} km"

    /** Tempo v min/km, např. "5:30 min/km". */
    fun pace(minutes: Int, km: Double): String? {
        if (minutes <= 0 || km <= 0.0) return null
        val secondsPerKm = (minutes * 60 / km).roundToInt()
        return "%d:%02d min/km".format(Locale.ROOT, secondsPerKm / 60, secondsPerKm % 60)
    }

    /** Průměrná rychlost v km/h. */
    fun speed(minutes: Int, km: Double): String? {
        if (minutes <= 0 || km <= 0.0) return null
        return "${number(km / (minutes / 60.0), 1)} km/h"
    }

    /** České skloňování: 1 trénink, 2–4 tréninky, 5+ tréninků. */
    fun workoutCount(count: Int): String = "$count " + when {
        count == 1 -> "trénink"
        count in 2..4 -> "tréninky"
        else -> "tréninků"
    }

    /** Přijme desetinnou čárku i tečku: "5,2" i "5.2" → 5.2. */
    fun parseDecimal(input: String): Double? = input.trim().replace(',', '.').toDoubleOrNull()
}
