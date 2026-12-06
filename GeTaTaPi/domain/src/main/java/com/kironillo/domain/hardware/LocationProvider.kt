package com.kironillo.domain.hardware

/**
 * Географическая точка, используемая для геометки фотографии.
 *
 * @property latitude Широта в градусах.
 * @property longitude Долгота в градусах.
 */
data class GeoPoint(val latitude: Double, val longitude: Double)

/**
 * Источник текущего местоположения устройства.
 *
 * Абстрагирует работу с системными сервисами геолокации и позволяет подменять
 * их в тестах.
 */
interface LocationProvider {
    /**
     * Возвращает текущие координаты устройства.
     *
     * @return Координаты или `null`, если местоположение недоступно.
     */
    suspend fun getCurrentLocation(): GeoPoint?

    /**
     * Проверяет, включена ли геолокация в системе.
     *
     * @return `true`, если системная геолокация включена.
     */
    fun isSystemLocationEnabled(): Boolean
}
