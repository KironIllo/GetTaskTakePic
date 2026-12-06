package com.kironillo.data.remote.auth

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor, добавляющий публичный ключ Supabase в заголовок `apikey`.
 *
 * @property apiKey Публичный ключ проекта Supabase.
 */
class SupabaseKeyInterceptor(
    private val apiKey: String,
) : Interceptor {

    /**
     * Добавляет заголовок `apikey` к каждому запросу.
     *
     * @param chain Цепочка вызовов OkHttp.
     * @return Ответ сервера на изменённый запрос.
     */
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
            .newBuilder()
            .header("apikey", apiKey)
            .build()

        return chain.proceed(request)
    }
}
