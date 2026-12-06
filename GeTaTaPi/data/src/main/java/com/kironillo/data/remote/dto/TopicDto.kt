package com.kironillo.data.remote.dto

/**
 * Тема задания в ответе сервера.
 *
 * @property id Идентификатор темы.
 * @property code Машинный код темы.
 * @property title Название темы.
 * @property description Описание темы или `null`.
 * @property isActive Признак доступности темы.
 * @property sortOrder Порядок сортировки темы.
 */
data class TopicDto(
    val id: String,
    val code: String,
    val title: String,
    val description: String? = null,
    val isActive: Boolean = true,
    val sortOrder: Int = 0,
)

/**
 * Ответ со списком доступных тем.
 *
 * @property data Темы в ответе.
 */
data class TopicListResponseDto(val data: List<TopicDto>)
