package com.kironillo.domain.usecase.statistics

import com.kironillo.domain.model.Statistics
import com.kironillo.domain.model.TaskDifficulty
import com.kironillo.domain.repository.StatisticsRepository
import com.kironillo.domain.result.DomainError
import com.kironillo.domain.result.DomainException
import com.kironillo.domain.result.DomainResult

/**
 * Статистика по темам и уровням сложности, загруженная одним сценарием.
 *
 * @property byTopics Статистика в разрезе тем.
 * @property byDifficulty Статистика в разрезе сложности.
 */
data class StatisticsData(
    val byTopics: Map<String, Statistics>,
    val byDifficulty: Map<TaskDifficulty, Statistics>
)

/**
 * Сценарий загрузки статистики по темам и сложности.
 *
 * @property statisticsRepository Репозиторий статистики.
 */
class GetStatisticsUseCase(
    private val statisticsRepository: StatisticsRepository
) {
    /**
     * Загружает оба среза статистики и преобразует исключения в доменный результат.
     *
     * @return Статистика по темам и сложности или типизированная доменная ошибка.
     */
    suspend operator fun invoke(): DomainResult<StatisticsData> {
        return try {
            val byTopics = statisticsRepository.getStatisticsByTopics()
            val byDifficulty = statisticsRepository.getStatisticsByDifficulty()
            DomainResult.Success(
                StatisticsData(
                byTopics,
                byDifficulty,
                )
            )
        } catch (exception: DomainException) {
            DomainResult.Error(exception.domainError)
        } catch (_: Exception) {
            DomainResult.Error(DomainError.Unknown)
        }
    }
}
