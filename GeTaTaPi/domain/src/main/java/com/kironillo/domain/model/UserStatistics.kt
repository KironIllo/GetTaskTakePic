package com.kironillo.domain.model

/**
 * Успешно выполненное задание в статистике пользователя.
 *
 * @property id Идентификатор выполненного задания.
 * @property topicTitle Название темы задания.
 * @property difficulty Уровень сложности задания.
 * @property prompt Текст задания.
 * @property completedAt Дата выполнения в ISO-формате или `null`.
 */
data class CompletedTask(
    val id: String,
    val topicTitle: String,
    val difficulty: TaskDifficulty,
    val prompt: String,
    val completedAt: String?,
)

/**
 * Сводная статистика пользователя для экрана профиля.
 *
 * @property completedCount Общее число выполненных заданий.
 * @property passedCount Число заданий, прошедших проверку.
 * @property currentStreak Текущая серия выполненных заданий.
 * @property bestStreak Лучшая серия выполненных заданий.
 * @property lastActivityDate Дата последней активности в ISO-формате или `null`.
 * @property completedTasks Список последних выполненных заданий.
 */
data class UserStatistics(
    val completedCount: Int,
    val passedCount: Int,
    val currentStreak: Int,
    val bestStreak: Int,
    val lastActivityDate: String?,
    val completedTasks: List<CompletedTask>,
)
