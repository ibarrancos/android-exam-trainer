package net.tecnoquia.android.examtrainer.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import net.tecnoquia.android.examtrainer.data.remote.QuizApi
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Módulo de Hilt: enseña al contenedor cómo construir las dependencias de red.
 * Cada `@Provides` es una "receta"; `@Singleton` hace que exista una sola instancia.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // Se sustituirá por la URL configurable guardada en Room en el hito H3 (#7).
    private const val BASE_URL = "http://quiz.casa.tecnoquia.com/quiz/api/v1/repository/"

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        // El backend puede añadir campos nuevos sin que la app deba romperse.
        ignoreUnknownKeys = true
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            // El backend responde XML por defecto: pedimos JSON explícitamente.
            chain.proceed(chain.request().newBuilder().header("Accept", "application/json").build())
        }
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    @Provides
    @Singleton
    fun provideQuizApi(client: OkHttpClient, json: Json): QuizApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(QuizApi::class.java)
}
