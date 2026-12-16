package com.example.app.data.local

import androidx.room.Embedded
import androidx.room.Relation

/** Trénink spolu se sportem, ke kterému patří. */
data class WorkoutWithSport(
    @Embedded val workout: WorkoutEntity,
    @Relation(parentColumn = "sportId", entityColumn = "id")
    val sport: SportEntity
)

/** Sport + počet tréninků, které k němu patří. */
data class SportWithCount(
    @Embedded val sport: SportEntity,
    val workoutCount: Int
)

/** Souhrn tréninků za zvolené období. */
data class PeriodSummary(
    val workoutCount: Int,
    val totalMinutes: Int,
    val totalDistanceKm: Double,
    val totalCalories: Int
)

/** Souhrn tréninků jednoho sportu za období. */
data class SportSummary(
    val sportId: Long,
    val name: String,
    val emoji: String,
    val workoutCount: Int,
    val totalMinutes: Int,
    val totalDistanceKm: Double
)
