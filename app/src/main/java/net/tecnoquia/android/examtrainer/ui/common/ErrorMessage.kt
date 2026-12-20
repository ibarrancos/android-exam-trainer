package net.tecnoquia.android.examtrainer.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import java.io.IOException
import net.tecnoquia.android.examtrainer.R
import net.tecnoquia.android.examtrainer.data.repository.QuizApiException
import retrofit2.HttpException

/** Traduce la excepción técnica a un texto comprensible para el usuario. */
@Composable
fun errorMessage(cause: Throwable): String = when (cause) {
    is QuizApiException -> stringResource(R.string.api_error_server, cause.message.orEmpty())
    is HttpException -> stringResource(R.string.api_error_http, cause.code())
    is IOException -> stringResource(R.string.api_error_network)
    else -> stringResource(R.string.api_error_unknown)
}
