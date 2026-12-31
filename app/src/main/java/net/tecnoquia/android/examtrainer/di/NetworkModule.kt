package net.tecnoquia.android.examtrainer.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import net.tecnoquia.android.examtrainer.data.remote.AttemptApi
import net.tecnoquia.android.examtrainer.data.remote.AuthApi
import net.tecnoquia.android.examtrainer.data.remote.AuthInterceptor
import net.tecnoquia.android.examtrainer.data.remote.BaseUrlInterceptor
import net.tecnoquia.android.examtrainer.data.remote.QuizApi
import net.tecnoquia.android.examtrainer.domain.SettingsRepository.Companion.DEFAULT_BACKEND_URL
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

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        // El backend puede añadir campos nuevos sin que la app deba romperse.
        ignoreUnknownKeys = true
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        baseUrlInterceptor: BaseUrlInterceptor,
        authInterceptor: AuthInterceptor,
    ): OkHttpClient = OkHttpClient.Builder()
        // Primero reescribe la URL; así el log muestra la dirección real de la petición.
        .addInterceptor(baseUrlInterceptor)
        .addInterceptor(authInterceptor)
        .addInterceptor { chain ->
            // El backend responde XML por defecto: pedimos JSON explícitamente.
            chain.proceed(chain.request().newBuilder().header("Accept", "application/json").build())
        }
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, json: Json): Retrofit = Retrofit.Builder()
        // La URL real la decide BaseUrlInterceptor; esta es solo la base de partida.
        .baseUrl(DEFAULT_BACKEND_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides
    @Singleton
    fun provideQuizApi(retrofit: Retrofit): QuizApi = retrofit.create(QuizApi::class.java)

    @Provides
    @Singleton
    fun provideAttemptApi(retrofit: Retrofit): AttemptApi = retrofit.create(AttemptApi::class.java)

    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)
}
