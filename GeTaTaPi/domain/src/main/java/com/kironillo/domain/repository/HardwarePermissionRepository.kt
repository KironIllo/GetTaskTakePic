package com.kironillo.domain.repository

import com.kironillo.domain.model.PermissionStatus
import com.kironillo.domain.model.PermissionType

/**
 * Репозиторий состояния аппаратных разрешений Android.
 */
interface HardwarePermissionRepository {
    /**
     * Возвращает текущий статус разрешения.
     *
     * @param type Тип проверяемого разрешения.
     * @return Статус разрешения.
     */
    fun getPermissionStatus(type: PermissionType): PermissionStatus

    /**
     * Возвращает текст-обоснование для запроса разрешения.
     *
     * @param type Тип разрешения.
     * @return Пояснение, которое показывается пользователю перед запросом.
     */
    fun getRationale(type: PermissionType): String

    /**
     * Проверяет, отклонено ли разрешение навсегда.
     *
     * @param type Тип разрешения.
     * @return `true`, если система больше не покажет диалог запроса.
     */
    fun isPermanentlyDenied(type: PermissionType): Boolean

    /**
     * Отмечает, что разрешение было запрошено у пользователя.
     *
     * @param type Тип разрешения.
     */
    suspend fun markAsRequested(type: PermissionType)

    /**
     * Проверяет, запрашивалось ли разрешение ранее.
     *
     * @param type Тип разрешения.
     * @return `true`, если запрос уже выполнялся.
     */
    fun wasRequestedBefore(type: PermissionType): Boolean
}
