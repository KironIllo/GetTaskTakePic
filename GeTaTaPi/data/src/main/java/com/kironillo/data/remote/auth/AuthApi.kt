package com.kironillo.data.remote.auth

import com.kironillo.data.remote.dto.AuthRequestDto
import com.kironillo.data.remote.dto.AuthResponseDto
import com.kironillo.data.remote.dto.CurrentUserDto
import com.kironillo.data.remote.dto.RefreshTokenRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Retrofit-описание эндпоинтов аутентификации Supabase.
 */
interface AuthApi {

    /**
     * Регистрирует нового пользователя.
     *
     * @param request Email и пароль нового пользователя.
     * @return Ответ с токенами и данными пользователя.
     */
    @POST("signup")
    suspend fun register(
        @Body request: AuthRequestDto,
    ): AuthResponseDto

    /**
     * Выполняет вход по паролю.
     *
     * @param grantType Тип авторизации, по умолчанию `password`.
     * @param request Email и пароль пользователя.
     * @return Ответ с токенами и данными пользователя.
     */
    @POST("token")
    suspend fun login(
        @Query("grant_type") grantType: String = "password",
        @Body request: AuthRequestDto,
    ): AuthResponseDto

    /**
     * Обновляет пару токенов по refresh-токену.
     *
     * @param grantType Тип авторизации, по умолчанию `refresh_token`.
     * @param request Сохранённый refresh-токен.
     * @return Ответ с новой парой токенов.
     */
    @POST("token")
    suspend fun refreshToken(
        @Query("grant_type") grantType: String = "refresh_token",
        @Body request: RefreshTokenRequestDto,
    ): AuthResponseDto

    /**
     * Возвращает текущего пользователя по токену доступа.
     *
     * @param authorization Заголовок `Authorization` со значением `Bearer <token>`.
     * @return Данные текущего пользователя.
     */
    @GET("user")
    suspend fun getCurrentUser(
        @Header("Authorization") authorization: String,
    ): CurrentUserDto
}
