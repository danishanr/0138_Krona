package com.example.a0138_krona.ui.lifestyle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.remote.dto.LifestyleDto
import com.example.a0138_krona.data.repository.LifestyleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LifestyleDetailUiState(
    val item: LifestyleDto? = null,
    val error: String? = null,
    val isDeleting: Boolean = false,
    val isDeleted: Boolean = false,
    val message: String? = null,
)

class LifestyleDetailViewModel(private val repository: LifestyleRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LifestyleDetailUiState())
    val uiState: StateFlow<LifestyleDetailUiState> = _uiState.asStateFlow()

    fun load(id: Int) {
        _uiState.update { it.copy(error = null) }
        viewModelScope.launch {
            val result = repository.getLifestyle(id)
            _uiState.update {
                when (result) {
                    is ApiResult.Success -> it.copy(item = result.data)
                    is ApiResult.Failure -> it.copy(item = null, error = result.error.message)
                }
            }
        }
    }

    fun delete(id: Int) {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(isDeleting = true) }
        viewModelScope.launch {
            val result = repository.deleteLifestyle(id)
            _uiState.update {
                when (result) {
                    is ApiResult.Success -> it.copy(isDeleted = true)
                    is ApiResult.Failure -> it.copy(
                        isDeleting = false,
                        message = result.error.message,
                    )
                }
            }
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }
}