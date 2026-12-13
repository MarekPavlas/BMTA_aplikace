package com.example.app.ui.edit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app.data.local.SportEntity
import com.example.app.data.repository.SportRepository
import com.example.app.data.repository.WorkoutRepository
import com.example.app.ui.navigation.Routes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel formuláře pro přidání i úpravu tréninku.
 * Stav formuláře je ve ViewModelu, takže přežije otočení displeje.
 */
class WorkoutEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val workoutRepository: WorkoutRepository,
    private val sportRepository: SportRepository
) : ViewModel() {

    private val workoutId: Long = savedStateHandle.get<Long>(Routes.ARG_WORKOUT_ID) ?: -1L

    val isEditMode: Boolean = workoutId > 0

    var form by mutableStateOf(WorkoutForm())
        private set

    var errors by mutableStateOf(FormErrors())
        private set

    var isLoading by mutableStateOf(isEditMode)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var isSaved by mutableStateOf(false)
        private set

    val sports: StateFlow<List<SportEntity>> = sportRepository.observeSports()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            if (isEditMode) {
                workoutRepository.getWorkout(workoutId)?.let { form = it.toForm() }
                isLoading = false
            } else if (form.sportId == null) {
                // Nový trénink – předvybereme první sport
                form = form.copy(sportId = sportRepository.getSports().firstOrNull()?.id)
            }
        }
    }

    fun updateForm(newForm: WorkoutForm) {
        form = newForm
        // Chyby po prvním pokusu o uložení průběžně přepočítáváme
        if (errors.hasErrors) {
            errors = validateWorkoutForm(newForm, tracksDistance(newForm.sportId))
        }
    }

    fun tracksDistance(sportId: Long?): Boolean =
        sports.value.firstOrNull { it.id == sportId }?.tracksDistance ?: false

    fun save() {
        if (isSaving) return
        viewModelScope.launch {
            val sport = form.sportId?.let { sportRepository.getSport(it) }
            val tracksDistance = sport?.tracksDistance ?: false
            val result = validateWorkoutForm(form, tracksDistance)
            errors = result
            if (result.hasErrors) return@launch

            isSaving = true
            val entity = form.toEntity(id = if (isEditMode) workoutId else 0, tracksDistance = tracksDistance)
            if (isEditMode) {
                workoutRepository.update(entity)
            } else {
                workoutRepository.insert(entity)
            }
            isSaving = false
            isSaved = true
        }
    }
}
