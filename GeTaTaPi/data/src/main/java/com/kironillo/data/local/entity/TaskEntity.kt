package com.kironillo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Сущность задания в локальной базе данных.
 *
 * @property id Идентификатор задания.
 * @property topic Тема задания.
 * @property difficulty Сложность задания в строковом виде.
 * @property targetObject Объект, который нужно найти и сфотографировать.
 * @property cachedAt Время кэширования записи в миллисекундах.
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey
    val id: String,
    val topic: String,
    val difficulty: String,
    val targetObject: String,
    val cachedAt: Long = 0L
)
