package com.kironillo.domain.model

/**
 * Уровень сложности фото-задания.
 */
enum class TaskDifficulty {
    /** Простое задание. */
    EASY,

    /** Задание средней сложности. */
    MEDIUM,

    /** Сложное задание. */
    HARD
}

/**
 * Задание на поиск объекта и фотографирование.
 *
 * @property id Идентификатор задания.
 * @property topic Тема задания.
 * @property difficulty Уровень сложности задания.
 * @property targetObject Объект, который нужно найти и сфотографировать.
 */
data class Task(
    val id: String,
    val topic: String,
    val difficulty: TaskDifficulty,
    val targetObject: String
)
