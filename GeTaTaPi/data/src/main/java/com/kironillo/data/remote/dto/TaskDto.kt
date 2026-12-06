package com.kironillo.data.remote.dto

/**
 * Задание в ответе сервера.
 *
 * @property id Идентификатор задания.
 * @property topicId Идентификатор темы.
 * @property topicTitle Название темы.
 * @property difficulty Сложность задания.
 * @property prompt Текст задания.
 * @property status Статус задания.
 * @property createdAt Дата создания задания.
 * @property expiresAt Дата истечения задания или `null`.
 */
data class TaskDto(
    val id: String,
    val topicId: String,
    val topicTitle: String,
    val difficulty: String,
    val prompt: String,
    val status: String,
    val createdAt: String,
    val expiresAt: String?,
)

/**
 * Ответ со списком заданий.
 *
 * @property data Задания в ответе.
 */
data class TaskListResponseDto(
    val data: List<TaskDto>,
)
