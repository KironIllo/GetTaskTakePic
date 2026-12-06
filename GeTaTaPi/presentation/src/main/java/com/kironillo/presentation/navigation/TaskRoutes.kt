package com.kironillo.presentation.navigation

import kotlinx.serialization.Serializable

/**
 * Типобезопасный маршрут экрана задания.
 *
 * @property taskId Идентификатор задания.
 * @property topic Тема задания.
 * @property difficulty Сложность задания в строковом виде.
 * @property targetObject Объект, который нужно сфотографировать.
 */
@Serializable
data class TaskRoute(
    val taskId: String,
    val topic: String,
    val difficulty: String,
    val targetObject: String,
)

/**
 * Типобезопасный маршрут экрана проверки фотографии.
 *
 * @property taskId Идентификатор задания.
 * @property photoUri URI выбранной фотографии.
 */
@Serializable
data class ReviewRoute(
    val taskId: String,
    val photoUri: String,
)
