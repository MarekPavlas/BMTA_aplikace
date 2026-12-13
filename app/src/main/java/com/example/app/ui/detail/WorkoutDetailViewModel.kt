package com.example.app.ui.detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app.data.local.WorkoutWithSport
import com.example.app.data.repository.WorkoutRepository
import com.example.app.ui.navigation.Routes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WorkoutDetailUiState(
    val workout: WorkoutWithSport? = null,
    val isLoading: Boolean = true
)

class WorkoutDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val workoutRepository: WorkoutRepository
) : ViewModel() {

    private val workoutId: Long = checkNotNull(savedStateHandle.get<Long>(Routes.ARG_WORKOUT_ID))

    val uiState: StateFlow<WorkoutDetailUiState> = workoutRepository.observeWorkout(workoutId)
        .map { WorkoutDetailUiState(workout = it, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WorkoutDetailUiState()
        )

    var isDeleted by mutableStateOf(false)
        private set

    fun delete() {
        viewModelScope.launch {
            workoutRepository.deleteById(workoutId)
            isDeleted = true
        }
    }
}
