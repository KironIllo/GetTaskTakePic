package com.kironillo.domain.result

/**
 * Исключение доменного слоя, содержащее типизированную ошибку.
 *
 * @property domainError Доменная ошибка, ставшая причиной исключения.
 */
class DomainException(
    val domainError: DomainError,
) : RuntimeException()
