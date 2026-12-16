package com.montra.app.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import androidx.navigation.toRoute
import com.montra.app.core.designsystem.components.MontraBrandLogo
import com.montra.app.core.designsystem.components.MontraLogoVariant
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.designsystem.theme.MontraTextStyles
import com.montra.app.core.domain.model.UserSettings
import com.montra.app.core.ui.LocalStrings
import com.montra.app.feature.focus.FocusScreen
import com.montra.app.feature.habits.HabitDetailScreen
import com.montra.app.feature.habits.HabitEditorScreen
import com.montra.app.feature.habits.PresetLibraryScreen
import com.montra.app.feature.journeys.JourneyDetailScreen
import com.montra.app.feature.journeys.JourneysScreen
import com.montra.app.feature.mantras.MantraHubScreen
import com.montra.app.feature.settings.SettingsScreen
import com.montra.app.feature.stats.AchievementsScreen
import com.montra.app.feature.stats.StatsScreen
import com.montra.app.feature.tasks.TasksScreen
import com.montra.app.feature.today.TodayScreen
import com.montra.app.onboarding.OnboardingGoalsScreen
import com.montra.app.onboarding.OnboardingNameScreen
import com.montra.app.onboarding.OnboardingTargetScreen
import com.montra.app.onboarding.PrivacyPolicyScreen
import com.montra.app.onboarding.WelcomeScreen

