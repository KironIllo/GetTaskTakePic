package com.kironillo.data.remote

import com.kironillo.data.remote.connectivity.NetworkConnectivity
import com.kironillo.domain.result.DomainError
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Преобразует сетевые и HTTP-исключения в доменные ошибки.
 *
 * @property connectivity Проверка подключения, помогающая отличить сетевую ошибку от серверной.
 */
class NetworkErrorHandler(
    private val connectivity: NetworkConnectivity,
) {

    /**
     * Сопоставляет исключение с типом доменной ошибки.
     *
     * @param exception Исключение сетевого слоя.
     * @return Доменная ошибка, соответствующая исключению.
     */
    fun mapError(exception: Throwable): DomainError {
        return when (exception) {
            is SocketTimeoutException -> DomainError.Timeout

            is HttpException -> when (exception.code()) {
                401, 403 -> DomainError.Unauthorized
                404 -> DomainError.NotFound
                409 -> DomainError.Conflict
                400, 422 -> DomainError.Validation
                in 500..599 -> DomainError.Server
                else -> DomainError.Unknown
            }

            is IOException -> {
                if (connectivity.isConnected()) {
                    DomainError.Unknown
                } else {
                    DomainError.Network
                }
            }

            else -> DomainError.Unknown
        }
    }
}
