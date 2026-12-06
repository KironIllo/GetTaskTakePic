package com.kironillo.domain.usecase.task

import com.kironillo.domain.model.Task
import com.kironillo.domain.repository.TaskRepository
import com.kironillo.domain.result.DomainError
import com.kironillo.domain.result.DomainException
import com.kironillo.domain.result.DomainResult
import kotlin.coroutines.cancellation.CancellationException

/**
 * Сценарий загрузки списка доступных заданий.
 *
 * @property taskRepository Репозиторий заданий.
 */
class GetTasksUseCase(
    private val taskRepository: TaskRepository,
) {
    /**
     * Загружает задания и преобразует исключения в доменный результат.
     *
     * Отмена корутины пробрасывается дальше, чтобы не скрывать отмену области видимости.
     *
     * @return Список заданий или типизированная доменная ошибка.
     */
    suspend operator fun invoke(): DomainResult<List<Task>> {
        return try {
            DomainResult.Success(taskRepository.getTasks())
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: DomainException) {
            DomainResult.Error(exception.domainError)
        } catch (_: Exception) {
            DomainResult.Error(DomainError.Unknown)
        }
    }
}
