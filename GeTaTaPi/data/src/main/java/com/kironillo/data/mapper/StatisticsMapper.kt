package com.kironillo.data.mapper

import com.kironillo.data.remote.dto.CompletedTaskDto
import com.kironillo.data.remote.dto.UserStatisticsDto
import com.kironillo.domain.model.CompletedTask
import com.kironillo.domain.model.TaskDifficulty
import com.kironillo.domain.model.UserStatistics

/**
 * Преобразует DTO статистики пользователя в доменную модель.
 *
 * @return Статистика пользователя для слоя domain.
 */
fun UserStatisticsDto.toDomain(): UserStatistics =
    UserStatistics(
        completedCount = completedCount,
        passedCount = passedCount,
        currentStreak = currentStreak,
        bestStreak = bestStreak,
        lastActivityDate = lastActivityDate,
        completedTasks = completedTasks.map { it.toDomain() },
    )

private fun CompletedTaskDto.toDomain(): CompletedTask =
    CompletedTask(
        id = id,
        topicTitle = topicTitle,
        difficulty = difficulty.toTaskDifficulty(),
        prompt = prompt,
        completedAt = completedAt,
    )

private fun String.toTaskDifficulty(): TaskDifficulty =
    runCatching { TaskDifficulty.valueOf(uppercase()) }.getOrDefault(TaskDifficulty.EASY)
