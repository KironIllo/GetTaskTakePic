package com.kironillo.data.remote.dto

data class CompletedTaskDto(
    val id: String,
    val topicTitle: String,
    val difficulty: String,
    val prompt: String,
    val completedAt: String?,
)

data class UserStatisticsDto(
    val completedCount: Int = 0,
    val passedCount: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastActivityDate: String? = null,
    val completedTasks: List<CompletedTaskDto> = emptyList(),
)
