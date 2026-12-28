package com.example.a0138_krona.ui.medicine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.remote.dto.MedicineDto
import com.example.a0138_krona.data.repository.MedicineRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MedicineListUiState(
    val input: String = "", // nama obat yang sedang diketik pengguna
    val inputError: String? = null,
    val activeSearch: String? = null, // kata yang dipakai setelah tombol Cari ditekan
    val items: List<MedicineDto> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    val hasNextPage: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null,
    val isDeleting: Boolean = false,
    val message: String? = null,
)

class MedicineListViewModel(private val repository: MedicineRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(MedicineListUiState())
    val uiState: StateFlow<MedicineListUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun onInputChange(value: String) {
        _uiState.update { it.copy(input = value.take(100), inputError = null) }
    }

    fun search() {
        val input = _uiState.value.input.trim()
        if (input.isEmpty()) {
            _uiState.update { it.copy(inputError = "Isi nama obat terlebih dahulu.") }
        } else {
            applySearch(input)
        }
    }

    fun clearSearch() {
        _uiState.update { it.copy(input = "", inputError = null) }
        applySearch(null)
    }

    fun loadFirstPage() = loadPage(1)

    fun loadNextPage() {
        if (!_uiState.value.isLoading) loadPage(_uiState.value.page + 1)
    }

    fun delete(id: Int) {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(isDeleting = true) }
        viewModelScope.launch {
            val result = repository.deleteMedicine(id)
            val message = when (result) {
                is ApiResult.Success -> "Data berhasil dihapus"
                is ApiResult.Failure -> result.error.message
            }
            _uiState.update { it.copy(isDeleting = false, message = message) }
            if (result is ApiResult.Success) loadFirstPage()
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }

    private fun applySearch(search: String?) {
        _uiState.update { it.copy(activeSearch = search, items = emptyList()) }
        loadFirstPage()
    }

    private fun loadPage(page: Int) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        // Batalkan permintaan lama agar hasilnya tidak tercampur.
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val result = repository.getMedicines(page, _uiState.value.activeSearch)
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