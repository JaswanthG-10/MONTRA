package com.montra.app.core.domain.i18n

data class LocalizedPair(val title: String, val subtitle: String)

interface MontraStrings {
    val language: MontraLanguage

    // App & Common
    val appName: String
    val back: String
    val save: String
    val cancel: String
    val done: String
    val clear: String
    val add: String
    val addedLabel: String
    val enable: String
    val allow: String
    val disable: String
    val close: String
    val on: String
    val off: String
    val all: String
    val seeAll: String
    val none: String
    val restart: String

    // Greetings & Dates
    val goodMorning: String
    val goodAfternoon: String
    val goodEvening: String
    val goodNight: String
    val todayLabel: String
    val yesterdayLabel: String
    val previousWeek: String
    val nextWeek: String
    val toggleWeekCalendar: String
    val searchHabits: String
    val openStatistics: String
    val profileAndSettings: String
    val amLabel: String
    val pmLabel: String

    // Navigation & Quick Add Sheet
    val navHome: String
    val navJourneys: String
    val navFocus: String
    val navStats: String
    val navTasks: String
    val quickAddDesc: String
    val quickAddTitle: String
    val addHabitFromPresets: String
    val createCustomHabit: String
    val openTasksAndTodos: String
    val writeOrPickDailyMantra: String
    val startFocusSession: String

    // Home Dashboard
    val tapSetMantra: String
    val noScheduledHabitsToday: String
    val completedKeepGoing: String
    val completedRemainingFormat: String
    val hideWeek: String
    val reorder: String
    val calmStartTitle: String
    val calmStartSubtitle: String
    val addHabitBtn: String
    val quickActions: String
    val addHabitShortAction: String
    val addTaskAction: String
    val focusAction: String
    val viewStatsAction: String
    val moreAction: String
    val upcomingTasks: String
    val allTasksLink: String
    val dueDateFormat: String
    val filterHabits: String
    val searchTodayHabits: String
    val exploreMontra: String
    val addHabitOrPreset: String
    val tasksAndHorizons: String
    val dailyMantraLibrary: String
    val thirtyDayJourneys: String

    // Habit Row & Context Menu
    val cleanDay: String
    val completed: String
    val skipped: String
    val slipped: String
    val pending: String
    val streakDaysFormat: String
    val streakOneDay: String
    val streakPluralDaysFormat: String
    val toggleDone: String
    val skipTodayPreserve: String
    val logSlip: String
    val addEditDayNote: String
    val viewHabitStats: String
    val editHabit: String
    val archiveHabit: String
    val noteForHabitFormat: String
    val reflectionOrTriggerNote: String
    val moveUp: String
    val moveDown: String

    // Time of Day & Polarity & Frequency
    val morning: String
    val afternoon: String
    val evening: String
    val anytime: String
    val buildHabit: String
    val quitHabit: String
    val everyDay: String
    val weekdays: String
    val xPerWeek: String
    val monthly: String
    val yearly: String
    val timesPerWeekFormat: String
    val checkOff: String
    val duration: String
    val count: String
    val targetMinutes: String
    val targetCount: String
    val unit: String

    // Habit Presets & Editor & Detail
    val addAHabitTitle: String
    val addAHabitSubtitle: String
    val searchPresetsPlaceholder: String
    val noMatchingPresetsTitle: String
    val noMatchingPresetsSubtitle: String
    val createCustomShort: String
    val newHabit: String
    val habitName: String
    val iconAndColor: String
    val scheduleAndGoal: String
    val remindersMantraNotes: String
    val addReminderChip: String
    val removeReminderDesc: String
    val linkedMantra: String
    val cueOrNotes: String
    val reminderTime: String
    val habitLabel: String
    val deleteHabitDesc: String
    val futureDatedNotice: String
    val currentStreak: String
    val bestStreak: String
    val completionRate: String
    val totalDone: String
    val heatmapTitle: String

