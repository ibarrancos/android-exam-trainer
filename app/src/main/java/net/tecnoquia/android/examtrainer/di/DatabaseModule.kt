package net.tecnoquia.android.examtrainer.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import net.tecnoquia.android.examtrainer.data.local.AppDatabase
import net.tecnoquia.android.examtrainer.data.local.MIGRATION_1_2
import net.tecnoquia.android.examtrainer.data.local.MIGRATION_2_3
import net.tecnoquia.android.examtrainer.data.local.dao.AppSettingDao
import net.tecnoquia.android.examtrainer.data.local.dao.AttemptDao
import net.tecnoquia.android.examtrainer.data.local.dao.StatisticsDao

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "examtrainer.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()

    @Provides
    fun provideAppSettingDao(database: AppDatabase): AppSettingDao = database.appSettingDao()

    @Provides
    fun provideAttemptDao(database: AppDatabase): AttemptDao = database.attemptDao()

    @Provides
    fun provideStatisticsDao(database: AppDatabase): StatisticsDao = database.statisticsDao()
}
