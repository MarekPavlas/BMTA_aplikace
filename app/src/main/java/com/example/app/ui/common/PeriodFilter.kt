package com.example.app.ui.common

import com.example.app.data.DayRange
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** Časové období pro filtrování seznamu a statistik. Týden začíná pondělím. */
enum class PeriodFilter(val label: String) {
    ALL("Vše"),
    WEEK("Tento týden"),
    MONTH("Tento měsíc"),
    YEAR("Tento rok");

    fun range(today: LocalDate = LocalDate.now()): DayRange = when (this) {
        ALL -> DayRange(Long.MIN_VALUE, Long.MAX_VALUE)
        WEEK -> {
            val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            DayRange(monday.toEpochDay(), monday.plusDays(6).toEpochDay())
        }
        MONTH -> DayRange(
            today.withDayOfMonth(1).toEpochDay(),
            today.with(TemporalAdjusters.lastDayOfMonth()).toEpochDay()
        )
        YEAR -> DayRange(
            today.withDayOfYear(1).toEpochDay(),
            today.with(TemporalAdjusters.lastDayOfYear()).toEpochDay()
        )
    }
}
