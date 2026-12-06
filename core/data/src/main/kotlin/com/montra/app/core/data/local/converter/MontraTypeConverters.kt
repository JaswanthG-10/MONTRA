package com.montra.app.core.data.local.converter

import androidx.room.TypeConverter
import com.montra.app.core.domain.model.*
import java.time.DayOfWeek
import java.time.LocalDate

class MontraTypeConverters {
    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? = date?.toString()

    @TypeConverter
    fun toLocalDate(raw: String?): LocalDate? = raw?.let(LocalDate::parse)

    @TypeConverter fun fromPolarity(v: HabitPolarity): String = v.name
    @TypeConverter fun toPolarity(v: String): HabitPolarity = HabitPolarity.valueOf(v)

    @TypeConverter fun fromTimeOfDay(v: TimeOfDayGroup): String = v.name
    @TypeConverter fun toTimeOfDay(v: String): TimeOfDayGroup = TimeOfDayGroup.valueOf(v)

    @TypeConverter fun fromGoalType(v: GoalType): String = v.name
    @TypeConverter fun toGoalType(v: String): GoalType = GoalType.valueOf(v)

    @TypeConverter fun fromFrequencyType(v: FrequencyType): String = v.name
    @TypeConverter fun toFrequencyType(v: String): FrequencyType = FrequencyType.valueOf(v)

    @TypeConverter fun fromCompletionStatus(v: CompletionStatus): String = v.name
    @TypeConverter fun toCompletionStatus(v: String): CompletionStatus = CompletionStatus.valueOf(v)

    @TypeConverter fun fromReminderOwner(v: ReminderOwnerType): String = v.name
    @TypeConverter fun toReminderOwner(v: String): ReminderOwnerType = ReminderOwnerType.valueOf(v)

    @TypeConverter fun fromChallengeStatus(v: ChallengeStatus): String = v.name
    @TypeConverter fun toChallengeStatus(v: String): ChallengeStatus = ChallengeStatus.valueOf(v)

    @TypeConverter fun fromTaskHorizon(v: TaskHorizon): String = v.name
    @TypeConverter fun toTaskHorizon(v: String): TaskHorizon = TaskHorizon.valueOf(v)

    @TypeConverter fun fromTaskPriority(v: TaskPriority): String = v.name
    @TypeConverter fun toTaskPriority(v: String): TaskPriority = TaskPriority.valueOf(v)

    @TypeConverter fun fromFocusMode(v: FocusMode): String = v.name
    @TypeConverter fun toFocusMode(v: String): FocusMode = FocusMode.valueOf(v)

    @TypeConverter fun fromThemeMode(v: ThemeMode): String = v.name
    @TypeConverter fun toThemeMode(v: String): ThemeMode = ThemeMode.valueOf(v)

    @TypeConverter fun fromDayOfWeek(v: DayOfWeek): String = v.name
    @TypeConverter fun toDayOfWeek(v: String): DayOfWeek = DayOfWeek.valueOf(v)
}
