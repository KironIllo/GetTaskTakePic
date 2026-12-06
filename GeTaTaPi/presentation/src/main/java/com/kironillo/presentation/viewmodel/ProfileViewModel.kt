package com.kironillo.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kironillo.domain.repository.AuthRepository
import com.kironillo.domain.usecase.auth.LogoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel экрана профиля пользователя.
 *
 * @property logoutUseCase Сценарий выхода из аккаунта.
 * @property authRepository Репозиторий для получения идентификатора пользователя.
 */
@HiltViewModel
class ProfileViewModel
    @Inject
    constructor(
        private val logoutUseCase: LogoutUseCase,
        private val authRepository: AuthRepository,
    ) : ViewModel() {
        private val _userId = MutableStateFlow("")

        /** Идентификатор текущего пользователя для отображения в профиле. */
        val userId = _userId.asStateFlow()

        private val _isLoggingOut = MutableStateFlow(false)

        /** Признак выполнения выхода из аккаунта. */
        val isLoggingOut = _isLoggingOut.asStateFlow()

        private val _logoutError = MutableStateFlow<String?>(null)

        /** Ошибка выхода из аккаунта или `null`. */
        val logoutError = _logoutError.asStateFlow()

        init {
            viewModelScope.launch {
                _userId.value = runCatching { authRepository.getUserId() }
                    .getOrNull() ?: "Не удалось получить ID пользователя"
            }
        }

        /**
         * Выполняет выход из аккаунта.
         *
         * @param onSuccess Колбэк, вызываемый после успешного выхода.
         */
        fun logout(onSuccess: () -> Unit) {
            if (_isLoggingOut.value) return
            viewModelScope.launch {
                _isLoggingOut.value = true
                _logoutError.value = null
                try {
                    logoutUseCase()
                    onSuccess()
                } catch (error: Exception) {
                    _logoutError.value = error.message ?: "Не удалось выйти из аккаунта"
                } finally {
                    _isLoggingOut.value = false
                }
            }
        }
    }
