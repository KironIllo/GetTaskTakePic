package com.kironillo.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.kironillo.domain.model.PermissionStatus
import com.kironillo.domain.model.PermissionType
import com.kironillo.domain.repository.HardwarePermissionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * ViewModel экрана аппаратных разрешений.
 *
 * @property repository Репозиторий статусов разрешений.
 */
@HiltViewModel
class PermissionsViewModel
    @Inject
    constructor(
        private val repository: HardwarePermissionRepository,
    ) : ViewModel() {
        /**
         * Возвращает текущий статус разрешения.
         *
         * @param type Тип разрешения.
         * @return Статус разрешения.
         */
        fun getStatus(type: PermissionType): PermissionStatus = repository.getPermissionStatus(type)

        /**
         * Возвращает обоснование запроса разрешения.
         *
         * @param type Тип разрешения.
         * @return Текст-обоснование для пользователя.
         */
        fun getRationale(type: PermissionType): String = repository.getRationale(type)

        /**
         * Проверяет, отклонено ли разрешение навсегда.
         *
         * @param type Тип разрешения.
         * @return `true`, если разрешение отклонено навсегда.
         */
        fun isPermanentlyDenied(type: PermissionType): Boolean = repository.isPermanentlyDenied(type)
    }
