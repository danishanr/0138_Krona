package com.example.a0138_krona.ui.bloodpressure

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.remote.dto.BloodPressureDto
import com.example.a0138_krona.data.repository.BloodPressureRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BloodPressureListUiState(
    val items: List<BloodPressureDto> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    val hasNextPage: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null,
)

class BloodPressureListViewModel(
    private val repository: BloodPressureRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BloodPressureListUiState())
    val uiState: StateFlow<BloodPressureListUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun loadFirstPage() = loadPage(1)

    fun loadNextPage() {
        if (!_uiState.value.isLoading) loadPage(_uiState.value.page + 1)
    }

    private fun loadPage(page: Int) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        // Batalkan permintaan lama agar hasilnya tidak tercampur.
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val result = repository.getBloodPressures(page = page)
            _uiState.update { state ->
                // Halaman 1 mengganti daftar, halaman berikutnya menambah di bawahnya.
                val oldItems = if (page == 1) emptyList() else state.items
                when (result) {
                    is ApiResult.Success -> state.copy(
                        items = oldItems + result.data.data,
                        total = result.data.meta.total,
                        page = page,
                        hasNextPage = page < result.data.meta.totalPages,
                        isLoading = false,
                    )
                    is ApiResult.Failure -> state.copy(
                        items = oldItems,
                        isLoading = false,
                        error = result.error.message,
                    )
                }
            }
        }
    }
}