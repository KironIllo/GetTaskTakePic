package com.kironillo.data.remote

import com.kironillo.data.remote.auth.AuthInterceptor
import com.kironillo.data.remote.auth.TokenProvider
import com.kironillo.data.remote.logging.createNetworkLoggingInterceptor
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * Фабрика настроенного OkHttp-клиента приложения.
 */
object NetworkClient {

    /**
     * Создаёт OkHttp-клиент с авторизацией, таймаутами и отладочным логированием.
     *
     * @param tokenProvider Источник токена доступа.
     * @param authenticator Обработчик обновления токена при ответе 401.
     * @param isDebug Включает подробное сетевое логирование.
     * @return Настроенный клиент OkHttp.
     */
    fun create(
        tokenProvider: TokenProvider,
        authenticator: okhttp3.Authenticator,
        isDebug: Boolean,
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenProvider))
            .authenticator(authenticator)
            .apply {
                if (isDebug) {
                    addInterceptor(createNetworkLoggingInterceptor())
                }
            }
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .callTimeout(90, TimeUnit.SECONDS)
            .build()
    }
}
