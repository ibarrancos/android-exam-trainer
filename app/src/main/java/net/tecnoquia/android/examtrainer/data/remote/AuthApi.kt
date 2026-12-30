package net.tecnoquia.android.examtrainer.data.remote

import net.tecnoquia.android.examtrainer.data.remote.dto.CredentialsDto
import net.tecnoquia.android.examtrainer.data.remote.dto.LoginResponseDto
import net.tecnoquia.android.examtrainer.data.remote.dto.RegisterResponseDto
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

/**
 * Autenticación del backend Quiz (`/quiz/api/v1/auth`). Es hermana de `/v1/repository`, por
 * eso las rutas empiezan por `../`: Retrofit las resuelve contra la base del repositorio y
 * [BaseUrlInterceptor] las traslada a la URL configurada en Ajustes.
 */
interface AuthApi {

    @Headers("$HEADER_NO_AUTH: true")
    @POST("../auth/register")
    suspend fun register(@Body credentials: CredentialsDto): RegisterResponseDto

    @Headers("$HEADER_NO_AUTH: true")
    @POST("../auth/login")
    suspend fun login(@Body credentials: CredentialsDto): LoginResponseDto
}
