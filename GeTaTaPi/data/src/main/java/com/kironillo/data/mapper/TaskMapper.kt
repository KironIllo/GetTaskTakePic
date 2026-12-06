package com.kironillo.data.mapper

import com.kironillo.data.local.entity.TaskEntity
import com.kironillo.data.remote.dto.TaskDto
import com.kironillo.domain.model.Task
import com.kironillo.domain.model.TaskDifficulty

/**
 * Преобразует DTO задания с сервера в доменную модель.
 *
 * @return Задание для слоя domain.
 */
fun TaskDto.toDomain(): Task {
    return Task(
        id = id,
        topic = topicTitle,
        difficulty = TaskDifficulty.valueOf(difficulty.uppercase()),
        targetObject = prompt,
    )
}


/**
 * Преобразует локальную сущность задания в доменную модель.
 *
 * @return Задание для слоя domain.
 */
fun TaskEntity.toDomain(): Task = Task(
    id = id,
    topic = topic,
    difficulty = TaskDifficulty.valueOf(difficulty),
    targetObject = targetObject,
)

/**
 * Преобразует доменное задание в сущность для локального кэша.
 *
 * @return Сущность задания с текущим временем кэширования.
 */
fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    topic = topic,
    difficulty = difficulty.name,
    targetObject = targetObject,
    cachedAt = System.currentTimeMillis()
)
