package com.kironillo.domain.model

/**
 * Прогресс пользователя по ежедневным заданиям.
 *
 * @property currentStreak Текущая серия выполненных заданий подряд.
 * @property longestStreak Лучшая серия выполненных заданий.
 * @property totalCompletedTasks Общее число выполненных заданий.
 * @property lastActivityDate Дата последней активности в ISO-формате или `null`.
 */
data class Progress(
    val currentStreak: Int,
    val longestStreak: Int,
    val totalCompletedTasks: Int,
    val lastActivityDate: String?
)
