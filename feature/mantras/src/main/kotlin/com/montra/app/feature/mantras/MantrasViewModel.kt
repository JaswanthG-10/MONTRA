package com.montra.app.feature.mantras

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.montra.app.core.domain.model.Habit
import com.montra.app.core.domain.model.Mantra
import com.montra.app.core.domain.repository.AchievementRepository
import com.montra.app.core.domain.repository.HabitRepository
import com.montra.app.core.domain.repository.MantraRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MantraHubUiState(
    val activeMantra: Mantra? = null,
    val mantras: List<Mantra> = emptyList(),
    val habits: List<Habit> = emptyList()
)

@HiltViewModel
class MantrasViewModel @Inject constructor(
    private val mantraRepository: MantraRepository,
    habitRepository: HabitRepository,
    private val achievementRepository: AchievementRepository
) : ViewModel() {

    val uiState: StateFlow<MantraHubUiState> = combine(
        mantraRepository.observeActiveHomeMantra(),
        mantraRepository.observeAllMantras(),
        habitRepository.observeActiveHabits()
    ) { active, all, habits ->
        MantraHubUiState(active, all, habits)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MantraHubUiState())

    fun setActiveOnHome(mantraId: Long) {
        viewModelScope.launch {
            mantraRepository.setActiveHomeMantra(mantraId)
            achievementRepository.unlockAchievement("mantra_keeper", System.currentTimeMillis())
        }
    }

    fun toggleFavorite(mantra: Mantra) {
        viewModelScope.launch {
            mantraRepository.saveMantra(mantra.copy(isFavorite = !mantra.isFavorite))
        }
    }

    fun linkToHabit(mantra: Mantra, habitId: Long?) {
        viewModelScope.launch {
            mantraRepository.saveMantra(mantra.copy(linkedHabitId = habitId))
        }
    }

    fun createCustomMantra(text: String, moodTag: String, setAsActive: Boolean) {
        if (text.isBlank()) return
        viewModelScope.launch {
            mantraRepository.saveMantra(
                Mantra(
                    text = text.trim(),
                    moodTag = moodTag.ifBlank { "Personal" },
                    isCustom = true,
                    isFavorite = true,
                    isActiveOnHome = setAsActive,
                    createdAtMs = System.currentTimeMillis()
                )
            )
            achievementRepository.unlockAchievement("mantra_keeper", System.currentTimeMillis())
        }
    }

    fun deleteCustom(mantraId: Long) {
        viewModelScope.launch { mantraRepository.deleteCustomMantra(mantraId) }
    }
}
