package com.example.a0138_krona.ui.doctorvisit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0138_krona.data.remote.ApiError
import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.remote.dto.DoctorVisitDto
import com.example.a0138_krona.data.repository.DoctorVisitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DoctorVisitDetailUiState(
    val item: DoctorVisitDto? = null,
    val error: String? = null,
    val isDeleting: Boolean = false,
    val isDeleted: Boolean = false,
    val message: String? = null,
)

class DoctorVisitDetailViewModel(private val repository: DoctorVisitRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(DoctorVisitDetailUiState())
    val uiState: StateFlow<DoctorVisitDetailUiState> = _uiState.asStateFlow()

    fun load(id: Int) {
        _uiState.update { it.copy(error = null) }
        viewModelScope.launch {
            val result = repository.getDoctorVisit(id)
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
            val result = repository.deleteDoctorVisit(id)
            _uiState.update {
                when (result) {
                    is ApiResult.Success -> it.copy(isDeleted = true)
                    is ApiResult.Failure -> it.copy(
                        isDeleting = false,
                        message = deleteErrorMessage(result.error),
                    )
                }
            }
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }

    // Server menolak penghapusan (409) selama masih ada obat dari kontrol ini.
    private fun deleteErrorMessage(error: ApiError): String =
        if (error is ApiError.Conflict) {
            "Data tidak dapat dihapus. Hapus dulu obat yang terkait."
        } else {
            error.message
        }
}