package com.kironillo.presentation.viewmodel

import com.kironillo.domain.model.PermissionStatus
import com.kironillo.domain.model.PermissionType
import com.kironillo.presentation.testutil.FakeHardwarePermissionRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Тесты ViewModel разрешений: статус, обоснование и постоянный отказ.
 */
class PermissionsViewModelTest {
    @Test
    fun `returns permission status`() {
        val repository =
            FakeHardwarePermissionRepository(status = PermissionStatus.PERMANENTLY_DENIED)
        val viewModel = PermissionsViewModel(repository)

        assertEquals(
            PermissionStatus.PERMANENTLY_DENIED,
            viewModel.getStatus(PermissionType.LOCATION),
        )
    }

    @Test
    fun `returns rationale text`() {
        val repository = FakeHardwarePermissionRepository(rationale = "Нужна камера")
        val viewModel = PermissionsViewModel(repository)

        assertEquals("Нужна камера", viewModel.getRationale(PermissionType.CAMERA))
    }

    @Test
    fun `reports permanently denied permission`() {
        val repository = FakeHardwarePermissionRepository(permanentlyDenied = true)
        val viewModel = PermissionsViewModel(repository)

        assertTrue(viewModel.isPermanentlyDenied(PermissionType.CAMERA))
    }

    @Test
    fun `reports permission that can be requested again`() {
        val repository = FakeHardwarePermissionRepository(permanentlyDenied = false)
        val viewModel = PermissionsViewModel(repository)

        assertFalse(viewModel.isPermanentlyDenied(PermissionType.LOCATION))
    }
}
