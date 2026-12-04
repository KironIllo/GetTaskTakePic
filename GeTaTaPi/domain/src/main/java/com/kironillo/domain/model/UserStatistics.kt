package com.kironillo.domain.model

data class CompletedTask(
    val id: String,
    val topicTitle: String,
    val difficulty: TaskDifficulty,
    val prompt: String,
    val completedAt: String?,
)

data class UserStatistics(
    val completedCount: Int,
    val passedCount: Int,
    val currentStreak: Int,
    val bestStreak: Int,
    val lastActivityDate: String?,
    val completedTasks: List<CompletedTask>,
)
