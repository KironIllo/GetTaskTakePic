package com.kironillo.domain.model

/**
 * Разрешение, необходимое приложению для работы с камерой и геолокацией.
 *
 * @property manifestName Полное имя разрешения в AndroidManifest.
 */
enum class PermissionType(val manifestName: String) {
    /** Доступ к камере. */
    CAMERA("android.permission.CAMERA"),

    /** Доступ к точной геолокации. */
    LOCATION("android.permission.ACCESS_FINE_LOCATION")
}
