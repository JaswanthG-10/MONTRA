package com.montra.app.core.data.di

import android.content.Context
import androidx.room.Room
import com.montra.app.core.data.backup.LocalBackupManager
import com.montra.app.core.data.backup.NoOpCloudBackupRepository
import com.montra.app.core.data.local.MontraDatabase
import com.montra.app.core.data.repository.*
import com.montra.app.core.domain.repository.*
import com.montra.app.core.domain.usecase.ComputeOverallStatsUseCase
import com.montra.app.core.domain.usecase.EvaluateAchievementsUseCase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideMontraDatabase(@ApplicationContext context: Context): MontraDatabase =
        Room.databaseBuilder(context, MontraDatabase::class.java, "montra.db")
            .fallbackToDestructiveMigrationOnDowngrade()
            .build()

    @Provides
    fun provideComputeOverallStatsUseCase(): ComputeOverallStatsUseCase = ComputeOverallStatsUseCase()

    @Provides
    fun provideEvaluateAchievementsUseCase(
        achievementRepository: AchievementRepository
    ): EvaluateAchievementsUseCase = EvaluateAchievementsUseCase(achievementRepository)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindingsModule {
    @Binds @Singleton abstract fun bindHabitRepo(impl: HabitRepositoryImpl): HabitRepository
    @Binds @Singleton abstract fun bindCompletionRepo(impl: CompletionRepositoryImpl): CompletionRepository
    @Binds @Singleton abstract fun bindReminderRepo(impl: ReminderRepositoryImpl): ReminderRepository
    @Binds @Singleton abstract fun bindCategoryRepo(impl: CategoryRepositoryImpl): CategoryRepository
    @Binds @Singleton abstract fun bindChallengeRepo(impl: ChallengeRepositoryImpl): ChallengeRepository
    @Binds @Singleton abstract fun bindTaskRepo(impl: TaskRepositoryImpl): TaskRepository
    @Binds @Singleton abstract fun bindFocusRepo(impl: FocusRepositoryImpl): FocusRepository
    @Binds @Singleton abstract fun bindAchievementRepo(impl: AchievementRepositoryImpl): AchievementRepository
    @Binds @Singleton abstract fun bindMantraRepo(impl: MantraRepositoryImpl): MantraRepository
    @Binds @Singleton abstract fun bindSettingsRepo(impl: SettingsRepositoryImpl): SettingsRepository
    @Binds @Singleton abstract fun bindBackupRepo(impl: LocalBackupManager): BackupRepository
    @Binds @Singleton abstract fun bindCloudBackupRepo(impl: NoOpCloudBackupRepository): CloudBackupRepository
}
