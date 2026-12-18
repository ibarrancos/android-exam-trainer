package net.tecnoquia.android.examtrainer.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import net.tecnoquia.android.examtrainer.data.repository.QuizRepositoryImpl
import net.tecnoquia.android.examtrainer.domain.QuizRepository

/** `@Binds` indica a Hilt qué implementación usar cuando alguien pide la interfaz. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindQuizRepository(impl: QuizRepositoryImpl): QuizRepository
}
