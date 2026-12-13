package com.example.app.ui.edit

import com.example.app.data.local.WorkoutEntity
import com.example.app.ui.common.Format
import java.time.LocalDate

/** Hodnoty formuláře tak, jak je uživatel píše (textová pole jsou String). */
data class WorkoutForm(
    val sportId: Long? = null,
    val date: LocalDate = LocalDate.now(),
    val duration: String = "",
    val distance: String = "",
    val calories: String = "",
    val note: String = ""
)

data class FormErrors(
    val sport: String? = null,
    val date: String? = null,
    val duration: String? = null,
    val distance: String? = null,
    val calories: String? = null
) {
    val hasErrors: Boolean
        get() = listOf(sport, date, duration, distance, calories).any { it != null }
}

/**
 * Validace formuláře. Samostatná funkce, aby šla otestovat unit testem.
 * @param tracksDistance jestli zvolený sport měří vzdálenost
 */
fun validateWorkoutForm(
    form: WorkoutForm,
    tracksDistance: Boolean,
    today: LocalDate = LocalDate.now()
): FormErrors {
    val duration = form.duration.trim().toIntOrNull()
    val distanceText = form.distance.trim()
    val distance = Format.parseDecimal(distanceText)
    val caloriesText = form.calories.trim()
    val calories = caloriesText.toIntOrNull()

    return FormErrors(
        sport = if (form.sportId == null) "Vyber sport" else null,
        date = if (form.date.isAfter(today)) "Datum nemůže být v budoucnosti" else null,
        duration = when {
            duration == null || duration <= 0 -> "Zadej délku v minutách (celé číslo větší než 0)"
            duration > 24 * 60 -> "Trénink může trvat nejvýš 24 hodin"
            else -> null
        },
        distance = when {
            !tracksDistance || distanceText.isEmpty() -> null
            distance == null || distance < 0 -> "Zadej platnou vzdálenost, např. 5,2"
            distance > 1000 -> "Vzdálenost je nereálně velká"
            else -> null
        },
        calories = when {
            caloriesText.isEmpty() -> null
            calories == null || calories < 0 -> "Zadej kalorie jako celé číslo"
            calories > 20_000 -> "Hodnota je nereálně velká"
            else -> null
        }
    )
}

fun WorkoutEntity.toForm(): WorkoutForm = WorkoutForm(
    sportId = sportId,
    date = LocalDate.ofEpochDay(date),
    duration = durationMinutes.toString(),
    distance = distanceKm?.let { km ->
        if (km % 1.0 == 0.0) km.toLong().toString() else km.toString().replace('.', ',')
    } ?: "",
    calories = calories?.toString() ?: "",
    note = note
)

/** Převod validního formuláře na entitu pro uložení do databáze. */
fun WorkoutForm.toEntity(id: Long, tracksDistance: Boolean): WorkoutEntity = WorkoutEntity(
    id = id,
    sportId = requireNotNull(sportId),
    date = date.toEpochDay(),
    durationMinutes = duration.trim().toInt(),
    distanceKm = if (tracksDistance) Format.parseDecimal(distance) else null,
    calories = calories.trim().toIntOrNull(),
    note = note.trim()
)
