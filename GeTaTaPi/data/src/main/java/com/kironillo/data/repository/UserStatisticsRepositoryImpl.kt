package com.kironillo.data.repository

import com.kironillo.data.mapper.toDomain
import com.kironillo.data.remote.NetworkErrorHandler
import com.kironillo.data.remote.StatisticsApi
import com.kironillo.domain.model.UserStatistics
import com.kironillo.domain.repository.UserStatisticsRepository
import com.kironillo.domain.result.DomainException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Реализация репозитория статистики пользователя.
 *
 * @property statisticsApi API статистики.
 * @property errorHandler Преобразователь сетевых ошибок в доменные.
 */
@Singleton
class UserStatisticsRepositoryImpl @Inject constructor(
    private val statisticsApi: StatisticsApi,
    private val errorHandler: NetworkErrorHandler,
) : UserStatisticsRepository {

    /**
     * Загружает статистику пользователя с сервера.
     *
     * @return Статистика пользователя.
     */
    override suspend fun getUserStatistics(): UserStatistics =
        try {
            statisticsApi.getStatistics().toDomain()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: DomainException) {
            throw exception
        } catch (exception: HttpException) {
            throw DomainException(errorHandler.mapError(exception))
        } catch (exception: IOException) {
            throw DomainException(errorHandler.mapError(exception))
        }
}
