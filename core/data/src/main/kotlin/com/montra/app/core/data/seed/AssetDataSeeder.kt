package com.montra.app.core.data.seed

import android.content.Context
import androidx.room.withTransaction
import com.montra.app.core.data.local.MontraDatabase
import com.montra.app.core.data.local.entity.*
import com.montra.app.core.domain.model.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class ChallengeSeedFile(
    val id: String,
    val title: String,
    val subtitle: String,
    val categorySlug: String,
    val badgeIconKey: String,
    val sortOrder: Int,
    val days: List<ChallengeDaySeed>
)

@Serializable
data class ChallengeDaySeed(
    val dayNumber: Int,
    val stageNumber: Int,
    val stageTitle: String,
    val guidanceNote: String,
    val tasks: List<String>
)

@Serializable
data class MantraSeedItem(
    val text: String,
    val moodTag: String
)

@Serializable
data class PresetSeedItem(
    val id: String,
    val categorySlug: String,
    val name: String,
    val polarity: String,
    val iconKey: String,
    val colorToken: String,
    val timeOfDay: String,
    val goalType: String,
    val targetValue: Int,
    val unitLabel: String,
    val notes: String,
    val frequencyType: String = "EVERY_DAY"
)

@Singleton
class AssetDataSeeder @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: MontraDatabase
) {
    private val json = Json { ignoreUnknownKeys = true }

    @Volatile
    private var seeded = false

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (seeded) return@withContext

        seedCategories()
        seedSettings()
        seedAchievements()
        seedMantras()
        seedChallenges()
        deduplicateExistingHabits()

        seeded = true
    }

    fun loadPresets(): List<PresetHabit> {
        val raw = runCatching {
            context.assets.open("presets/presets.json").bufferedReader().use { it.readText() }
        }.getOrNull() ?: return emptyList()

        return runCatching {
            json.decodeFromString<List<PresetSeedItem>>(raw).map {
                PresetHabit(
                    id = it.id,
                    categorySlug = it.categorySlug,
                    name = it.name,
                    polarity = HabitPolarity.valueOf(it.polarity),
                    iconKey = it.iconKey,
                    colorToken = it.colorToken,
                    timeOfDay = TimeOfDayGroup.valueOf(it.timeOfDay),
                    goalType = GoalType.valueOf(it.goalType),
                    targetValue = it.targetValue,
                    unitLabel = it.unitLabel,
                    notes = it.notes,
                    frequencyType = FrequencyType.valueOf(it.frequencyType)
                )
            }
        }.getOrDefault(emptyList())
    }

    private suspend fun seedCategories() {
        val dao = db.categoryDao()
        if (dao.getAll().isNotEmpty()) return
        dao.insertAll(
            listOf(
                CategoryEntity(slug = "health", name = "Health", iconKey = "heart_pulse", colorToken = "eucalyptus", sortOrder = 1),
                CategoryEntity(slug = "fitness", name = "Fitness", iconKey = "run", colorToken = "terracotta", sortOrder = 2),
                CategoryEntity(slug = "sleep", name = "Sleep", iconKey = "moon", colorToken = "indigo_mist", sortOrder = 3),
                CategoryEntity(slug = "productivity", name = "Productivity", iconKey = "compass", colorToken = "amber_sand", sortOrder = 4),
                CategoryEntity(slug = "mindfulness", name = "Mindfulness", iconKey = "lotus", colorToken = "sage_teal", sortOrder = 5),
                CategoryEntity(slug = "diet", name = "Diet", iconKey = "sprout", colorToken = "olive", sortOrder = 6),
                CategoryEntity(slug = "social_confidence", name = "Social Confidence", iconKey = "spark", colorToken = "coral", sortOrder = 7),
                CategoryEntity(slug = "stress_relief", name = "Stress Relief", iconKey = "wave", colorToken = "slate_blue", sortOrder = 8)
            )
        )
    }

    private suspend fun seedSettings() {
        val dao = db.userSettingsDao()
        if (dao.getSettings() == null) {
            dao.upsertSettings(UserSettingsEntity())
        }
    }

    private suspend fun seedAchievements() {
        db.achievementDao().seedAll(
            listOf(
                AchievementEntity("first_step", "First Step", "Complete your first habit check-in.", "checkins", 1, "medal_sprout"),
                AchievementEntity("streak_3", "3-Day Spark", "Reach a 3-day streak on any habit.", "streak", 3, "medal_spark"),
                AchievementEntity("streak_7", "7-Day Rhythm", "Hold a 7-day streak on any habit.", "streak", 7, "medal_rhythm"),
                AchievementEntity("streak_21", "21-Day Groove", "Hold a 21-day streak on any habit.", "streak", 21, "medal_groove"),
                AchievementEntity("streak_30", "30-Day Anchor", "Hold a 30-day streak on any habit.", "streak", 30, "medal_anchor"),
                AchievementEntity("streak_100", "100-Day Milestone", "Hold a 100-day streak on any habit.", "streak", 100, "medal_horizon"),
                AchievementEntity("first_journey", "Journey Finisher", "Complete your first 30-day Journey.", "journey", 1, "medal_journey"),
                AchievementEntity("checkins_100", "100 Check-Ins", "Log 100 total completed habit check-ins.", "checkins", 100, "medal_century"),
                AchievementEntity("deep_focus_10h", "Deep Focus", "Log 10 hours of focus sessions.", "focus", 600, "medal_focus"),
                AchievementEntity("mantra_keeper", "Mantra Keeper", "Set or create a personal Daily Mantra.", "mantra", 1, "medal_mantra")
            )
        )
    }

    private suspend fun seedMantras() {
        val dao = db.mantraDao()
        val raw = runCatching {
            context.assets.open("mantras/mantras.json").bufferedReader().use { it.readText() }
        }.getOrNull() ?: return

        val items = runCatching { json.decodeFromString<List<MantraSeedItem>>(raw) }.getOrDefault(emptyList())
        if (items.isEmpty()) return

        val now = System.currentTimeMillis()
        val entities = items.mapIndexed { idx, item ->
            MantraEntity(
                id = (idx + 1).toLong(),
                text = item.text,
                moodTag = item.moodTag,
                isCustom = false,
                isFavorite = idx == 0,
                isActiveOnHome = idx == 0,
                linkedHabitId = null,
                createdAtMs = now
            )
        }
        dao.insertSeedMantras(entities)
    }

    private suspend fun seedChallenges() {
        val dao = db.challengeDao()
        val assetFiles = runCatching { context.assets.list("challenges")?.toList().orEmpty() }.getOrDefault(emptyList())
        val challengeEntities = mutableListOf<ChallengeEntity>()
        val dayEntities = mutableListOf<ChallengeDayEntity>()

        assetFiles.filter { it.endsWith(".json") }.sorted().forEach { fileName ->
            val raw = runCatching {
                context.assets.open("challenges/$fileName").bufferedReader().use { it.readText() }
            }.getOrNull() ?: return@forEach

            val seed = runCatching { json.decodeFromString<ChallengeSeedFile>(raw) }.getOrNull() ?: return@forEach
            challengeEntities.add(
                ChallengeEntity(
                    id = seed.id,
                    title = seed.title,
                    subtitle = seed.subtitle,
                    categorySlug = seed.categorySlug,
                    badgeIconKey = seed.badgeIconKey,
                    totalDays = seed.days.size,
                    sortOrder = seed.sortOrder
                )
            )
            seed.days.forEach { d ->
                dayEntities.add(
                    ChallengeDayEntity(
                        challengeId = seed.id,
                        dayNumber = d.dayNumber,
                        stageNumber = d.stageNumber,
                        stageTitle = d.stageTitle,
                        guidanceNote = d.guidanceNote,
                        tasksJson = json.encodeToString(d.tasks)
                    )
                )
            }
        }

        if (challengeEntities.isNotEmpty()) {
            dao.upsertChallenges(challengeEntities)
            dao.upsertDays(dayEntities)
        }
    }

    /**
     * Merges true accidental duplicate active habits (identical normalized name, time-of-day,
     * polarity, goal type, target value, and schedule) while preserving any habit that differs
     * by schedule, time-of-day, target, or name.
     */
    private suspend fun deduplicateExistingHabits() {
        db.withTransaction {
            val allActive = db.habitDao().getAllHabitsWithSchedules()
                .filter { !it.habit.isArchived }
            if (allActive.size <= 1) return@withTransaction

            val allLogs = db.completionLogDao().getAllLogs()
            val logsByHabit = allLogs.groupBy { it.habitId }

            val groups = allActive.groupBy { hws ->
                val s = hws.schedule
                DuplicateHabitSignature(
                    name = hws.habit.name.trim().lowercase(),
                    timeOfDay = hws.habit.timeOfDay,
                    polarity = hws.habit.polarity,
                    goalType = hws.habit.goalType,
                    targetValue = hws.habit.targetValue,
                    frequencyType = s?.frequencyType,
                    weekdaysMask = s?.weekdaysMask,
                    timesPerWeek = s?.timesPerWeek,
                    monthDaysCsv = s?.monthDaysCsv,
                    yearlyMonth = s?.yearlyMonth,
                    yearlyDay = s?.yearlyDay
                )
            }

            groups.values
                .filter { it.size > 1 }
                .forEach { duplicates ->
                    val primary = duplicates.maxWithOrNull(
                        compareBy<com.montra.app.core.data.local.dao.HabitWithSchedule> { item ->
                            logsByHabit[item.habit.id].orEmpty().count { it.status == CompletionStatus.DONE }
                        }.thenByDescending { item ->
                            -item.habit.id
                        }
                    ) ?: return@forEach

                    val primaryId = primary.habit.id
                    val primaryLogsByDate = logsByHabit[primaryId]
                        .orEmpty()
                        .associateBy { it.localDate }
                        .toMutableMap()

                    duplicates
                        .filter { it.habit.id != primaryId }
                        .forEach { dup ->
                            val dupId = dup.habit.id
                            logsByHabit[dupId].orEmpty().forEach { dupLog ->
                                val existing = primaryLogsByDate[dupLog.localDate]
                                if (existing == null) {
                                    val inserted = dupLog.copy(id = 0L, habitId = primaryId)
                                    db.completionLogDao().upsertLog(inserted)
                                    primaryLogsByDate[dupLog.localDate] = inserted
                                } else if (existing.status != CompletionStatus.DONE && dupLog.status == CompletionStatus.DONE) {
                                    val upgraded = existing.copy(
                                        status = dupLog.status,
                                        value = maxOf(existing.value, dupLog.value),
                                        note = existing.note.ifBlank { dupLog.note },
                                        updatedAtMs = maxOf(existing.updatedAtMs, dupLog.updatedAtMs)
                                    )
                                    db.completionLogDao().upsertLog(upgraded)
                                    primaryLogsByDate[dupLog.localDate] = upgraded
                                }
                            }
                            db.mantraDao().reassignHabit(dupId, primaryId)
                            db.focusSessionDao().reassignHabit(dupId, primaryId)
                            db.habitDao().deleteHabit(dupId)
                        }
                }
        }
    }

    private data class DuplicateHabitSignature(
        val name: String,
        val timeOfDay: TimeOfDayGroup,
        val polarity: HabitPolarity,
        val goalType: GoalType,
        val targetValue: Int,
        val frequencyType: FrequencyType?,
        val weekdaysMask: Int?,
        val timesPerWeek: Int?,
        val monthDaysCsv: String?,
        val yearlyMonth: Int?,
        val yearlyDay: Int?
    )
}
