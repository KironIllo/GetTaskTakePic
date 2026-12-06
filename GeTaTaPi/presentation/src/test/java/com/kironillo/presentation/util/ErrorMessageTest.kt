package com.kironillo.presentation.util

import com.kironillo.domain.result.DomainError
import com.kironillo.domain.result.DomainException
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Тесты преобразования доменных ошибок и исключений в пользовательские сообщения.
 */
class ErrorMessageTest {
    @Test
    fun `maps every domain error`() {
        val expected =
            listOf(
                DomainError.Network to
                    "Нет подключения к интернету. Проверьте сеть и попробуйте снова.",
                DomainError.Server to
                    "Сервер временно недоступен (ошибка 5xx). Попробуйте ещё раз чуть позже.",
                DomainError.Timeout to
                    "Сервер не отвечает. Проверьте соединение и повторите попытку.",
                DomainError.Unauthorized to "Сессия истекла. Войдите в аккаунт заново.",
                DomainError.NotFound to
                    "Данные не найдены. Обновите экран и попробуйте снова.",
                DomainError.Validation to
                    "Сервер отклонил запрос. Проверьте введённые данные.",
                DomainError.Conflict to
                    "Это задание уже выполнено. Новый ответ отправить нельзя.",
                DomainError.Unknown to
                    "Не удалось выполнить запрос. Попробуйте ещё раз.",
            )

        expected.forEach { (error, message) ->
            assertEquals(message, error.toUserMessage())
        }
    }

    @Test
    fun `maps domain exception through its error`() {
        val exception = DomainException(DomainError.Conflict)

        assertEquals(
            "Это задание уже выполнено. Новый ответ отправить нельзя.",
            exception.toUserMessage(),
        )
    }

    @Test
    fun `uses exception message when present`() {
        assertEquals("boom", RuntimeException("boom").toUserMessage())
    }

    @Test
    fun `uses fallback for blank exception message`() {
        assertEquals("Не удалось", RuntimeException("  ").toUserMessage("Не удалось"))
    }
}
