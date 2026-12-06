package com.kironillo.data.remote.dto

/**
 * Выполненное задание в статистике пользователя.
 *
 * @property id Идентификатор задания.
 * @property topicTitle Название темы.
 * @property difficulty Сложность задания.
 * @property prompt Текст задания.
 * @property completedAt Дата выполнения или `null`.
 */
data class CompletedTaskDto(
    val id: String,
    val topicTitle: String,
    val difficulty: String,
    val prompt: String,
    val completedAt: String?,
)

/**
 * Статистика пользователя в ответе сервера.
 *
 * @property completedCount Общее число выполненных заданий.
 * @property passedCount Число заданий, прошедших проверку.
 * @property currentStreak Текущая серия выполнений.
 * @property bestStreak Лучшая серия выполнений.
 * @property lastActivityDate Дата последней активности или `null`.
 * @property completedTasks Последние выполненные задания.
 */
data class UserStatisticsDto(
    val completedCount: Int = 0,
    val passedCount: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastActivityDate: String? = null,
    val completedTasks: List<CompletedTaskDto> = emptyList(),
)
