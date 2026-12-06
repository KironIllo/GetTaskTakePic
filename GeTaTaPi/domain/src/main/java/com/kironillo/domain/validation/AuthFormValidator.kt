package com.kironillo.domain.validation

/**
 * Чистая доменная валидация формы входа и регистрации.
 *
 * Не зависит от Android и UI, поэтому легко покрывается локальными unit-тестами.
 */
object AuthFormValidator {
    /**
     * Ошибки валидации полей формы.
     *
     * @property email Сообщение об ошибке email или `null`, если поле корректно.
     * @property password Сообщение об ошибке пароля или `null`, если поле корректно.
     * @property confirmPassword Сообщение об ошибке подтверждения пароля или `null`.
     */
    data class Errors(
        val email: String? = null,
        val password: String? = null,
        val confirmPassword: String? = null,
    ) {
        /**
         * Признак того, что все поля формы прошли валидацию.
         */
        val isValid: Boolean
            get() = email == null && password == null && confirmPassword == null

        /**
         * Первое найденное сообщение об ошибке, подходящее для показа пользователю.
         */
        val firstError: String?
            get() = email ?: password ?: confirmPassword
    }

    /**
     * Проверяет email, пароль и подтверждение пароля.
     *
     * @param email Введённый email; пробелы по краям игнорируются.
     * @param password Введённый пароль.
     * @param confirmPassword Повтор пароля; проверяется только при регистрации.
     * @param isRegistration Признак регистрации, требующей подтверждения пароля.
     * @return Ошибки по каждому полю формы.
     */
    fun validate(
        email: String,
        password: String,
        confirmPassword: String = "",
        isRegistration: Boolean,
    ): Errors {
        val normalizedEmail = email.trim()
        val emailError = when {
            normalizedEmail.isBlank() -> "Введите email"
            !EMAIL_REGEX.matches(normalizedEmail) -> "Введите корректный email"
            else -> null
        }
        val passwordError = when {
            password.isBlank() -> "Введите пароль"
            password.length < MIN_PASSWORD_LENGTH ->
                "Пароль должен содержать минимум $MIN_PASSWORD_LENGTH символов"
            else -> null
        }
        val confirmationError = if (!isRegistration) {
            null
        } else when {
            confirmPassword.isBlank() -> "Повторите пароль"
            password != confirmPassword -> "Пароли не совпадают"
            else -> null
        }

        return Errors(
            email = emailError,
            password = passwordError,
            confirmPassword = confirmationError,
        )
    }

    private const val MIN_PASSWORD_LENGTH = 6
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)+$")
}
