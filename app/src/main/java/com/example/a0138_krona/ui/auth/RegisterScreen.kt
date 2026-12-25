package com.example.a0138_krona.ui.auth

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0138_krona.ui.AppViewModelProvider
import com.example.a0138_krona.ui.components.KronaButton
import com.example.a0138_krona.ui.components.KronaPasswordField
import com.example.a0138_krona.ui.components.KronaTextField

@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    onLoginClick: () -> Unit,
    viewModel: RegisterViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isRegistered) {
        if (uiState.isRegistered) onRegistered()
    }

    AuthFormLayout(
        title = "Daftar akun",
        subtitle = "Buat akun untuk mulai mencatat kesehatan Anda.",
        message = uiState.message,
        onMessageShown = viewModel::onMessageShown,
    ) {
        KronaTextField(
            value = uiState.nama,
            onValueChange = viewModel::onNamaChange,
            label = "Nama",
            error = uiState.namaError,
            enabled = !uiState.isLoading,
        )
        KronaTextField(
            value = uiState.email,
            onValueChange = viewModel::onEmailChange,
            label = "Email",
            error = uiState.emailError,
            enabled = !uiState.isLoading,
            keyboardType = KeyboardType.Email,
        )
        KronaPasswordField(
            value = uiState.password,
            onValueChange = viewModel::onPasswordChange,
            error = uiState.passwordError,
            enabled = !uiState.isLoading,
        )
        KronaButton(
            text = "Daftar",
            onClick = viewModel::register,
            isLoading = uiState.isLoading,
        )
        TextButton(
            onClick = onLoginClick,
            enabled = !uiState.isLoading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Sudah punya akun? Masuk")
        }
    }
}