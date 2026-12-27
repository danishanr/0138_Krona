package com.example.a0138_krona.ui.bloodpressure

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.remote.dto.BloodPressureDto
import com.example.a0138_krona.data.repository.BloodPressureRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BloodPressureDetailUiState(
    val item: BloodPressureDto? = null,
    val error: String? = null,
    val isDeleting: Boolean = false,
    val isDeleted: Boolean = false,
    val message: String? = null,
)

class BloodPressureDetailViewModel(
    private val repository: BloodPressureRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BloodPressureDetailUiState())
    val uiState: StateFlow<BloodPressureDetailUiState> = _uiState.asStateFlow()

    fun load(id: Int) {
        _uiState.update { it.copy(error = null) }
        viewModelScope.launch {
            val result = repository.getBloodPressure(id)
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
            val result = repository.deleteBloodPressure(id)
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