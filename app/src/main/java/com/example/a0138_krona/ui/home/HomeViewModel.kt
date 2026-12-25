package com.example.a0138_krona.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val nama: String? = null,
    val isLoggingOut: Boolean = false,
)

class HomeViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    // Nama hanya pelengkap sapaan, jadi kegagalannya tidak menghalangi menu.
    private fun loadProfile() {
        viewModelScope.launch {
            val result = authRepository.getProfile()
            if (result is ApiResult.Success) {
                _uiState.update { it.copy(nama = result.data.nama) }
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