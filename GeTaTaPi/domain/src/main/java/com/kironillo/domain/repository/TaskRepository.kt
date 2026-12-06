package com.kironillo.domain.repository

import com.kironillo.domain.model.Task
import com.kironillo.domain.model.TaskDifficulty
import com.kironillo.domain.model.Topic

/**
 * Репозиторий заданий и доступных тем.
 */
interface TaskRepository {
    /**
     * Создаёт новое задание по теме и сложности.
     *
     * @param topic Тема задания.
     * @param difficulty Желаемый уровень сложности.
     * @return Созданное задание.
     */
    suspend fun createTask(
        topic: String,
        difficulty: TaskDifficulty,
    ): Task

    /**
     * Находит задание по идентификатору.
     *
     * @param id Идентификатор задания.
     * @return Задание или `null`, если оно не найдено.
     */
    suspend fun getTaskById(id: String): Task?

    /**
     * Возвращает список доступных заданий.
     *
     * @return Все задания, доступные пользователю.
     */
    suspend fun getTasks(): List<Task>

    /**
     * Возвращает список доступных тем.
     *
     * @return Темы для выбора задания.
     */
    suspend fun getTopics(): List<Topic>
}
