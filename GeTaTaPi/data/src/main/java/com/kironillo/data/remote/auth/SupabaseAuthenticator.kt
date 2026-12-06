package com.kironillo.data.remote.auth

import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

/**
 * OkHttp Authenticator, обновляющий токен при получении ответа 401.
 *
 * Защищён блокировкой, чтобы параллельные запросы не выполняли обновление
 * несколько раз одновременно.
 *
 * @property authRepository Репозиторий, выполняющий обновление токенов.
 * @property tokenProvider Источник актуального токена доступа.
 */
@Singleton
class SupabaseAuthenticator @Inject constructor(
    private val authRepository: AuthRepositoryImpl,
    private val tokenProvider: TokenProvider,
) : Authenticator {

    private val lock = Any()

    /**
     * Повторяет запрос с обновлённым токеном после ответа 401.
     *
     * @param route Маршрут исходного запроса.
     * @param response Ответ сервера, требующий авторизации.
     * @return Новый запрос с валидным токеном или `null`, если обновить токен не удалось.
     */
    override fun authenticate(
        route: Route?,
        response: Response,
    ): Request? {
        if (responseCount(response) >= 2) return null

        synchronized(lock) {
            val failedToken = response.request
                .header("Authorization")
                ?.removePrefix("Bearer ")

            val currentToken = tokenProvider.getAccessToken()

            // Another request may already have refreshed the token.
            if (!currentToken.isNullOrBlank() && currentToken != failedToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .build()
            }

            val refreshed = runBlocking {
                authRepository.refreshSession()
            }

            if (!refreshed) return null

            val newToken = tokenProvider.getAccessToken()
                ?.takeIf { it.isNotBlank() }
                ?: return null

            return response.request.newBuilder()
                .header("Authorization", "Bearer $newToken")
                .build()
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var priorResponse = response.priorResponse

        while (priorResponse != null) {
            count++
            priorResponse = priorResponse.priorResponse
        }

        return count
    }
}
