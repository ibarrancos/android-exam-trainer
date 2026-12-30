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
 *
 * La autenticación no cuelga de la URL del repositorio sino de su **carpeta padre**
 * (`.../v1/auth/` junto a `.../v1/repository/`). Una petición `../auth/login` llega como
 * `/quiz/api/v1/auth/login`: se le quita el padre por defecto (`/quiz/api/v1/`) y se le pone el
 * padre de la URL guardada (`https://b/v2/` → `https://b/auth/login`).
 */
class BaseUrlInterceptor @Inject constructor(
    private val settings: SettingsRepository,
) : Interceptor {

    private val defaultUrl = DEFAULT_BACKEND_URL.toHttpUrl()
    private val defaultParentPath = parentPath(defaultUrl.encodedPath)

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        // Los interceptores de OkHttp se ejecutan en su propio hilo, no en el principal,
        // por lo que bloquear aquí para leer de Room es aceptable.
        val configured = runBlocking { settings.getBackendUrl() }.toHttpUrlOrNull()
            ?: return chain.proceed(request)

        val path = request.url.encodedPath
        val newPath = if (path.startsWith(defaultUrl.encodedPath) || !path.startsWith(defaultParentPath)) {
            configured.encodedPath + path.removePrefix(defaultUrl.encodedPath)
        } else {
            // Ruta hermana del repositorio, como la autenticación.
            parentPath(configured.encodedPath) + path.removePrefix(defaultParentPath)
        }
        val newUrl = request.url.newBuilder()
            .scheme(configured.scheme)
            .host(configured.host)
            .port(configured.port)
            .encodedPath(newPath)
            .build()
        return chain.proceed(request.newBuilder().url(newUrl).build())
    }

    /** `/a/b/c/` → `/a/b/`. Para `/` devuelve `/`. */
    private fun parentPath(encodedPath: String): String =
        encodedPath.trimEnd('/').substringBeforeLast('/') + "/"
}
