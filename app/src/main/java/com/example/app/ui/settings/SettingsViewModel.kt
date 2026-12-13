package com.example.app.ui.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app.data.repository.WorkoutRepository
import com.example.app.data.settings.AppSettings
import com.example.app.data.settings.GoalType
import com.example.app.data.settings.SettingsRepository
import com.example.app.data.settings.ThemeMode
import com.example.app.ui.common.Format
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val workoutRepository: WorkoutRepository
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    var message by mutableStateOf<String?>(null)
        private set

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setGoalType(type: GoalType) {
        if (type == settings.value.goalType) return
        viewModelScope.launch { settingsRepository.setGoal(type, type.defaultValue) }
    }

    /** Zvýší (+1) nebo sníží (-1) cíl o krok daného typu cíle. */
    fun changeGoalValue(direction: Int) {
        val current = settings.value
        val type = current.goalType
        val newValue = (current.goalValue + direction * type.step).coerceIn(type.step, type.maxValue)
        viewModelScope.launch { settingsRepository.setGoal(type, newValue) }
    }

    fun addDemoData() {
        viewModelScope.launch {
            val count = workoutRepository.insertDemoData(LocalDate.now())
            message = if (count > 0) "Přidáno ${Format.workoutCount(count)}." else "Nejdřív přidej aspoň jeden sport."
        }
    }

    fun deleteAllWorkouts() {
        viewModelScope.launch {
            workoutRepository.deleteAll()
            message = "Všechny tréninky byly smazány."
        }
    }

    fun messageShown() {
        message = null
    }
}
