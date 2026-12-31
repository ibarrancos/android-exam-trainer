package net.tecnoquia.android.examtrainer.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import net.tecnoquia.android.examtrainer.data.reminder.WorkManagerReminderScheduler
import net.tecnoquia.android.examtrainer.data.sync.WorkManagerSyncScheduler
import net.tecnoquia.android.examtrainer.data.repository.AttemptRepositoryImpl
import net.tecnoquia.android.examtrainer.data.repository.AttemptSyncerImpl
import net.tecnoquia.android.examtrainer.data.repository.AuthRepositoryImpl
import net.tecnoquia.android.examtrainer.data.repository.QuizRepositoryImpl
import net.tecnoquia.android.examtrainer.data.repository.ReminderRepositoryImpl
import net.tecnoquia.android.examtrainer.data.repository.SessionRepositoryImpl
import net.tecnoquia.android.examtrainer.data.repository.SettingsRepositoryImpl
import net.tecnoquia.android.examtrainer.data.repository.StatisticsRepositoryImpl
import net.tecnoquia.android.examtrainer.domain.AttemptRepository
import net.tecnoquia.android.examtrainer.domain.AttemptSyncer
import net.tecnoquia.android.examtrainer.domain.AuthRepository
import net.tecnoquia.android.examtrainer.domain.QuizRepository
import net.tecnoquia.android.examtrainer.domain.ReminderRepository
import net.tecnoquia.android.examtrainer.domain.ReminderScheduler
import net.tecnoquia.android.examtrainer.domain.SessionRepository
import net.tecnoquia.android.examtrainer.domain.SyncScheduler
import net.tecnoquia.android.examtrainer.domain.SettingsRepository
import net.tecnoquia.android.examtrainer.domain.StatisticsRepository

/** `@Binds` indica a Hilt qué implementación usar cuando alguien pide la interfaz. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindQuizRepository(impl: QuizRepositoryImpl): QuizRepository

    @Binds
    @Singleton
    abstract fun bindSessionRepository(impl: SessionRepositoryImpl): SessionRepository

    @Binds
    @Singleton
    abstract fun bindAttemptSyncer(impl: AttemptSyncerImpl): AttemptSyncer

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindAttemptRepository(impl: AttemptRepositoryImpl): AttemptRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindStatisticsRepository(impl: StatisticsRepositoryImpl): StatisticsRepository

    @Binds
    @Singleton
    abstract fun bindReminderRepository(impl: ReminderRepositoryImpl): ReminderRepository

    @Binds
    @Singleton
    abstract fun bindReminderScheduler(impl: WorkManagerReminderScheduler): ReminderScheduler

    @Binds
    @Singleton
    abstract fun bindSyncScheduler(impl: WorkManagerSyncScheduler): SyncScheduler
}
