package net.tecnoquia.android.examtrainer.data.remote

import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import net.tecnoquia.android.examtrainer.domain.SettingsRepository
import net.tecnoquia.android.examtrainer.domain.SettingsRepository.Companion.DEFAULT_BACKEND_URL
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Retrofit se construye con la URL por defecto. Este interceptor reescribe cada petición
 * para que use la URL guardada por el usuario, así el cambio se aplica al instante.
 *
 * Ejemplo: base por defecto `http://a/quiz/api/` + petición `topics`, con URL guardada
 * `https://b/v2/` → la petición final es `https://b/v2/topics`.
 */
class BaseUrlInterceptor @Inject constructor(
    private val settings: SettingsRepository,
) : Interceptor {

    private val defaultUrl = DEFAULT_BACKEND_URL.toHttpUrl()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        // Los interceptores de OkHttp se ejecutan en su propio hilo, no en el principal,
        // por lo que bloquear aquí para leer de Room es aceptable.
        val configured = runBlocking { settings.getBackendUrl() }.toHttpUrlOrNull()
            ?: return chain.proceed(request)

        val relativePath = request.url.encodedPath.removePrefix(defaultUrl.encodedPath)
        val newUrl = request.url.newBuilder()
            .scheme(configured.scheme)
            .host(configured.host)
            .port(configured.port)
            .encodedPath(configured.encodedPath + relativePath)
            .build()
        return chain.proceed(request.newBuilder().url(newUrl).build())
    }
}
