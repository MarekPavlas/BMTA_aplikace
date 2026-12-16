package com.example.app.ui.sports

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app.data.local.SportEntity
import com.example.app.data.local.SportWithCount
import com.example.app.data.repository.SportRepository
import com.example.app.ui.common.Format
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Stav dialogu pro přidání / úpravu sportu. id == 0 → nový sport. */
data class SportDialogState(
    val id: Long = 0,
    val name: String = "",
    val emoji: String = SPORT_EMOJIS.first(),
    val tracksDistance: Boolean = true,
    val nameError: String? = null
) {
    val isNew: Boolean get() = id == 0L
}

val SPORT_EMOJIS = listOf(
    "🏃", "🚴", "🏋️", "🏊", "🚶", "🧘", "⚽", "🏀", "🎾", "🏐",
    "⛷️", "🥾", "🧗", "🏓", "🥊", "🛼", "🏒", "🤸", "🚣", "🏅"
)

class SportsViewModel(private val sportRepository: SportRepository) : ViewModel() {

    val sports: StateFlow<List<SportWithCount>> = sportRepository.observeSportsWithCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** null = dialog je zavřený. Ve ViewModelu, aby přežil otočení. */
    var dialog by mutableStateOf<SportDialogState?>(null)
        private set

    /** Zpráva pro snackbar. */
    var message by mutableStateOf<String?>(null)
        private set

    fun startAdd() {
        dialog = SportDialogState()
    }

    fun startEdit(sport: SportEntity) {
        dialog = SportDialogState(
            id = sport.id,
            name = sport.name,
            emoji = sport.emoji,
            tracksDistance = sport.tracksDistance
        )
    }

    fun updateDialog(state: SportDialogState) {
        dialog = state.copy(nameError = null)
    }

    fun dismissDialog() {
        dialog = null
    }

    fun saveDialog() {
        val state = dialog ?: return
        val name = state.name.trim()
        val duplicate = sports.value.any {
            it.sport.id != state.id && it.sport.name.equals(name, ignoreCase = true)
        }
        val error = when {
            name.isEmpty() -> "Zadej název sportu"
            name.length > 30 -> "Název může mít nejvýš 30 znaků"
            duplicate -> "Sport s tímto názvem už existuje"
            else -> null
        }
        if (error != null) {
            dialog = state.copy(nameError = error)
            return
        }

        viewModelScope.launch {
            val sport = SportEntity(
                id = state.id,
                name = name,
                emoji = state.emoji,
                tracksDistance = state.tracksDistance
            )
            if (state.isNew) sportRepository.insert(sport) else sportRepository.update(sport)
            dialog = null
        }
    }

    fun delete(item: SportWithCount) {
        if (item.workoutCount > 0) {
            message = "Sport „${item.sport.name}“ nelze smazat – má ${Format.workoutCount(item.workoutCount)}."
            return
        }
        viewModelScope.launch {
            sportRepository.delete(item.sport)
            message = "Sport „${item.sport.name}“ byl smazán."
        }
    }

    fun messageShown() {
        message = null
    }
}
