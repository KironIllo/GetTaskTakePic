package com.kironillo.domain.usecase.statistics

import com.kironillo.domain.model.UserStatistics
import com.kironillo.domain.repository.UserStatisticsRepository
import com.kironillo.domain.result.DomainError
import com.kironillo.domain.result.DomainException
import com.kironillo.domain.result.DomainResult

/**
 * Сценарий загрузки персональной статистики пользователя.
 *
 * @property repository Репозиторий статистики пользователя.
 */
class GetUserStatisticsUseCase(
    private val repository: UserStatisticsRepository,
) {
    /**
     * Загружает статистику и преобразует исключения в доменный результат.
     *
     * @return Статистика пользователя или типизированная доменная ошибка.
     */
    suspend operator fun invoke(): DomainResult<UserStatistics> =
        try {
            DomainResult.Success(repository.getUserStatistics())
        } catch (exception: DomainException) {
            DomainResult.Error(exception.domainError)
        } catch (_: Exception) {
            DomainResult.Error(DomainError.Unknown)
        }
}
