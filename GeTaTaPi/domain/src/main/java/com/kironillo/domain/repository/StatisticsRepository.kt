package com.kironillo.domain.repository

import com.kironillo.domain.model.Statistics
import com.kironillo.domain.model.TaskDifficulty

/**
 * Репозиторий агрегированной статистики по заданиям.
 */
interface StatisticsRepository {
    /**
     * Возвращает статистику в разрезе тем.
     *
     * @return Статистика, сгруппированная по названиям тем.
     */
    suspend fun getStatisticsByTopics(): Map<String, Statistics>

    /**
     * Возвращает статистику в разрезе уровней сложности.
     *
     * @return Статистика, сгруппированная по сложности заданий.
     */
    suspend fun getStatisticsByDifficulty(): Map<TaskDifficulty, Statistics>
}
