package com.kironillo.domain.repository

import com.kironillo.domain.model.UserStatistics

/**
 * Репозиторий персональной статистики пользователя.
 */
interface UserStatisticsRepository {
    /**
     * Возвращает статистику и последние выполненные задания пользователя.
     *
     * @return Сводная статистика пользователя.
     */
    suspend fun getUserStatistics(): UserStatistics
}
