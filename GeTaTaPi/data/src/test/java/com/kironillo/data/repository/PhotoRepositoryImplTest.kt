package com.kironillo.data.repository

import android.content.Context
import com.kironillo.data.local.datastore.AuthSessionDataStore
import com.kironillo.data.remote.NetworkErrorHandler
import com.kironillo.data.remote.SignedUrlResponse
import com.kironillo.data.remote.StorageApi
import com.kironillo.data.remote.SubmissionApi
import com.kironillo.data.remote.connectivity.NetworkConnectivity
import com.kironillo.data.remote.dto.SubmissionHistoryItemDto
import com.kironillo.data.remote.dto.SubmissionHistoryPageDto
import com.kironillo.data.remote.dto.SubmissionHistoryResponseDto
import com.kironillo.data.remote.dto.SubmissionStatusDto
import com.kironillo.domain.result.DomainError
import com.kironillo.domain.result.DomainException
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException

/**
 * Тесты репозитория фотографий: ссылки, статус, история и недоступные операции.
 */
class PhotoRepositoryImplTest {

    private val storageApi: StorageApi = mockk()
    private val submissionApi: SubmissionApi = mockk()
    private val sessionDataStore: AuthSessionDataStore = mockk(relaxed = true)
    private val connectivity = FakeNetworkConnectivity()
    private val repository =
        PhotoRepositoryImpl(
            context = mockk<Context>(relaxed = true),
            authSessionDataStore = sessionDataStore,
            storageApi = storageApi,
            submissionApi = submissionApi,
            errorHandler = NetworkErrorHandler(connectivity),
            supabaseUrl = "https://example.supabase.co/",
        )

    @Test
    fun `keeps absolute signed photo url`() = runBlocking {
        coEvery { storageApi.createSignedUrl("path", any()) } returns
            SignedUrlResponse("https://cdn.example.com/photo.jpg")

        assertEquals(
            "https://cdn.example.com/photo.jpg",
            repository.getPhotoUrl("path"),
        )
    }

    @Test
    fun `joins signed path with supabase url`() = runBlocking {
        coEvery { storageApi.createSignedUrl("path", any()) } returns
            SignedUrlResponse("/object/sign/photo.jpg?token=1")

        assertEquals(
            "https://example.supabase.co/storage/v1/object/sign/photo.jpg?token=1",
            repository.getPhotoUrl("path"),
        )
    }

    @Test
    fun `adds separator for signed path without slash`() = runBlocking {
        coEvery { storageApi.createSignedUrl("path", any()) } returns
            SignedUrlResponse("object/sign/photo.jpg")

        assertEquals(
            "https://example.supabase.co/storage/v1/object/sign/photo.jpg",
            repository.getPhotoUrl("path"),
        )
    }

    @Test
    fun `maps submission status with coordinates`() = runBlocking {
        coEvery { submissionApi.getSubmission("submission-1") } returns statusDto()

        val result = repository.getSubmissionStatus("submission-1")

        assertEquals("submission-1", result.id)
        assertEquals("completed", result.status)
        assertEquals(true, result.passed)
        assertEquals("ok", result.feedback)
        assertEquals(0.9, result.confidence)
        assertEquals("2026-01-01T10:01:00Z", result.checkedAt)
        assertEquals(55.75, result.latitude)
        assertEquals(37.61, result.longitude)
    }

    @Test
    fun `maps history page`() = runBlocking {
        coEvery { submissionApi.getSubmissions(20, "cursor-1") } returns
            SubmissionHistoryResponseDto(
                data =
                    listOf(
                        SubmissionHistoryItemDto(
                            id = "submission-1",
                            taskId = "task-1",
                            storagePath = "user/task/photo.jpg",
                            status = "completed",
                            passed = true,
                            feedback = "ok",
                            confidence = 0.9,
                            createdAt = "2026-01-01T10:00:00Z",
                            checkedAt = null,
                            latitude = 55.75,
                            longitude = 37.61,
                        ),
                    ),
                page = SubmissionHistoryPageDto(limit = 20, nextCursor = null),
            )

        val result = repository.getSubmissionHistory(20, "cursor-1")

        assertEquals(1, result.items.size)
        assertEquals("submission-1", result.items.first().id)
        assertEquals(55.75, result.items.first().latitude)
        assertNull(result.nextCursor)
    }

    @Test
    fun `maps http error for status request`() {
        coEvery { submissionApi.getSubmission(any()) } throws httpException(404)

        val exception =
            assertThrows(DomainException::class.java) {
                runBlocking { repository.getSubmissionStatus("missing") }
            }

        assertEquals(DomainError.NotFound, exception.domainError)
    }

    @Test
    fun `maps offline error for history request`() {
        connectivity.connected = false
        coEvery { submissionApi.getSubmissions(any(), any()) } throws IOException()

        val exception =
            assertThrows(DomainException::class.java) {
                runBlocking { repository.getSubmissionHistory(20, null) }
            }

        assertEquals(DomainError.Network, exception.domainError)
    }

    @Test
    fun `check photo is not supported`() {
        assertThrows(UnsupportedOperationException::class.java) {
            runBlocking { repository.checkPhoto("Природа", "file:///photo.jpg") }
        }
    }

    @Test
    fun `save photo is not supported`() {
        assertThrows(UnsupportedOperationException::class.java) {
            runBlocking { repository.savePhoto("file:///photo.jpg", 55.75, 37.61) }
        }
    }

    @Test
    fun `submit photo fails without authenticated user`() {
        coEvery { sessionDataStore.getUserId() } returns null

        assertThrows(IllegalStateException::class.java) {
            runBlocking {
                repository.submitPhoto("task-1", "file:///photo.jpg", "key-1")
            }
        }
    }

    private fun statusDto(): SubmissionStatusDto =
        SubmissionStatusDto(
            id = "submission-1",
            taskId = "task-1",
            storagePath = "user/task/photo.jpg",
            status = "completed",
            passed = true,
            feedback = "ok",
            confidence = 0.9,
            createdAt = "2026-01-01T10:00:00Z",
            checkedAt = "2026-01-01T10:01:00Z",
            latitude = 55.75,
            longitude = 37.61,
        )

    private class FakeNetworkConnectivity(
        var connected: Boolean = true,
    ) : NetworkConnectivity {
        override fun isConnected(): Boolean = connected
    }
}
