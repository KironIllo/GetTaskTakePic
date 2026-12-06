package com.kironillo.data.remote.connectivity

/**
 * Абстракция проверки сетевого подключения.
 */
interface NetworkConnectivity {
    /**
     * Проверяет наличие подключения к интернету.
     *
     * @return `true`, если устройство онлайн.
     */
    fun isConnected(): Boolean
}
