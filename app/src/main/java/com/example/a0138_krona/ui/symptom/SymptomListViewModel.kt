package com.example.a0138_krona.ui.symptom

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.remote.dto.SymptomDto
import com.example.a0138_krona.data.repository.SymptomRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SymptomListUiState(
    val input: String = "", // nama gejala yang sedang diketik pengguna
    val inputError: String? = null,
    val activeSearch: String? = null, // kata yang dipakai setelah tombol Cari ditekan
    val items: List<SymptomDto> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    val totalPages: Int = 1,
    val isLoading: Boolean = true,
    val error: String? = null,
)

class SymptomListViewModel(private val repository: SymptomRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SymptomListUiState())
    val uiState: StateFlow<SymptomListUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun onInputChange(value: String) {
        _uiState.update { it.copy(input = value.take(100), inputError = null) }
    }

    fun search() {
        val input = _uiState.value.input.trim()
        if (input.isEmpty()) {
            _uiState.update { it.copy(inputError = "Isi nama gejala terlebih dahulu.") }
        } else {
            applySearch(input)
        }
    }

    fun clearSearch() {
        _uiState.update { it.copy(input = "", inputError = null) }
        applySearch(null)
    }

    fun loadFirstPage() = loadPage(1)

    // Daftar lama dikosongkan, jadi layar hanya berisi data dari satu halaman.
    fun changePage(page: Int) {
        _uiState.update { it.copy(items = emptyList()) }
        loadPage(page)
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
            val result = repository.getSymptoms(page, _uiState.value.activeSearch)
            _uiState.update { state ->
                when (result) {
                    is ApiResult.Success -> state.copy(
                        items = result.data.data,
                        total = result.data.meta.total,
                        page = page,
                        totalPages = result.data.meta.totalPages,
                        isLoading = false,
                    )
                    is ApiResult.Failure -> state.copy(
                        items = emptyList(),
                        isLoading = false,
                        error = result.error.message,
                    )
                }
            }
        }
    }
}