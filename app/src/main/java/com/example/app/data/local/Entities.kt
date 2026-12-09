package com.example.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Druh sportu (běh, kolo, posilovna…). */
@Entity(tableName = "sports")
data class SportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val emoji: String,
    /** Jestli má smysl u sportu zadávat vzdálenost (běh ano, posilovna ne). */
    val tracksDistance: Boolean
)

/** Jeden trénink. Vazba N:1 na [SportEntity]. */
@Entity(
    tableName = "workouts",
    foreignKeys = [
        ForeignKey(
            entity = SportEntity::class,
            parentColumns = ["id"],
            childColumns = ["sportId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("sportId"), Index("date")]
)
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sportId: Long,
    /** Datum tréninku jako epoch day (LocalDate.toEpochDay()). */
    val date: Long,
    val durationMinutes: Int,
    val distanceKm: Double?,
    val calories: Int?,
    val note: String
)
