package com.kironillo.data.remote

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.kironillo.data.remote.auth.TokenProvider
import okhttp3.Authenticator
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Фабрика Retrofit-клиента для API приложения.
 */
object RetrofitClient {

    /**
     * Создаёт Retrofit-клиент с общим OkHttp-клиентом и Gson-конвертером.
     *
     * @param baseUrl Базовый URL API; должен заканчиваться на `/`.
     * @param tokenProvider Источник токена доступа.
     * @param isDebug Включает отладочное сетевое логирование.
     * @param authenticator Обработчик обновления токена при ответе 401.
     * @return Настроенный клиент Retrofit.
     */
    fun create(
        baseUrl: String,
        tokenProvider: TokenProvider,
        isDebug: Boolean,
        authenticator: Authenticator
    ): Retrofit {
        require(baseUrl.endsWith("/")) {
            "https://lhkqqjrpqmgvzbiryugv.supabase.co/functions/v1/api-v1/"
        }

        val gson: Gson = GsonBuilder().create()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(NetworkClient.create(tokenProvider, authenticator, isDebug))
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }
}
