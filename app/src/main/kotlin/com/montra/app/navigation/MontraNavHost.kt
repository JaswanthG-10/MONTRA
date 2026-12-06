package com.montra.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import androidx.navigation.toRoute
import com.montra.app.feature.focus.FocusScreen
import com.montra.app.feature.habits.HabitDetailScreen
import com.montra.app.feature.habits.HabitEditorScreen
import com.montra.app.feature.habits.PresetLibraryScreen
import com.montra.app.feature.journeys.JourneyDetailScreen
import com.montra.app.feature.journeys.JourneysScreen
import com.montra.app.feature.mantras.MantraHubScreen
import com.montra.app.feature.settings.SettingsScreen
import com.montra.app.feature.stats.StatsScreen
import com.montra.app.feature.tasks.TasksScreen
import com.montra.app.feature.today.TodayScreen
import com.montra.app.onboarding.OnboardingScreen
import com.montra.app.onboarding.PaywallScreen
import com.montra.app.onboarding.PrivacyPolicyScreen

private data class TopTab(
    val label: String,
    val icon: ImageVector,
    val route: Any
)

private val topTabs = listOf(
    TopTab("Today", Icons.Rounded.Today, TodayRoute),
    TopTab("Journeys", Icons.Rounded.Explore, JourneysRoute),
    TopTab("Focus", Icons.Rounded.Timer, FocusRoute()),
    TopTab("Tasks", Icons.Rounded.CheckBox, TasksRoute),
    TopTab("Stats", Icons.Rounded.BarChart, StatsRoute)
)

@Composable
fun MontraNavHost(
    hasCompletedOnboarding: Boolean,
    onCompleteOnboarding: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination

    val showBottomBar = currentDest != null && (
        currentDest.hasRoute<TodayRoute>() ||
            currentDest.hasRoute<JourneysRoute>() ||
            currentDest.hasRoute<FocusRoute>() ||
            currentDest.hasRoute<TasksRoute>() ||
            currentDest.hasRoute<StatsRoute>()
        )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    topTabs.forEach { tab ->
                        val selected = when (tab.route) {
                            is TodayRoute -> currentDest?.hasRoute<TodayRoute>() == true
                            is JourneysRoute -> currentDest?.hasRoute<JourneysRoute>() == true
                            is FocusRoute -> currentDest?.hasRoute<FocusRoute>() == true
                            is TasksRoute -> currentDest?.hasRoute<TasksRoute>() == true
                            is StatsRoute -> currentDest?.hasRoute<StatsRoute>() == true
                            else -> false
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (hasCompletedOnboarding) TodayRoute else OnboardingRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<OnboardingRoute> {
                OnboardingScreen(
                    onFinish = {
                        onCompleteOnboarding()
                        navController.navigate(TodayRoute) {
                            popUpTo<OnboardingRoute> { inclusive = true }
                        }
                    }
                )
            }
            composable<TodayRoute> {
                TodayScreen(
                    onAddHabit = { navController.navigate(PresetLibraryRoute) },
                    onEditHabit = { id -> navController.navigate(HabitEditorRoute(habitId = id)) },
                    onOpenHabitDetail = { id -> navController.navigate(HabitDetailRoute(id)) },
                    onLaunchTimerForHabit = { id -> navController.navigate(FocusRoute(habitId = id)) },
                    onOpenMantraHub = { navController.navigate(MantraHubRoute) },
                    onOpenSettings = { navController.navigate(SettingsRoute) },
                    onOpenPaywall = { src -> navController.navigate(PaywallRoute(src)) }
                )
            }
            composable<JourneysRoute> {
                JourneysScreen(
                    onOpenJourney = { id -> navController.navigate(JourneyDetailRoute(id)) },
                    onOpenPaywall = { src -> navController.navigate(PaywallRoute(src)) }
                )
            }
            composable<FocusRoute> { entry ->
                val args = entry.toRoute<FocusRoute>()
                FocusScreen(
                    initialHabitId = args.habitId,
                    onOpenPaywall = { src -> navController.navigate(PaywallRoute(src)) }
                )
            }
            composable<TasksRoute> { TasksScreen() }
            composable<StatsRoute> {
                StatsScreen(
                    onOpenHabitDetail = { id -> navController.navigate(HabitDetailRoute(id)) },
                    onOpenSettings = { navController.navigate(SettingsRoute) }
                )
            }
            composable<PresetLibraryRoute> {
                PresetLibraryScreen(
                    onBack = { navController.popBackStack() },
                    onCreateCustom = { navController.navigate(HabitEditorRoute()) },
                    onCustomizePreset = { presetId -> navController.navigate(HabitEditorRoute(presetId = presetId)) },
                    onPresetQuickAdded = { navController.popBackStack(TodayRoute, inclusive = false) }
                )
            }
            composable<HabitEditorRoute> { entry ->
                val args = entry.toRoute<HabitEditorRoute>()
                HabitEditorScreen(
                    habitId = args.habitId,
                    presetId = args.presetId,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack(TodayRoute, inclusive = false) }
                )
            }
            composable<HabitDetailRoute> { entry ->
                val args = entry.toRoute<HabitDetailRoute>()
                HabitDetailScreen(
                    habitId = args.habitId,
                    onBack = { navController.popBackStack() },
                    onEdit = { id -> navController.navigate(HabitEditorRoute(habitId = id)) }
                )
            }
            composable<JourneyDetailRoute> { entry ->
                val args = entry.toRoute<JourneyDetailRoute>()
                JourneyDetailScreen(
                    challengeId = args.challengeId,
                    onBack = { navController.popBackStack() }
                )
            }
            composable<MantraHubRoute> {
                MantraHubScreen(onBack = { navController.popBackStack() })
            }
            composable<SettingsRoute> {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onOpenPaywall = { src -> navController.navigate(PaywallRoute(src)) },
                    onOpenPrivacyPolicy = { navController.navigate(PrivacyPolicyRoute) },
                    onDeletedAllData = {
                        navController.navigate(OnboardingRoute) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            composable<PaywallRoute> {
                PaywallScreen(
                    onBack = { navController.popBackStack() },
                    onOpenPrivacyPolicy = { navController.navigate(PrivacyPolicyRoute) }
                )
            }
            composable<PrivacyPolicyRoute> {
                PrivacyPolicyScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
