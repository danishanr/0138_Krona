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

data class RegisterUiState(
    val nama: String = "",
    val email: String = "",
    val password: String = "",
    val namaError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val isRegistered: Boolean = false,
    val message: String? = null,
)

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNamaChange(value: String) {
        _uiState.update { it.copy(nama = value, namaError = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null) }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }

    fun register() {
        val state = _uiState.value
        if (state.isLoading) return

        val nama = state.nama.trim()
        val email = state.email.trim()
        val namaError = validateNama(nama)
        val emailError = validateEmail(email)
        val passwordError = validatePassword(state.password)

        if (namaError != null || emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    namaError = namaError,
                    emailError = emailError,
                    passwordError = passwordError,
                    message = INVALID_MESSAGE,
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            when (val result = authRepository.register(nama, email, state.password)) {
                is ApiResult.Success -> _uiState.update { it.copy(isRegistered = true) }
                is ApiResult.Failure -> showError(result.error)
            }
        }
    }

    private fun showError(error: ApiError) {
        val fieldErrors = (error as? ApiError.Validation)?.fieldErrors.orEmpty()
        _uiState.update {
            it.copy(
                isLoading = false,
                namaError = fieldErrors["nama"],
                emailError = fieldErrors["email"],
                passwordError = fieldErrors["password"],
                message = when (error) {
                    is ApiError.Validation -> INVALID_MESSAGE
                    is ApiError.Conflict -> "Akun sudah terdaftar"
                    else -> error.message
                },
            )
        }
    }

    private fun validateNama(nama: String): String? = when {
        nama.isEmpty() -> "Nama wajib diisi"
        nama.length !in 2..100 -> "Nama harus 2 sampai 100 karakter"
        else -> null
    }

    private fun validateEmail(email: String): String? = when {
        email.isEmpty() -> "Email wajib diisi"
        email.length > 150 -> "Email maksimal 150 karakter"
        !EMAIL_REGEX.matches(email) -> "Format email tidak valid"
        else -> null
    }

    private fun validatePassword(password: String): String? = when {
        password.isEmpty() -> "Password wajib diisi"
        password.length !in 8..72 -> "Password harus 8 sampai 72 karakter"
        else -> null
    }

    private companion object {
        const val INVALID_MESSAGE = "Data pendaftaran tidak valid"
        val EMAIL_REGEX = Regex("""[^\s@]+@[^\s@]+\.[^\s@]+""")
    }
}