    // Journeys
    val journeysTitle: String
    val journeysSubtitle: String
    val yourGrowthPathLabel: String
    val heroGrowthHeading: String
    val heroGrowthDescription: String
    val durationDaysFormat: String
    val openFeaturedJourneyDesc: String
    val activeJourneyLabel: String
    val guidedProgramsLabel: String
    val dayOfFormat: String
    val stageDayFormat: String
    val stageBannerTitleFormat: String
    val dayPillFormat: String
    val progressMapTitle: String
    val progressDaysCountFormat: String
    val progressMapFormat: String
    val todaysJourneyTasks: String
    val dayCompletedBtnFormat: String
    val completeDayBtnFormat: String
    val journeyCompleteTitle: String
    val journeyCompleteBodyFormat: String
    val celebrate: String

    // Focus & Sound
    val focusTitle: String
    val focusSubtitle: String
    val switchTimerModeDesc: String
    val mindfulLiving: String
    val calmerFocusedYou: String
    val openStopwatchSession: String
    val tabFocus: String
    val tabSounds: String
    val tabAmbient: String
    val finishAndLogDesc: String
    val start: String
    val pause: String
    val linkedHabitLabel: String
    val unlinked: String
    val offlineAmbientTitle: String
    val offlineAmbientSubtitle: String
    val volumeFormat: String
    val focusForegroundTitle: String
    val focusSessionInProgress: String
    val focusTimeLabel: String
    val startFocusBtn: String
    val resumeFocusBtn: String
    val resetTimerDesc: String
    val stayFocusedLine: String
    val aCalmerYouLine: String
    val selectDurationTitle: String
    val soundsAndAmbientTitle: String
    val countdownModeLabel: String
    val stopwatchModeLabel: String
    val customDurationBtn: String
    val customDurationTitle: String
    val hoursLabel: String
    val minutesLabel: String
    val selectedDurationFormat: String
    val customDurationInvalidError: String
    val applyDurationBtn: String
    val todaysFocusTitle: String
    val recentSoundSessionsTitle: String
    val soundHistoryEmptyHint: String
    val focusSessionsCountFormat: String
    val focusEmptyHistoryTitle: String
    val focusEmptyHistorySubtitle: String
    val focusMinutesFormat: String
    val focusPreferencesTitle: String
    val focusCompleteTitle: String
    val focusCompleteBodyFormat: String
    val focusCompleteHabitBodyFormat: String
    val savedSessionBannerFormat: String
    val loggedHabitBannerFormat: String

    // Tasks
    val tasksTitle: String
    val tasksSubtitle: String
    val searchTasksDesc: String
    val newTaskDesc: String
    val searchTasksPlaceholder: String
    val filterToday: String
    val filterMonthly: String
    val filterYearly: String
    val filterArchive: String
    val noTasksTitle: String
    val noTasksSubtitle: String
    val addTaskBtn: String
    val newTask: String
    val titleLabel: String
    val priorityHigh: String
    val priorityMedium: String
    val priorityLow: String
    val priorityFormat: String
    val setDueDateToday: String
    val subtasksLabel: String
    val notesLabel: String
    val deleteTaskDesc: String
    val filterTasksDesc: String
    val editTaskTitle: String
    val enterTaskNameHint: String
    val taskTitleRequiredError: String
    val dueDateLabel: String
    val tomorrowLabel: String
    val thisWeekLabel: String
    val customDateLabel: String
    val noDueDateLabel: String
    val dueTimeLabel: String
    val setTimeLabel: String
    val prioritySectionLabel: String
    val subtasksProgressFormat: String
    val deleteTaskConfirmTitle: String
    val deleteTaskConfirmAction: String
    val archiveTaskAction: String
    val restoreTaskAction: String
    val statusCompletedFilter: String
    val statusPendingFilter: String

