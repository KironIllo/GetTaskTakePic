package com.kironillo.data.remote.dto

/**
 * Данные текущего пользователя, полученные по токену доступа.
 *
 * @property id Идентификатор пользователя.
 * @property email Email пользователя.
 */
data class CurrentUserDto(
    val id: String,
    val email: String?,
)
