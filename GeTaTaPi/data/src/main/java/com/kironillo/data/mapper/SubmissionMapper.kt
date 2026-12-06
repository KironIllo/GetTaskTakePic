package com.kironillo.data.mapper

import com.kironillo.data.remote.dto.SubmissionHistoryItemDto
import com.kironillo.data.remote.dto.SubmissionStatusDto
import com.kironillo.domain.model.SubmissionHistoryItem
import com.kironillo.domain.model.SubmissionResult

/**
 * Преобразует DTO статуса отправки в доменную модель результата.
 *
 * @return Результат проверки фотографии.
 */
fun SubmissionStatusDto.toDomain(): SubmissionResult = SubmissionResult(
    id = id,
    status = status,
    passed = passed,
    feedback = feedback,
    confidence = confidence,
    checkedAt = checkedAt,
    latitude = latitude,
    longitude = longitude
)

/**
 * Преобразует DTO записи истории в доменную модель.
 *
 * @return Запись истории отправленных фотографий.
 */
fun SubmissionHistoryItemDto.toDomain(): SubmissionHistoryItem = SubmissionHistoryItem(
    id = id,
    taskId = taskId,
    storagePath = storagePath,
    status = status,
    passed = passed,
    feedback = feedback,
    confidence = confidence,
    createdAt = createdAt,
    checkedAt = checkedAt,
    latitude = latitude,
    longitude = longitude,
)