    // Statistics & Achievements
    val statsTitle: String
    val statsSubtitle: String
    val periodWeekly: String
    val periodMonthly: String
    val periodYearly: String
    val noStatsTitle: String
    val noStatsSubtitle: String
    val sevenDayRate: String
    val bestDay: String
    val checkIns: String
    val totalRate: String
    val focusHours: String
    val currentStreakLabel: String
    val habitCompletionLabel: String
    val insightsTitle: String
    val insightGreatConsistencyFormat: String
    val insightBuildingMomentumFormat: String
    val insightBestDayFormat: String
    val insightRoutineLeadFormat: String
    val insightFocusHoursFormat: String
    val insightEmptyTitle: String
    val insightEmptySubtitle: String
    val achievementsTitle: String
    val achievementsSubtitle: String
    val achievementsEncouragingGreat: String
    val achievementsEncouragingStart: String
    val achievementsUnlockedCountFormat: String
    val habitStreaksTitle: String
    val milestonesTitle: String
    val specialAchievementsTitle: String
    val streakProgressDaysFormat: String
    val habitBreakdownTitle: String
    val habitBreakdownSubtitleFormat: String

    // Daily Mantras
    val mantrasTitle: String
    val mantrasSubtitle: String
    val writeCustomMantraDesc: String
    val activeOnHome: String
    val myMantras: String
    val personalTag: String
    val linkedToFormat: String
    val activeChip: String
    val setActive: String
    val linkHabit: String
    val favoriteMantraDesc: String
    val deleteCustomMantraDesc: String
    val writeYourMantra: String
    val intentionOrMantraLabel: String
    val moodTagLabel: String
    val showOnHomeScreen: String

    // Profile & Settings
    val settingsTitle: String
    val editProfileDesc: String
    val reminderPermissionsTitle: String
    val notificationsDisabled: String
    val exactAlarmOff: String
    val menuAchievements: String
    val menuAchievementsValue: String
    val menuLanguage: String
    val menuAppearance: String
    val menuNotifications: String
    val menuAppLock: String
    val menuPrivacy: String
    val menuHelpSupport: String
    val menuAboutMontra: String
    val themeLabel: String
    val themeSystem: String
    val themeLight: String
    val themeDark: String
    val accentPaletteLabel: String
    val firstDayOfWeekLabel: String
    val monday: String
    val sunday: String
    val habitRemindersSwitch: String
    val morningMantraSwitch: String
    val tactileHapticsSwitch: String
    val celebrationFeedbackSwitch: String
    val quietHoursFormat: String
    val deleteAllDataBtn: String
    val editProfileTitle: String
    val yourNameLabel: String
    val personalMottoLabel: String
    val avatarEmblemLabel: String
    val defaultDisplayName: String
    val defaultTagline: String
    val localPinTitle: String
    val pinActivePrompt: String
    val pinSetupPrompt: String
    val pinInputLabel: String
    val enablePinBtn: String
    val deleteAllConfirmTitle: String
    val deleteAllConfirmBody: String
    val deleteEverythingBtn: String
    val profileUpdatedMsg: String
    val pinEnabledMsg: String
    val pinDisabledMsg: String
    val allDataDeletedMsg: String

    // Onboarding, PIN Gate & Privacy/About
    val skip: String
    val onboardingHeadline: String
    val onboardingBody: String
    val onboardingNameTitle: String
    val onboardingNameQuestion: String
    val onboardingNamePlaceholder: String
    val onboardingNotifTitle: String
    val onboardingNotifBody: String
    val continueBtn: String
    val enableRemindersStartBtn: String
    val notNowBtn: String
    val welcomeTaglineHeadline: String
    val welcomeTaglineSubtitle: String
    val onboardingAskNameTitle: String
    val onboardingAskNameSubtitle: String
    val onboardingEnterNameHint: String
    val onboardingNameRequiredError: String
    val nextBtn: String
    val onboardingAskTargetTitle: String
    val onboardingAskTargetSubtitle: String
    val onboardingTargetRequiredHint: String
    val letsGoBtn: String
    val targetBeMoreProductive: String
    val targetBuildHealthyHabits: String
    val targetSaveMoney: String
    val targetReduceStress: String
    val targetStayFit: String
    val targetSelfImprovement: String
    val onboardingDailyGoalsTitle: String
    val onboardingDailyGoalsSubtitle: String
    val onboardingGoalsSelectedFormat: String
    val onboardingGoalsRequiredHint: String
    val onboardingGoalsMaxHint: String
    val goalExercise: String
    val goalReadBooks: String
    val goalDrinkWater: String
    val goalLearnNew: String
    val goalMeditate: String
    val goalTrackExpenses: String
    val goalCompleteDailyTasks: String
    val goalImproveSleep: String
    val welcomeBackTitle: String
    val enterPinPrompt: String
    val incorrectPinError: String
    val unlockBtn: String
    val aboutPrivacyTitle: String
    val privacyCommitmentHeading: String
    val privacyPoint1: String
    val privacyPoint2: String
    val privacyPoint3: String
    val privacyPoint4: String
    val allFeaturesFreeTitle: String
    val allFeaturesFreeBody: String

