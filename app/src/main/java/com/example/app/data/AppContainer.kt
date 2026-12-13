package com.example.app.data

import android.content.Context
import com.example.app.data.local.AppDatabase
import com.example.app.data.repository.SportRepository
import com.example.app.data.repository.WorkoutRepository
import com.example.app.data.settings.SettingsRepository

/**
 * Jednoduchý DI kontejner. Vytváří databázi a repository jen jednou
 * pro celou aplikaci (lazy).
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val database: AppDatabase by lazy { AppDatabase.getDatabase(appContext) }

    val workoutRepository: WorkoutRepository by lazy {
        WorkoutRepository(database.workoutDao(), database.sportDao())
    }

    val sportRepository: SportRepository by lazy {
        SportRepository(database.sportDao())
    }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(appContext)
    }
}
