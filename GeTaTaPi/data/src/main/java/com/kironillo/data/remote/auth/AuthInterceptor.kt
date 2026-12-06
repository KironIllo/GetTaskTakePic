package com.kironillo.data.remote.auth

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor, добавляющий токен доступа в заголовок `Authorization`.
 *
 * @property tokenProvider Источник текущего токена доступа.
 */
class AuthInterceptor(
    private val tokenProvider: TokenProvider,
) : Interceptor {

    /**
     * Добавляет `Bearer`-токен к запросу, если он доступен.
     *
     * @param chain Цепочка вызовов OkHttp.
     * @return Ответ сервера на изменённый запрос.
     */
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = tokenProvider.getAccessToken()

        val request = originalRequest.newBuilder().apply {
            if (!token.isNullOrBlank()) {
                header("Authorization", "Bearer $token")
            }
        }.build()

        return chain.proceed(request)
    }
}
