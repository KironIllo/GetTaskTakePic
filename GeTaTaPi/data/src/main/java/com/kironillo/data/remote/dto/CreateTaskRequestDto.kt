package com.kironillo.data.remote.dto

/**
 * Запрос создания нового задания.
 *
 * @property topicId Идентификатор темы.
 * @property difficulty Уровень сложности задания.
 */
data class CreateTaskRequestDto(
    val topicId: String,
    val difficulty: String,
)
