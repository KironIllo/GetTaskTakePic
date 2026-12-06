package com.kironillo.presentation.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kironillo.domain.validation.AuthFormValidator
import com.kironillo.presentation.R
import com.kironillo.presentation.viewmodel.AuthUiState
import com.kironillo.presentation.viewmodel.AuthViewModel

/**
 * Экран входа и регистрации.
 *
 * @param onAuthenticated Колбэк успешной аутентификации.
 * @param viewModel ViewModel аутентификации.
 */
@Composable
fun AuthScreen(
    onAuthenticated: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    var isRegister by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val isLoading = uiState is AuthUiState.Loading

    if (uiState is AuthUiState.CheckingSession) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        return
    }

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            onAuthenticated()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(if (isRegister) R.string.auth_register else R.string.auth_login),
                modifier = Modifier.widthIn(max = 480.dp),
                style = MaterialTheme.typography.headlineSmall,
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    validationError = null
                },
                modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
                label = { Text(stringResource(R.string.auth_email)) },
                singleLine = true,
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    validationError = null
                },
                modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
                label = { Text(stringResource(R.string.auth_password)) },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
            )

            if (isRegister) {
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        validationError = null
                    },
                    modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
                    label = { Text(stringResource(R.string.auth_confirm_password)) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                )
            }

            validationError?.let { error ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = error,
                    modifier = Modifier.widthIn(max = 480.dp),
                    color = MaterialTheme.colorScheme.error,
                )
            }

            if (uiState is AuthUiState.Error) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = (uiState as AuthUiState.Error).message,
                    modifier = Modifier.widthIn(max = 480.dp),
                    color = MaterialTheme.colorScheme.error,
                )
            }

            if (uiState is AuthUiState.EmailConfirmationRequired) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.auth_confirmation_message),
                    modifier = Modifier.widthIn(max = 480.dp),
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    validationError =
                        AuthFormValidator
                            .validate(
                                email = email,
                                password = password,
                                confirmPassword = confirmPassword,
                                isRegistration = isRegister,
                            ).firstError
                    if (validationError == null) {
                        if (isRegister) {
                            viewModel.register(email, password)
                        } else {
                            viewModel.login(email, password)
                        }
                    }
                },
                modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
                enabled = !isLoading,
            ) {
                if (isLoading) {
                    CircularProgressIndicator()
                } else {
                    Text(stringResource(if (isRegister) R.string.auth_sign_up else R.string.auth_sign_in))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = {
                    isRegister = !isRegister
                    validationError = null
                    viewModel.resetState()
                },
                modifier = Modifier.heightIn(min = 48.dp),
                enabled = !isLoading,
            ) {
                Text(
                    stringResource(
                        if (isRegister) R.string.auth_have_account else R.string.auth_no_account,
                    ),
                )
            }
        }
    }
}
