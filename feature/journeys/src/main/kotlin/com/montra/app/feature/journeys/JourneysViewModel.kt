package com.montra.app.feature.journeys

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.montra.app.core.domain.model.*
import com.montra.app.core.domain.repository.AchievementRepository
import com.montra.app.core.domain.repository.BillingRepository
import com.montra.app.core.domain.repository.ChallengeRepository
import com.montra.app.core.domain.repository.PremiumEntitlement
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class JourneysUiState(
    val challenges: List<Challenge> = emptyList(),
    val progressById: Map<String, ChallengeProgress> = emptyMap(),
    val isPremium: Boolean = false
)

data class JourneyDetailUiState(
    val challenge: Challenge? = null,
    val days: List<ChallengeDay> = emptyList(),
    val progress: ChallengeProgress? = null,
    val selectedDay: Int = 1,
    val showCompletionBadgeDialog: Boolean = false
)

@HiltViewModel
class JourneysViewModel @Inject constructor(
    private val challengeRepository: ChallengeRepository,
    private val achievementRepository: AchievementRepository,
    billingRepository: BillingRepository
) : ViewModel() {

    val uiState: StateFlow<JourneysUiState> = combine(
        challengeRepository.observeChallenges(),
        challengeRepository.observeAllProgress(),
        billingRepository.entitlement
    ) { challenges, progress, entitlement ->
        JourneysUiState(
            challenges = challenges,
            progressById = progress.associateBy { it.challengeId },
            isPremium = entitlement is PremiumEntitlement.Premium
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), JourneysUiState())

    private val selectedDayOverride = MutableStateFlow<Int?>(null)
    private val badgeDialogVisible = MutableStateFlow(false)

    fun observeDetail(challengeId: String): Flow<JourneyDetailUiState> = combine(
        challengeRepository.observeChallenges(),
        challengeRepository.observeDays(challengeId),
        challengeRepository.observeProgress(challengeId),
        selectedDayOverride,
        badgeDialogVisible
    ) { challenges, days, progress, dayOverride, showBadge ->
        val challenge = challenges.firstOrNull { it.id == challengeId }
        val activeDay = dayOverride ?: (progress?.currentDay ?: 1)
        JourneyDetailUiState(
            challenge = challenge,
            days = days,
            progress = progress,
            selectedDay = activeDay.coerceIn(1, 30),
            showCompletionBadgeDialog = showBadge
        )
    }

    fun selectDay(day: Int) {
        selectedDayOverride.value = day.coerceIn(1, 30)
    }

    fun startOrContinue(challengeId: String) {
        viewModelScope.launch {
            challengeRepository.startOrContinue(challengeId, LocalDate.now())
        }
    }

    fun toggleTask(challengeId: String, dayNumber: Int, taskIndex: Int) {
        viewModelScope.launch {
            challengeRepository.startOrContinue(challengeId, LocalDate.now())
            challengeRepository.toggleDayTask(challengeId, dayNumber, taskIndex)
        }
    }

    fun completeDay(challengeId: String, dayNumber: Int) {
        viewModelScope.launch {
            val finished = challengeRepository.completeDay(challengeId, dayNumber, LocalDate.now())
            selectedDayOverride.value = null
            if (finished) {
                achievementRepository.unlockAchievement("first_journey", System.currentTimeMillis())
                badgeDialogVisible.value = true
            }
        }
    }

    fun restart(challengeId: String) {
        viewModelScope.launch {
            challengeRepository.restartChallenge(challengeId, LocalDate.now())
            selectedDayOverride.value = 1
        }
    }

    fun dismissBadgeDialog() {
        badgeDialogVisible.value = false
    }
}
