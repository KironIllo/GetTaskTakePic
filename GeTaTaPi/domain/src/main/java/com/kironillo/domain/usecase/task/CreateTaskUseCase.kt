package com.kironillo.domain.usecase.task

import com.kironillo.domain.model.Task
import com.kironillo.domain.model.TaskDifficulty
import com.kironillo.domain.repository.TaskRepository
import com.kironillo.domain.result.DomainError
import com.kironillo.domain.result.DomainException
import com.kironillo.domain.result.DomainResult

/**
 * Сценарий создания нового задания.
 *
 * @property taskRepository Репозиторий заданий.
 */
class CreateTaskUseCase(
    private val taskRepository: TaskRepository,
) {
    /**
     * Создаёт задание по теме и сложности.
     *
     * @param topic Тема задания.
     * @param difficulty Уровень сложности.
     * @return Созданное задание или типизированная доменная ошибка.
     */
    suspend operator fun invoke(
        topic: String,
        difficulty: TaskDifficulty,
    ): DomainResult<Task> {
        return try {
            val task = taskRepository.createTask(topic, difficulty)
            DomainResult.Success(task)
        } catch (exception: DomainException) {
            DomainResult.Error(exception.domainError)
        } catch (_: Exception) {
            DomainResult.Error(DomainError.Unknown)
        }
    }
}
