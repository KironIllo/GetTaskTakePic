package com.kironillo.data.hardware

import com.kironillo.domain.hardware.GeoPoint
import com.kironillo.domain.hardware.LocationProvider

/**
 * Фейковый провайдер геолокации для unit-тестов.
 *
 * @property nextLocation Координаты, которые вернёт фейк.
 * @property shouldThrow Признак имитации ошибки получения координат.
 * @property isEnabled Признак включённой системной геолокации.
 */
class FakeLocationProvider(
    var nextLocation: GeoPoint? = null,
    var shouldThrow: Boolean = false,
    var isEnabled: Boolean = false
) : LocationProvider {
    override suspend fun getCurrentLocation(): GeoPoint? {
        if (shouldThrow) throw RuntimeException("Location error")
        return nextLocation
    }

    override fun isSystemLocationEnabled() = isEnabled
}
