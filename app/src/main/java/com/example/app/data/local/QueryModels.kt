package com.example.app.data.local

import androidx.room.Embedded
import androidx.room.Relation

/** Trénink spolu se sportem, ke kterému patří. */
data class WorkoutWithSport(
    @Embedded val workout: WorkoutEntity,
    @Relation(parentColumn = "sportId", entityColumn = "id")
    val sport: SportEntity
)
