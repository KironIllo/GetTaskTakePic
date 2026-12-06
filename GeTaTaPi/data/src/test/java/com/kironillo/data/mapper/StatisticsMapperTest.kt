package com.kironillo.data.mapper

import com.kironillo.data.remote.dto.CompletedTaskDto
import com.kironillo.data.remote.dto.UserStatisticsDto
import com.kironillo.domain.model.TaskDifficulty
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Тесты маппинга DTO статистики, включая неизвестную сложность.
 */
class StatisticsMapperTest {

    @Test
    fun `maps summary and completed tasks`() {
        val dto =
            UserStatisticsDto(
                completedCount = 3,
                passedCount = 2,
                currentStreak = 1,
                bestStreak = 4,
                lastActivityDate = "2026-01-01",
                completedTasks =
                    listOf(
                        CompletedTaskDto(
                            id = "task-1",
                            topicTitle = "Природа",
                            difficulty = "hard",
                            prompt = "Найдите дерево",
                            completedAt = "2026-01-01T10:00:00Z",
                        ),
                    ),
            )

        val result = dto.toDomain()

        assertEquals(3, result.completedCount)
        assertEquals(2, result.passedCount)
        assertEquals(1, result.currentStreak)
        assertEquals(4, result.bestStreak)
        assertEquals("2026-01-01", result.lastActivityDate)
        assertEquals(1, result.completedTasks.size)
        assertEquals("task-1", result.completedTasks.first().id)
        assertEquals("Природа", result.completedTasks.first().topicTitle)
        assertEquals(TaskDifficulty.HARD, result.completedTasks.first().difficulty)
        assertEquals("Найдите дерево", result.completedTasks.first().prompt)
        assertEquals("2026-01-01T10:00:00Z", result.completedTasks.first().completedAt)
    }

    @Test
    fun `falls back to easy for unknown difficulty`() {
        val dto =
            UserStatisticsDto(
                completedTasks =
                    listOf(
                        CompletedTaskDto(
                            id = "task-2",
                            topicTitle = "Архитектура",
                            difficulty = "unknown",
                            prompt = "Найдите мост",
                            completedAt = null,
                        ),
                    ),
            )

        val result = dto.toDomain()

        assertEquals(TaskDifficulty.EASY, result.completedTasks.first().difficulty)
        assertEquals(null, result.completedTasks.first().completedAt)
    }

    @Test
    fun `maps empty statistics`() {
        val result = UserStatisticsDto().toDomain()

        assertEquals(0, result.completedCount)
        assertEquals(0, result.passedCount)
        assertEquals(0, result.currentStreak)
        assertEquals(0, result.bestStreak)
        assertEquals(null, result.lastActivityDate)
        assertEquals(emptyList<Any>(), result.completedTasks)
    }
}
