package com.kironillo.presentation.ui.permissions

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kironillo.domain.model.PermissionStatus
import com.kironillo.presentation.R
import com.kironillo.presentation.testutil.TestModule
import com.kironillo.presentation.testutil.string
import com.kironillo.presentation.ui.theme.GeTaTaPiTheme
import com.kironillo.presentation.viewmodel.PermissionsViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI-тесты экрана разрешений: выданное, отклонённое и запрещённое навсегда разрешение.
 */
@RunWith(AndroidJUnit4::class)
class PermissionsScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun grantedPermissionsHideRequestButtons() {
        val module = TestModule()
        module.permissionRepository.status = PermissionStatus.GRANTED
        setContent(module.permissionsViewModel())

        compose.onAllNodesWithText(string(R.string.permission_granted)).assertCountEquals(2)
        compose.onAllNodesWithText(string(R.string.action_allow)).assertCountEquals(0)
    }

    @Test
    fun deniedPermissionsOfferAllowButton() {
        val module = TestModule()
        module.permissionRepository.status = PermissionStatus.DENIED
        setContent(module.permissionsViewModel())

        compose.onAllNodesWithText(string(R.string.permission_denied)).assertCountEquals(2)
        compose.onAllNodesWithText(string(R.string.action_allow)).assertCountEquals(2)
    }

    @Test
    fun permanentlyDeniedPermissionOffersSettings() {
        val module = TestModule()
        module.permissionRepository.status = PermissionStatus.PERMANENTLY_DENIED
        module.permissionRepository.permanentlyDenied = true
        setContent(module.permissionsViewModel())

        compose.onAllNodesWithText(string(R.string.permission_permanently_denied)).assertCountEquals(2)
        compose.onAllNodesWithText(string(R.string.action_settings)).assertCountEquals(2)
    }

    private fun setContent(viewModel: PermissionsViewModel) {
        compose.setContent {
            GeTaTaPiTheme {
                PermissionsScreen(
                    onBack = {},
                    viewModel = viewModel,
                )
            }
        }
    }
}
