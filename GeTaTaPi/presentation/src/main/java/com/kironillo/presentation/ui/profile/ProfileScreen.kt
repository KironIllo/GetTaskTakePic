package com.kironillo.presentation.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kironillo.presentation.R
import com.kironillo.presentation.viewmodel.ProfileViewModel

/**
 * Экран профиля пользователя с идентификатором и выходом из аккаунта.
 *
 * @param onBack Колбэк возврата назад.
 * @param onSettings Переход к настройкам.
 * @param onLoggedOut Колбэк после успешного выхода.
 * @param viewModel ViewModel профиля.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onSettings: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val userId by viewModel.userId.collectAsState()
    val isLoggingOut by viewModel.isLoggingOut.collectAsState()
    val logoutError by viewModel.logoutError.collectAsState()
    val loadingLabel = stringResource(R.string.profile_loading)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.profile_title)) },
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
            Column(
                modifier =
                    Modifier
                        .fillMaxHeight()
                        .widthIn(max = 640.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp)
                        .align(Alignment.TopCenter),
                verticalArrangement = Arrangement.Top,
            ) {
                Text(stringResource(R.string.profile_account), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.profile_user_id), style = MaterialTheme.typography.titleMedium)
                Text(
                    userId.ifBlank { loadingLabel },
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(24.dp))
                OutlinedButton(
                    onClick = onSettings,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.action_settings))
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.logout(onLoggedOut) },
                    enabled = !isLoggingOut,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (isLoggingOut) {
                        CircularProgressIndicator()
                    } else {
                        Text(stringResource(R.string.profile_logout))
                    }
                }
                logoutError?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
