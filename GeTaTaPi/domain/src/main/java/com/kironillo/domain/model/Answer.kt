package com.kironillo.domain.model

/**
 * Результат проверки фотографии по теме задания.
 *
 * @property passed Признак успешного прохождения проверки.
 * @property details Пояснение от проверяющей модели или `null`, если пояснений нет.
 */
data class Answer(
    val passed: Boolean,
    val details: String?
)
