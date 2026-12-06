package com.kironillo.data.remote.auth

/**
 * Источник текущего токена доступа для сетевого слоя.
 */
fun interface TokenProvider {
    /**
     * Возвращает актуальный токен доступа.
     *
     * @return Токен доступа или `null`, если пользователь не авторизован.
     */
    fun getAccessToken(): String?
}
