package com.kironillo.presentation.ui.permissions

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kironillo.domain.model.PermissionStatus
import com.kironillo.domain.model.PermissionType
import com.kironillo.presentation.R
import com.kironillo.presentation.ui.adaptive.currentWidthSizeClass
import com.kironillo.presentation.viewmodel.PermissionsViewModel

/**
 * Экран управления аппаратными разрешениями камеры и геолокации.
 *
 * @param onBack Колбэк возврата назад.
 * @param viewModel ViewModel статусов разрешений.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionsScreen(
    onBack: () -> Unit,
    viewModel: PermissionsViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    var refreshTrigger by rememberSaveable { mutableStateOf(false) }
    val wide = currentWidthSizeClass() != WindowWidthSizeClass.Compact

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) { _ ->
            refreshTrigger = !refreshTrigger
        }

    val openAppSettings = {
        val intent =
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        context.startActivity(intent)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.permissions_title)) },
                navigationIcon = {
                    TextButton(
                        onClick = onBack,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.action_back))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 1000.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    stringResource(R.string.permissions_intro),
                    style = MaterialTheme.typography.bodyLarge,
                )

                if (wide) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        PermissionItem(
                            title = stringResource(R.string.permission_camera),
                            type = PermissionType.CAMERA,
                            viewModel = viewModel,
                            refreshTrigger = refreshTrigger,
                            onRequest = { permissionLauncher.launch(PermissionType.CAMERA.manifestName) },
                            onOpenSettings = openAppSettings,
                            modifier = Modifier.weight(1f),
                        )
                        PermissionItem(
                            title = stringResource(R.string.permission_location),
                            type = PermissionType.LOCATION,
                            viewModel = viewModel,
                            refreshTrigger = refreshTrigger,
                            onRequest = { permissionLauncher.launch(PermissionType.LOCATION.manifestName) },
                            onOpenSettings = openAppSettings,
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    PermissionItem(
                        title = stringResource(R.string.permission_camera),
                        type = PermissionType.CAMERA,
                        viewModel = viewModel,
                        refreshTrigger = refreshTrigger,
                        onRequest = { permissionLauncher.launch(PermissionType.CAMERA.manifestName) },
                        onOpenSettings = openAppSettings,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    PermissionItem(
                        title = stringResource(R.string.permission_location),
                        type = PermissionType.LOCATION,
                        viewModel = viewModel,
                        refreshTrigger = refreshTrigger,
                        onRequest = { permissionLauncher.launch(PermissionType.LOCATION.manifestName) },
                        onOpenSettings = openAppSettings,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionItem(
    title: String,
    type: PermissionType,
    viewModel: PermissionsViewModel,
    refreshTrigger: Boolean,
    onRequest: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val status = remember(refreshTrigger) { viewModel.getStatus(type) }
    val rationale =
        stringResource(
            when (type) {
                PermissionType.CAMERA -> R.string.permission_rationale_camera
                PermissionType.LOCATION -> R.string.permission_rationale_location
            },
        )

    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                rationale,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))

            Text(
                text = permissionStatusLabel(status),
                color =
                    if (status == PermissionStatus.GRANTED) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
            )

            when (status) {
                PermissionStatus.GRANTED -> Unit
                PermissionStatus.PERMANENTLY_DENIED -> {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Button(onClick = onOpenSettings) {
                            Text(stringResource(R.string.action_settings))
                        }
                    }
                }
                else -> {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Button(onClick = onRequest) {
                            Text(stringResource(R.string.action_allow))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun permissionStatusLabel(status: PermissionStatus): String =
    when (status) {
        PermissionStatus.GRANTED -> stringResource(R.string.permission_granted)
        PermissionStatus.DENIED -> stringResource(R.string.permission_denied)
        PermissionStatus.PERMANENTLY_DENIED -> stringResource(R.string.permission_permanently_denied)
        PermissionStatus.NOT_REQUESTED -> stringResource(R.string.permission_not_requested)
    }
