package com.kironillo.data.remote

import com.kironillo.data.remote.dto.UserStatisticsDto
import retrofit2.http.GET

interface StatisticsApi {

    @GET("statistics")
    suspend fun getStatistics(): UserStatisticsDto
}
