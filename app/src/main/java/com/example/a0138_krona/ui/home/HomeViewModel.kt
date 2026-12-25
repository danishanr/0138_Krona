package com.example.a0138_krona.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.remote.dto.UserDto
import com.example.a0138_krona.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val user: UserDto? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val isLoggingOut: Boolean = false,
)

class HomeViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val result = authRepository.getProfile()
            _uiState.update {
                when (result) {
                    is ApiResult.Success -> it.copy(isLoading = false, user = result.data)
                    is ApiResult.Failure -> it.copy(
                        isLoading = false,
                        error = result.error.message,
                    )
                }
            }
        }
    }

    fun logout() {
        if (_uiState.value.isLoggingOut) return
        _uiState.update { it.copy(isLoggingOut = true) }
        // Setelah token terhapus, navigasi otomatis kembali ke Login.
        viewModelScope.launch { authRepository.logout() }
    }
}