package net.tecnoquia.android.examtrainer.data.remote

import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import net.tecnoquia.android.examtrainer.domain.SessionRepository
import okhttp3.Interceptor
import okhttp3.Response

/** Cabecera interna que marca las peticiones que no deben llevar el token (login y registro). */
const val HEADER_NO_AUTH = "X-No-Auth"

/**
 * Añade `Authorization: Bearer <token>` a las peticiones si hay una sesión iniciada.
 *
 * Si el servidor contesta `401` a una petición con token, el token ya no vale (caducó o el
 * servidor cambió su clave) y se cierra la sesión. Si la petición era una **lectura** (`GET` o
 * `HEAD`), se repite sin token: así las lecturas públicas siguen funcionando como invitado, en
 * lugar de fallar por un token viejo. La repetición no entra en bucle: la segunda vez ya no hay
 * token.
 *
 * Una petición que **escribe** (por ejemplo, enviar un intento) no se repite: hacerlo sin
 * credenciales cambiaría su significado (el servidor rechaza como `400` un intento anónimo con
 * detalle, y quien lo envía lo confundiría con datos inválidos). Se devuelve el `401` tal cual.
 *
 * Login y registro llevan [HEADER_NO_AUTH]: un `401` allí significa "credenciales incorrectas" y
 * no debe cerrar una sesión que no tiene nada que ver.
 */
class AuthInterceptor @Inject constructor(
    private val sessions: SessionRepository,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.header(HEADER_NO_AUTH) != null) {
            return chain.proceed(request.newBuilder().removeHeader(HEADER_NO_AUTH).build())
        }

        // Los interceptores de OkHttp se ejecutan en su propio hilo, no en el principal, por lo
        // que bloquear aquí para leer de Room es aceptable (igual que en BaseUrlInterceptor).
        val token = runBlocking { sessions.getSession() }?.accessToken
            ?: return chain.proceed(request)

        val response = chain.proceed(request.newBuilder().header("Authorization", "Bearer $token").build())
        if (response.code != 401) return response

        runBlocking { sessions.end() }
        if (request.method != "GET" && request.method != "HEAD") return response

        response.close()
        return chain.proceed(request)
    }
}
