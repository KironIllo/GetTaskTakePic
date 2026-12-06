package com.kironillo.data.remote

import com.kironillo.data.remote.dto.UserStatisticsDto
import retrofit2.http.GET

/**
 * Retrofit-описание эндпоинтов статистики.
 */
interface StatisticsApi {

    /**
     * Загружает статистику текущего пользователя.
     *
     * @return Статистика пользователя.
     */
    @GET("statistics")
    suspend fun getStatistics(): UserStatisticsDto
}
