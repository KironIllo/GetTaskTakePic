package com.kironillo.domain.repository

import com.kironillo.domain.model.UserStatistics

interface UserStatisticsRepository {
    suspend fun getUserStatistics(): UserStatistics
}
