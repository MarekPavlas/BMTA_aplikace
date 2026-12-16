package com.example.app.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.app.WorkoutApplication
import com.example.app.ui.detail.WorkoutDetailViewModel
import com.example.app.ui.edit.WorkoutEditViewModel
import com.example.app.ui.settings.SettingsViewModel
import com.example.app.ui.sports.SportsViewModel
import com.example.app.ui.stats.StatsViewModel
import com.example.app.ui.workouts.WorkoutListViewModel

/**
 * Továrna na všechny ViewModely v aplikaci. Repository bere
 * z [com.example.app.data.AppContainer] v [WorkoutApplication].
 */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            MainViewModel(app().container.settingsRepository)
        }
        initializer {
            WorkoutListViewModel(
                app().container.workoutRepository,
                app().container.sportRepository
            )
        }
        initializer {
            WorkoutDetailViewModel(
                createSavedStateHandle(),
                app().container.workoutRepository
            )
        }
        initializer {
            WorkoutEditViewModel(
                createSavedStateHandle(),
                app().container.workoutRepository,
                app().container.sportRepository
            )
        }
        initializer {
            StatsViewModel(
                app().container.workoutRepository,
                app().container.settingsRepository
            )
        }
        initializer {
            SportsViewModel(app().container.sportRepository)
        }
        initializer {
            SettingsViewModel(
                app().container.settingsRepository,
                app().container.workoutRepository
            )
        }
    }
}

private fun CreationExtras.app(): WorkoutApplication =
    this[AndroidViewModelFactory.APPLICATION_KEY] as WorkoutApplication
