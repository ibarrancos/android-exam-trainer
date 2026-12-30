package net.tecnoquia.android.examtrainer.data.repository

import kotlin.coroutines.cancellation.CancellationException

/**
 * Como `runCatching`, pero sin tragarse la cancelación de corrutinas: si la pantalla se cierra
 * y se cancela la petición, esa excepción debe propagarse.
 */
internal inline fun <T> safeCall(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}
