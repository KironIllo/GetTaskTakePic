package com.kironillo.presentation.ui.settings

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kironillo.presentation.R
import com.kironillo.presentation.ui.components.AppCard
import com.kironillo.presentation.viewmodel.GeolocationIssue
import com.kironillo.presentation.viewmodel.SettingsViewModel

private val themeOptions =
    listOf(
        "SYSTEM" to R.string.settings_theme_system,
        "LIGHT" to R.string.settings_theme_light,
        "DARK" to R.string.settings_theme_dark,
    )

/**
 * Экран настроек: геолокация, уведомления, тема и переход к разрешениям.
 *
 * @param onBack Колбэк возврата назад.
 * @param onNavigateToPermissions Переход к управлению разрешениями.
 * @param viewModel ViewModel настроек.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onNavigateToPermissions: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var showPermissionRationale by remember { mutableStateOf(false) }
    var showSystemLocationDialog by remember { mutableStateOf(false) }

    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) { granted ->
            if (granted) {
                if (viewModel.canUseGeolocation()) {
                    viewModel.setGeolocationEnabled(true)
                } else {
                    showSystemLocationDialog = true
                }
            } else {
                showPermissionRationale = true
            }
        }

    var refreshTick by remember { mutableStateOf(0) }
    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) refreshTick++
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val geolocationIssue =
        remember(refreshTick, state.geolocationEnabled) {
            if (state.geolocationEnabled) viewModel.geolocationUnavailableReason() else null
        }
    val geolocationWarning =
        when (geolocationIssue) {
            GeolocationIssue.PERMISSION -> stringResource(R.string.settings_location_permission_needed)
            GeolocationIssue.GPS -> stringResource(R.string.settings_location_gps_needed)
            null -> null
        }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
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
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (state.isLoading) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            } else {
                Column(
                    modifier =
                        Modifier
                            .fillMaxHeight()
                            .widthIn(max = 720.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                            .align(Alignment.TopCenter),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AppCard {
                        SettingSwitch(
                            title = stringResource(R.string.settings_geolocation),
                            description =
                                geolocationWarning
                                    ?: stringResource(R.string.settings_geolocation_description),
                            checked = state.geolocationEnabled,
                            onCheckedChange = { checked ->
                                if (!checked) {
                                    viewModel.setGeolocationEnabled(false)
                                    return@SettingSwitch
                                }
                                val permission =
                                    ContextCompat.checkSelfPermission(
                                        context,
                                        android.Manifest.permission.ACCESS_FINE_LOCATION,
                                    ) == PackageManager.PERMISSION_GRANTED

                                when {
                                    !permission ->
                                        locationPermissionLauncher.launch(
                                            android.Manifest.permission.ACCESS_FINE_LOCATION,
                                        )
                                    !viewModel.canUseGeolocation() -> showSystemLocationDialog = true
                                    else -> viewModel.setGeolocationEnabled(true)
                                }
                            },
                        )
                    }
                    AppCard {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable(role = Role.Button) { onNavigateToPermissions() }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(R.string.settings_permissions), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    stringResource(R.string.settings_permissions_description),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            Text(
                                "›",
                                modifier = Modifier.clearAndSetSemantics {},
                                style = MaterialTheme.typography.titleLarge,
                            )
                        }
                    }
                    AppCard {
                        SettingSwitch(
                            stringResource(R.string.settings_notifications),
                            stringResource(R.string.settings_notifications_description),
                            state.notificationsEnabled,
                            viewModel::setNotificationsEnabled,
                        )
                    }
                    AppCard {
                        var expanded by remember { mutableStateOf(false) }
                        val labelRes = themeOptions.firstOrNull { it.first == state.themeMode }?.second ?: R.string.settings_theme_system
                        Column {
                            Text(stringResource(R.string.settings_theme), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable(role = Role.Button) { expanded = true }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    stringResource(labelRes),
                                    Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Text(
                                    stringResource(R.string.action_change),
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                themeOptions.forEach { (value, titleRes) ->
                                    DropdownMenuItem(
                                        text = { Text(stringResource(titleRes)) },
                                        onClick = {
                                            viewModel.setThemeMode(value)
                                            expanded = false
                                        },
                                    )
                                }
                            }
                        }
                    }
                    AppCard {
                        Text(stringResource(R.string.settings_about), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            stringResource(R.string.settings_about_text),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }

    if (showPermissionRationale) {
        AlertDialog(
            onDismissRequest = { showPermissionRationale = false },
            title = { Text(stringResource(R.string.settings_location_permission_title)) },
            text = { Text(stringResource(R.string.settings_location_permission_text)) },
            confirmButton = {
                TextButton(onClick = {
                    showPermissionRationale = false
                    val intent =
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                    context.startActivity(intent)
                }) { Text(stringResource(R.string.action_open_settings)) }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionRationale = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    if (showSystemLocationDialog) {
        AlertDialog(
            onDismissRequest = { showSystemLocationDialog = false },
            title = { Text(stringResource(R.string.settings_location_disabled_title)) },
            text = { Text(stringResource(R.string.settings_location_disabled_text)) },
            confirmButton = {
                TextButton(onClick = {
                    showSystemLocationDialog = false
                    context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                }) { Text(stringResource(R.string.action_open_settings)) }
            },
            dismissButton = {
                TextButton(onClick = { showSystemLocationDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun SettingSwitch(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
