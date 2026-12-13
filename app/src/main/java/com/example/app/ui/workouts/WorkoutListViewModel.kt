package com.example.app.ui.workouts

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app.data.local.SportEntity
import com.example.app.data.local.WorkoutWithSport
import com.example.app.data.repository.SportRepository
import com.example.app.data.repository.WorkoutRepository
import com.example.app.ui.common.PeriodFilter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WorkoutListUiState(
    val workouts: List<WorkoutWithSport> = emptyList(),
    val sports: List<SportEntity> = emptyList(),
    val sportFilter: Long? = null,
    val period: PeriodFilter = PeriodFilter.ALL,
    val selectedWorkout: WorkoutWithSport? = null,
    val isLoading: Boolean = true
) {
    val totalMinutes: Int get() = workouts.sumOf { it.workout.durationMinutes }
}

private data class ListFilters(
    val query: String,
    val sportId: Long?,
    val period: PeriodFilter
)

@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutListViewModel(
    private val workoutRepository: WorkoutRepository,
    sportRepository: SportRepository
) : ViewModel() {

    /** Text ve vyhledávání – Compose state kvůli plynulému psaní do TextFieldu. */
    var query by mutableStateOf("")
        private set

    private val sportFilter = MutableStateFlow<Long?>(null)
    private val period = MutableStateFlow(PeriodFilter.ALL)
    private val selectedId = MutableStateFlow<Long?>(null)

    private val filters = combine(snapshotFlow { query }, sportFilter, period) { q, s, p ->
        ListFilters(q.trim(), s, p)
    }

    private val workouts = filters.flatMapLatest { f ->
        workoutRepository.observeWorkouts(f.query, f.sportId, f.period.range())
    }

    private val selectedWorkout = selectedId.flatMapLatest { id ->
        if (id == null) flowOf(null) else workoutRepository.observeWorkout(id)
    }

    val uiState: StateFlow<WorkoutListUiState> = combine(
        workouts,
        sportRepository.observeSports(),
        sportFilter,
        period,
        selectedWorkout
    ) { workouts, sports, sportFilter, period, selected ->
        WorkoutListUiState(
            workouts = workouts,
            sports = sports,
            sportFilter = sportFilter,
            period = period,
            selectedWorkout = selected,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WorkoutListUiState()
    )

    val hasActiveFilters: Boolean
        get() = query.isNotBlank() || sportFilter.value != null || period.value != PeriodFilter.ALL

    fun onQueryChange(value: String) {
        query = value
    }

    fun onSportFilterChange(sportId: Long?) {
        sportFilter.value = sportId
    }

    fun onPeriodChange(value: PeriodFilter) {
        period.value = value
    }

    fun clearFilters() {
        query = ""
        sportFilter.value = null
        period.value = PeriodFilter.ALL
    }

    /** Výběr tréninku pro detail vedle seznamu (na šířku). */
    fun selectWorkout(id: Long) {
        selectedId.value = id
    }

    fun deleteSelected() {
        val id = selectedId.value ?: return
        viewModelScope.launch {
            workoutRepository.deleteById(id)
            selectedId.value = null
        }
    }
}
