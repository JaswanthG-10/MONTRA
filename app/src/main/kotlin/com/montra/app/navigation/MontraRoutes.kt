package com.montra.app.navigation

import kotlinx.serialization.Serializable

@Serializable data object WelcomeRoute
@Serializable data object OnboardingNameRoute
@Serializable data object OnboardingTargetRoute
@Serializable data object OnboardingGoalsRoute
@Serializable data object TodayRoute
@Serializable data object JourneysRoute
@Serializable data class FocusRoute(val habitId: Long? = null)
@Serializable data object TasksRoute
@Serializable data object StatsRoute
@Serializable data object AchievementsRoute

@Serializable data object PresetLibraryRoute
@Serializable data class HabitEditorRoute(val habitId: Long? = null, val presetId: String? = null)
@Serializable data class HabitDetailRoute(val habitId: Long)
@Serializable data class JourneyDetailRoute(val challengeId: String)
@Serializable data object MantraHubRoute
@Serializable data object SettingsRoute
@Serializable data object PrivacyPolicyRoute