private data class NavSlot(
    val label: String,
    val icon: ImageVector,
    val route: Any
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MontraNavHost(
    settings: UserSettings,
    isSettingsLoaded: Boolean,
    isSavingOnboarding: Boolean,
    onWelcomeCompleted: () -> Unit,
    onSaveOnboardingName: (String, onSaved: () -> Unit) -> Unit,
    onSaveOnboardingTargets: (Set<String>, onSaved: () -> Unit) -> Unit,
    onCompleteOnboardingGoals: (Set<String>, onSaved: () -> Unit) -> Unit
) {
    val s = LocalStrings.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    var showQuickAddSheet by remember { mutableStateOf(false) }
    var openNewTaskSignal by remember { mutableIntStateOf(0) }

    val leftTabs = remember(s) {
        listOf(
            NavSlot(s.navHome, Icons.Rounded.Home, TodayRoute),
            NavSlot(s.navJourneys, Icons.Rounded.Explore, JourneysRoute)
        )
    }
    val rightTabs = remember(s) {
        listOf(
            NavSlot(s.navFocus, Icons.Rounded.Timer, FocusRoute()),
            NavSlot(s.navStats, Icons.Rounded.BarChart, StatsRoute)
        )
    }

    val showChrome = currentDest != null && (
        currentDest.hasRoute<TodayRoute>() ||
            currentDest.hasRoute<JourneysRoute>() ||
            currentDest.hasRoute<FocusRoute>() ||
            currentDest.hasRoute<TasksRoute>() ||
            currentDest.hasRoute<StatsRoute>() ||
            currentDest.hasRoute<AchievementsRoute>()
        )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 640.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (showChrome && useRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    header = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            MontraBrandLogo(
                                variant = MontraLogoVariant.Full,
                                cornerRadius = 14.dp,
                                shadowElevation = 2.dp,
                                modifier = Modifier.size(54.dp)
                            )
                            FloatingActionButton(
                                onClick = { showQuickAddSheet = true },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                shape = CircleShape
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = s.quickAddDesc)
                            }
                        }
                    }
                ) {
                    (leftTabs + rightTabs).forEach { tab ->
                        val selected = isTabSelected(currentDest, tab.route)
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTab(navController, tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                NavHost(
                    navController = navController,
                    startDestination = WelcomeRoute,
                    enterTransition = { fadeIn(animationSpec = tween(220)) },
                    exitTransition = { fadeOut(animationSpec = tween(180)) },
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    composable<WelcomeRoute> {
                        WelcomeScreen(
                            isSettingsLoaded = isSettingsLoaded,
                            onWelcomeComplete = {
                                onWelcomeCompleted()
                                val target = when {
                                    settings.hasCompletedOnboarding -> TodayRoute
                                    settings.hasEnteredName && settings.displayName.isNotBlank() && settings.onboardingTargets.isNotEmpty() -> OnboardingGoalsRoute
                                    settings.hasEnteredName && settings.displayName.isNotBlank() -> OnboardingTargetRoute
                                    else -> OnboardingNameRoute
                                }
                                navController.navigate(target) {
                                    popUpTo<WelcomeRoute> { inclusive = true }
                                }
                            }
                        )
                    }
                    composable<OnboardingNameRoute> {
                        OnboardingNameScreen(
                            initialName = settings.displayName,
                            isSaving = isSavingOnboarding,
                            onSubmitName = { enteredName ->
                                onSaveOnboardingName(enteredName) {
                                    navController.navigate(OnboardingTargetRoute)
                                }
                            }
                        )
                    }
                    composable<OnboardingTargetRoute> {
                        OnboardingTargetScreen(
                            initialTargets = settings.onboardingTargets,
                            isSaving = isSavingOnboarding,
                            onBack = {
                                if (!navController.popBackStack()) {
                                    navController.navigate(OnboardingNameRoute) {
                                        popUpTo<OnboardingTargetRoute> { inclusive = true }
                                    }
                                }
                            },
                            onCompleteTargets = { targets ->
                                onSaveOnboardingTargets(targets) {
                                    navController.navigate(OnboardingGoalsRoute)
                                }
                            }
                        )
                    }
                    composable<OnboardingGoalsRoute> {
                        OnboardingGoalsScreen(
                            isSaving = isSavingOnboarding,
                            onBack = {
                                if (!navController.popBackStack()) {
                                    navController.navigate(OnboardingTargetRoute) {
                                        popUpTo<OnboardingGoalsRoute> { inclusive = true }
                                    }
                                }
                            },
                            onCompleteGoals = { goalKeys ->
                                onCompleteOnboardingGoals(goalKeys) {
                                    navController.navigate(TodayRoute) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            }
                        )
                    }
                    composable<TodayRoute> {
                        TodayScreen(
                            onAddHabit = { navController.navigate(PresetLibraryRoute) },
                            onEditHabit = { id -> navController.navigate(HabitEditorRoute(habitId = id)) },
                            onOpenHabitDetail = { id -> navController.navigate(HabitDetailRoute(id)) },
                            onLaunchTimerForHabit = { id ->
                                navigateTab(navController, FocusRoute(habitId = if (id > 0L) id else null))
                            },
                            onOpenMantraHub = { navController.navigate(MantraHubRoute) },
                            onOpenTasks = { navController.navigate(TasksRoute) },
                            onOpenStats = { navigateTab(navController, StatsRoute) },
                            onOpenJourneys = { navigateTab(navController, JourneysRoute) },
                            onOpenProfile = { navController.navigate(SettingsRoute) }
                        )
                    }
                    composable<JourneysRoute> {
                        JourneysScreen(
                            onOpenJourney = { id -> navController.navigate(JourneyDetailRoute(id)) }
                        )
                    }
                    composable<FocusRoute> { entry ->
                        val args = entry.toRoute<FocusRoute>()
                        FocusScreen(initialHabitId = args.habitId)
                    }
                    composable<TasksRoute> {
                        TasksScreen(openNewTaskSignal = openNewTaskSignal)
                    }
                    composable<StatsRoute> {
                        StatsScreen(
                            onOpenHabitDetail = { id -> navController.navigate(HabitDetailRoute(id)) },
                            onOpenAchievements = { navController.navigate(AchievementsRoute) },
                            onOpenSettings = { navController.navigate(SettingsRoute) }
                        )
                    }
                    composable<AchievementsRoute> {
                        AchievementsScreen(
                            onBack = { navController.popBackStack() },
                            onOpenHabitDetail = { id -> navController.navigate(HabitDetailRoute(id)) }
                        )
                    }
                    composable<PresetLibraryRoute> {
                        PresetLibraryScreen(
                            onBack = { navController.popBackStack() },
                            onCreateCustom = { navController.navigate(HabitEditorRoute()) },
                            onCustomizePreset = { presetId -> navController.navigate(HabitEditorRoute(presetId = presetId)) },
                            onPresetQuickAdded = {}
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
                            onOpenPrivacyPolicy = { navController.navigate(PrivacyPolicyRoute) },
                            onOpenStats = { navController.navigate(AchievementsRoute) },
                            onDeletedAllData = {
                                navController.navigate(OnboardingNameRoute) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                    composable<PrivacyPolicyRoute> {
                        PrivacyPolicyScreen(onBack = { navController.popBackStack() })
                    }
                }

                if (showChrome && !useRail) {
                    MontraBottomBarWithCenterAdd(
                        currentDest = currentDest,
                        leftTabs = leftTabs,
                        rightTabs = rightTabs,
                        quickAddDescription = s.quickAddDesc,
                        onSelectTab = { route -> navigateTab(navController, route) },
                        onCenterAdd = {
                            if (currentDest?.hasRoute<TasksRoute>() == true) {
                                openNewTaskSignal++
                            } else {
                                showQuickAddSheet = true
                            }
                        },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }

    if (showQuickAddSheet) {
        ModalBottomSheet(onDismissRequest = { showQuickAddSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MontraSpacing.md, vertical = MontraSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(s.quickAddTitle, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(4.dp))
                QuickSheetItem(Icons.Rounded.Spa, s.addHabitFromPresets) {
                    showQuickAddSheet = false
                    navController.navigate(PresetLibraryRoute)
                }
                QuickSheetItem(Icons.Rounded.AddCircleOutline, s.createCustomHabit) {
                    showQuickAddSheet = false
                    navController.navigate(HabitEditorRoute())
                }
                QuickSheetItem(Icons.Rounded.CheckBox, s.openTasksAndTodos) {
                    showQuickAddSheet = false
                    navController.navigate(TasksRoute)
                }
                QuickSheetItem(Icons.Rounded.AutoAwesome, s.writeOrPickDailyMantra) {
                    showQuickAddSheet = false
                    navController.navigate(MantraHubRoute)
                }
                QuickSheetItem(Icons.Rounded.Timer, s.startFocusSession) {
                    showQuickAddSheet = false
                    navigateTab(navController, FocusRoute())
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun MontraBottomBarWithCenterAdd(
    currentDest: NavDestination?,
    leftTabs: List<NavSlot>,
    rightTabs: List<NavSlot>,
    quickAddDescription: String,
    onSelectTab: (Any) -> Unit,
    onCenterAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        val barShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = barShape,
                    ambientColor = MontraColors.AmbientShadow,
                    spotColor = MontraColors.AmbientShadow
                ),
            shape = barShape,
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .heightIn(min = 66.dp)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                leftTabs.forEach { slot ->
                    BottomNavItem(
                        slot = slot,
                        selected = isTabSelected(currentDest, slot.route),
                        onClick = { onSelectTab(slot.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.width(88.dp))
                rightTabs.forEach { slot ->
                    BottomNavItem(
                        slot = slot,
                        selected = isTabSelected(currentDest, slot.route),
                        onClick = { onSelectTab(slot.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Elevated Center "+" Action Button matching reference mockup
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(56.dp)
                .shadow(10.dp, CircleShape, ambientColor = MontraColors.AmbientShadow, spotColor = MontraColors.AmbientShadow)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable(onClick = onCenterAdd)
                .semantics { contentDescription = quickAddDescription },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    slot: NavSlot,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 54.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val pillBg = if (selected) {
            if (MaterialTheme.colorScheme.background == MontraColors.IvoryCanvas) MontraColors.ActiveNavPill
            else MaterialTheme.colorScheme.primaryContainer
        } else Color.Transparent
        Box(
            modifier = Modifier
                .width(52.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(pillBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = slot.icon,
                contentDescription = slot.label,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = slot.label,
            style = MontraTextStyles.bottomNavLabel.copy(
                fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium
            ),
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickSheetItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}

private fun isTabSelected(dest: NavDestination?, route: Any): Boolean = when (route) {
    is TodayRoute -> dest?.hasRoute<TodayRoute>() == true
    is JourneysRoute -> dest?.hasRoute<JourneysRoute>() == true
    is FocusRoute -> dest?.hasRoute<FocusRoute>() == true
    is TasksRoute -> dest?.hasRoute<TasksRoute>() == true
    is StatsRoute -> dest?.hasRoute<StatsRoute>() == true || dest?.hasRoute<AchievementsRoute>() == true
    else -> false
}

private fun navigateTab(navController: NavHostController, route: Any) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
