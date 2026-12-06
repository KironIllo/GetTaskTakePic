package com.kironillo.domain.model

/**
 * Статистика по группе заданий, выделенной темой или сложностью.
 *
 * @property totalTasks Общее число заданий в группе.
 * @property completedTasks Число успешно выполненных заданий.
 * @property failedTasks Число заданий, не прошедших проверку.
 * @property successRate Доля успешных заданий от общего числа.
 */
data class Statistics(
    val totalTasks: Int,
    val completedTasks: Int,
    val failedTasks: Int,
    val successRate: Float
)
