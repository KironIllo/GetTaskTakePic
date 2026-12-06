package com.kironillo.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kironillo.domain.hardware.LocationProvider
import com.kironillo.domain.model.PermissionStatus
import com.kironillo.domain.model.PermissionType
import com.kironillo.domain.repository.HardwarePermissionRepository
import com.kironillo.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Причина недоступности геолокации.
 */
enum class GeolocationIssue {
    /** Нет разрешения на геолокацию. */
    PERMISSION,

    /** Системная геолокация выключена. */
    GPS,
}

/**
 * Состояние экрана настроек.
 *
 * @property isLoading Признак первоначальной загрузки настроек.
 * @property geolocationEnabled Включена ли геолокация для фотографий.
 * @property notificationsEnabled Включены ли уведомления.
 * @property themeMode Выбранный режим темы.
 */
data class SettingsUiState(
    val isLoading: Boolean = true,
    val geolocationEnabled: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val themeMode: String = "SYSTEM",
)

/**
 * ViewModel экрана настроек.
 *
 * @property settingsRepository Репозиторий пользовательских настроек.
 * @property permissionRepository Репозиторий аппаратных разрешений.
 * @property locationProvider Провайдер состояния системной геолокации.
 */
@HiltViewModel
class SettingsViewModel
    @Inject
    constructor(
        private val settingsRepository: SettingsRepository,
        private val permissionRepository: HardwarePermissionRepository,
        private val locationProvider: LocationProvider,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(SettingsUiState())

        /** Наблюдаемое состояние экрана настроек. */
        val uiState = _uiState.asStateFlow()

        init {
            viewModelScope.launch {
                combine(
                    settingsRepository.observeThemeMode(),
                    kotlinx.coroutines.flow.flow {
                        emit(settingsRepository.isGeolocationEnabled() to settingsRepository.areNotificationsEnabled())
                    },
                ) { theme, toggles ->
                    SettingsUiState(false, toggles.first, toggles.second, theme)
                }.collect { _uiState.value = it }
            }
        }

        /**
         * Включает или выключает геолокацию для фотографий.
         *
         * @param enabled Новое значение настройки.
         */
        fun setGeolocationEnabled(enabled: Boolean) {
            viewModelScope.launch {
                settingsRepository.setGeolocationEnabled(enabled)
                _uiState.value = _uiState.value.copy(geolocationEnabled = enabled)
            }
        }

        /**
         * Включает или выключает уведомления.
         *
         * @param enabled Новое значение настройки.
         */
        fun setNotificationsEnabled(enabled: Boolean) {
            viewModelScope.launch {
                settingsRepository.setNotificationsEnabled(enabled)
                _uiState.value = _uiState.value.copy(notificationsEnabled = enabled)
            }
        }

        /**
         * Устанавливает режим темы оформления.
         *
         * @param mode Идентификатор режима темы.
         */
        fun setThemeMode(mode: String) {
            viewModelScope.launch {
                settingsRepository.setThemeMode(mode)
                _uiState.value = _uiState.value.copy(themeMode = mode)
            }
        }

        /**
         * Проверяет, можно ли сейчас использовать геолокацию.
         *
         * @return `true`, если разрешение выдано и системная геолокация включена.
         */
        fun canUseGeolocation(): Boolean {
            val permission = permissionRepository.getPermissionStatus(PermissionType.LOCATION)
            return permission == PermissionStatus.GRANTED && locationProvider.isSystemLocationEnabled()
        }

        /**
         * Возвращает причину недоступности геолокации.
         *
         * @return Причина недоступности или `null`, если геолокация доступна.
         */
        fun geolocationUnavailableReason(): GeolocationIssue? {
            val permission = permissionRepository.getPermissionStatus(PermissionType.LOCATION)
            return when {
                permission != PermissionStatus.GRANTED -> GeolocationIssue.PERMISSION
                !locationProvider.isSystemLocationEnabled() -> GeolocationIssue.GPS
                else -> null
            }
        }
    }
