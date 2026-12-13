package com.example.app.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app.data.local.PeriodSummary
import com.example.app.data.local.SportSummary
import com.example.app.data.local.WorkoutWithSport
import com.example.app.data.repository.WorkoutRepository
import com.example.app.data.settings.GoalType
import com.example.app.data.settings.SettingsRepository
import com.example.app.ui.common.PeriodFilter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

/** Plnění týdenního cíle. */
data class GoalProgress(
    val type: GoalType,
    val target: Int,
    val current: Double
) {
    val fraction: Float
        get() = if (target <= 0) 0f else (current / target).toFloat().coerceIn(0f, 1f)

    val isReached: Boolean get() = current >= target
}

data class PersonalRecords(
    val longest: WorkoutWithSport? = null,
    val farthest: WorkoutWithSport? = null,
    val mostCalories: WorkoutWithSport? = null
) {
    val isEmpty: Boolean get() = longest == null && farthest == null && mostCalories == null
}

data class StatsUiState(
    val period: PeriodFilter = PeriodFilter.WEEK,
    val summary: PeriodSummary = PeriodSummary(0, 0, 0.0, 0),
    val sportSummaries: List<SportSummary> = emptyList(),
    val goal: GoalProgress? = null,
    val records: PersonalRecords = PersonalRecords()
)

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel(
    workoutRepository: WorkoutRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val period = MutableStateFlow(PeriodFilter.WEEK)

    private val summary = period.flatMapLatest { workoutRepository.observeSummary(it.range()) }

    private val sportSummaries = period.flatMapLatest { workoutRepository.observeSportSummaries(it.range()) }

    /** Cíl se vždy počítá pro aktuální týden. */
    private val goal = combine(
        workoutRepository.observeSummary(PeriodFilter.WEEK.range()),
        settingsRepository.settings
    ) { week, settings ->
        GoalProgress(
            type = settings.goalType,
            target = settings.goalValue,
            current = when (settings.goalType) {
                GoalType.WORKOUTS -> week.workoutCount.toDouble()
                GoalType.MINUTES -> week.totalMinutes.toDouble()
                GoalType.KILOMETERS -> week.totalDistanceKm
            }
        )
    }

    private val records = combine(
        workoutRepository.observeLongest(),
        workoutRepository.observeFarthest(),
        workoutRepository.observeMostCalories()
    ) { longest, farthest, mostCalories ->
        PersonalRecords(longest, farthest, mostCalories)
    }

    val uiState: StateFlow<StatsUiState> = combine(
        period, summary, sportSummaries, goal, records
    ) { period, summary, sportSummaries, goal, records ->
        StatsUiState(period, summary, sportSummaries, goal, records)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState()
    )

    fun selectPeriod(value: PeriodFilter) {
        period.value = value
    }
}
