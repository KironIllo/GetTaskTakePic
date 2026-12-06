package com.kironillo.domain.repository

import com.kironillo.domain.model.Progress

/**
 * Репозиторий прогресса пользователя по заданиям.
 */
interface ProgressRepository {
    /**
     * Возвращает текущий прогресс пользователя.
     *
     * @return Серии и общее число выполненных заданий.
     */
    suspend fun getProgress(): Progress

    /**
     * Обновляет серию ежедневных выполнений после успешного задания.
     */
    suspend fun updateStreak()
}
