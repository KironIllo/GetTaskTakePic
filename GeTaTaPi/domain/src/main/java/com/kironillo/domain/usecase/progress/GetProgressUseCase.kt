package com.kironillo.domain.usecase.progress

import com.kironillo.domain.model.Progress
import com.kironillo.domain.repository.ProgressRepository
import com.kironillo.domain.result.DomainError
import com.kironillo.domain.result.DomainException
import com.kironillo.domain.result.DomainResult

/**
 * Сценарий получения прогресса пользователя.
 *
 * @property progressRepository Репозиторий прогресса.
 */
class GetProgressUseCase(
    private val progressRepository: ProgressRepository
) {
    /**
     * Загружает текущий прогресс и преобразует исключения в доменный результат.
     *
     * @return Прогресс пользователя или типизированная доменная ошибка.
     */
    suspend operator fun invoke(): DomainResult<Progress> {
        return try {
            val progress = progressRepository.getProgress()
            DomainResult.Success(progress)
        } catch (exception: DomainException) {
            DomainResult.Error(exception.domainError)
        } catch (_: Exception) {
            DomainResult.Error(DomainError.Unknown)
        }
    }
}
