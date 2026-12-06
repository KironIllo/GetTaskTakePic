package com.kironillo.data.remote.logging

import okhttp3.logging.HttpLoggingInterceptor

/**
 * Создаёт OkHttp-перехватчик, логирующий основные сведения о запросах.
 *
 * @return Interceptor с уровнем логирования [HttpLoggingInterceptor.Level.BASIC].
 */
fun createNetworkLoggingInterceptor(): HttpLoggingInterceptor {
    return HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }
}
