package com.example.a0138_krona.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0138_krona.data.remote.ApiError
import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val message: String? = null,
)

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null) }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }

    fun login() {
        val state = _uiState.value
        if (state.isLoading) return

        val email = state.email.trim()
        if (email.isEmpty() || state.password.isEmpty()) {
            _uiState.update {
                it.copy(
                    emailError = if (email.isEmpty()) "Email wajib diisi" else null,
                    passwordError = if (state.password.isEmpty()) "Password wajib diisi" else null,
                    message = "Data belum lengkap",
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val result = authRepository.login(email, state.password)
            // Jika berhasil, token tersimpan dan navigasi berpindah ke Beranda.
            if (result is ApiResult.Failure) showError(result.error)
        }
    }

    private fun showError(error: ApiError) {
        val fieldErrors = (error as? ApiError.Validation)?.fieldErrors.orEmpty()
        _uiState.update {
            it.copy(
                isLoading = false,
                emailError = fieldErrors["email"],
                passwordError = fieldErrors["password"],
                message = when (error) {
                    is ApiError.Unauthorized -> "Data login tidak sesuai"
                    is ApiError.NotFound -> "Akun tidak ditemukan"
                    else -> error.message
                },
            )
        }
    }
}