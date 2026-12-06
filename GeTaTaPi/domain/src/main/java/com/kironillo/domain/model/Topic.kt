package com.kironillo.domain.model

/**
 * Тема, по которой можно получить задание.
 *
 * @property id Идентификатор темы.
 * @property title Название темы.
 */
data class Topic(
    val id: String,
    val title: String,
)