    // Notifications
    val channelHabitName: String
    val channelHabitDesc: String
    val channelTaskName: String
    val channelTaskDesc: String
    val channelMantraName: String
    val channelMantraDesc: String
    val channelFocusName: String
    val channelFocusDesc: String
    val notifHabitCheckinBody: String
    val notifActionDone: String
    val notifActionSkip: String
    val notifActionSnooze: String
    val notifMorningMantraTitle: String

    // Lookups for seeded journeys, categories, achievements, soundscapes, accents
    val challengeInfoById: Map<String, LocalizedPair>
    val categoryNameBySlug: Map<String, String>
    val achievementInfoById: Map<String, LocalizedPair>
    val ambientSoundByKey: Map<String, String>
    val ambientShortByKey: Map<String, String>
    val accentNameByKey: Map<String, String>
    val moodTagByKey: Map<String, String>

    fun ambientShortLabel(name: String, fallback: String): String = ambientShortByKey[name] ?: ambientLabel(name, fallback)

    fun formatStreakFriendly(days: Int): String =
        if (days == 1) streakOneDay else streakPluralDaysFormat.format(days)

    fun challengeTitle(id: String, fallback: String): String = challengeInfoById[id]?.title ?: fallback
    fun challengeSubtitle(id: String, fallback: String): String = challengeInfoById[id]?.subtitle ?: fallback
    fun categoryName(slug: String, fallback: String): String = categoryNameBySlug[slug] ?: fallback
    fun achievementTitle(id: String, fallback: String): String = achievementInfoById[id]?.title ?: fallback
    fun achievementDescription(id: String, fallback: String): String = achievementInfoById[id]?.subtitle ?: fallback
    fun ambientLabel(name: String, fallback: String): String = ambientSoundByKey[name] ?: fallback
    fun accentLabel(key: String, fallback: String): String = accentNameByKey[key] ?: fallback
    fun moodLabel(tag: String): String = moodTagByKey[tag] ?: tag
    fun timeOfDayLabel(key: String): String = when (key.uppercase()) {
        "MORNING" -> morning
        "AFTERNOON" -> afternoon
        "EVENING" -> evening
        else -> anytime
    }
    fun priorityLabel(key: String): String = when (key.uppercase()) {
        "HIGH" -> priorityHigh
        "LOW" -> priorityLow
        else -> priorityMedium
    }
    fun taskHorizonLabel(key: String): String = when (key.uppercase()) {
        "ONE_TIME" -> filterToday
        "MONTHLY" -> filterMonthly
        "YEARLY" -> filterYearly
        else -> filterToday
    }
}

object MontraI18n {
    fun forLanguage(lang: MontraLanguage): MontraStrings = when (lang) {
        MontraLanguage.ENGLISH -> EnglishStrings
        MontraLanguage.TAMIL -> TamilStrings
        MontraLanguage.HINDI -> HindiStrings
    }

    fun forTag(tag: String?): MontraStrings = forLanguage(MontraLanguage.fromTag(tag))
}
