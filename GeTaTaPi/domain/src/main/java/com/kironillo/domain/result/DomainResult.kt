package com.kironillo.domain.result

/**
 * Результат выполнения доменной операции: успех с данными или типизированная ошибка.
 *
 * @param T Тип данных успешного результата.
 */
sealed class DomainResult<out T> {
    /**
     * Успешный результат операции.
     *
     * @property data Данные результата.
     */
    data class Success<T>(
        val data: T,
    ) : DomainResult<T>()

    /**
     * Неуспешный результат операции.
     *
     * @property error Причина ошибки.
     */
    data class Error(
        val error: DomainError,
    ) : DomainResult<Nothing>()
}

/**
 * Типизированная причина ошибки доменной операции.
 */
sealed class DomainError {
    /** Ошибка сети или отсутствие подключения. */
    data object Network : DomainError()

    /** Внутренняя ошибка сервера. */
    data object Server : DomainError()

    /** Пользователь не аутентифицирован или сессия истекла. */
    data object Unauthorized : DomainError()

    /** Запрошенный ресурс не найден. */
    data object NotFound : DomainError()

    /** Сервер отклонил входные данные. */
    data object Validation : DomainError()

    /** Конфликт состояния, например повторная отправка. */
    data object Conflict : DomainError()

    /** Неизвестная ошибка. */
    data object Unknown : DomainError()

    /** Превышено время ожидания ответа. */
    data object Timeout : DomainError()
}
