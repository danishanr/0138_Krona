package com.example.a0138_krona.ui.auth

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0138_krona.ui.AppViewModelProvider
import com.example.a0138_krona.ui.components.KronaButton
import com.example.a0138_krona.ui.components.KronaPasswordField
import com.example.a0138_krona.ui.components.KronaTextField
import com.example.a0138_krona.ui.theme.KronaTheme

@Composable
fun LoginScreen(
    onRegisterClick: () -> Unit,
    successMessage: String?,
    onSuccessMessageShown: () -> Unit,
    viewModel: LoginViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LoginContent(
        uiState = uiState.copy(message = uiState.message ?: successMessage),
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onLoginClick = viewModel::login,
        onRegisterClick = onRegisterClick,
        onMessageShown = {
            viewModel.onMessageShown()
            onSuccessMessageShown()
        },
    )
}

@Composable
fun LoginContent(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onMessageShown: () -> Unit,
) {
    AuthFormLayout(
        title = "Krona",
        subtitle = "Masuk untuk melihat catatan kesehatan Anda.",
        message = uiState.message,
        onMessageShown = onMessageShown,
    ) {
        KronaTextField(
            value = uiState.email,
            onValueChange = onEmailChange,
            label = "Email",
            error = uiState.emailError,
            enabled = !uiState.isLoading,
            keyboardType = KeyboardType.Email,
        )
        KronaPasswordField(
            value = uiState.password,
            onValueChange = onPasswordChange,
            error = uiState.passwordError,
            enabled = !uiState.isLoading,
        )
        KronaButton(
            text = "Masuk",
            onClick = onLoginClick,
            isLoading = uiState.isLoading,
        )
        TextButton(
            onClick = onRegisterClick,
            enabled = !uiState.isLoading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Belum punya akun? Daftar")
        }
    }
}

@Preview
@Composable
private fun LoginPreview() {
    KronaTheme {
        LoginContent(
            uiState = LoginUiState(),
            onEmailChange = {},
            onPasswordChange = {},
            onLoginClick = {},
            onRegisterClick = {},
            onMessageShown = {},
        )
    }
}