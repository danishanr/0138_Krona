package com.example.a0138_krona.ui.lifestyle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.remote.dto.LifestyleCategory
import com.example.a0138_krona.data.remote.dto.LifestyleDto
import com.example.a0138_krona.data.repository.LifestyleRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Pencarian boleh memakai nama saja, kategori saja, atau keduanya.
data class LifestyleFilter(val name: String = "", val category: LifestyleCategory? = null)

data class LifestyleListUiState(
    val input: LifestyleFilter = LifestyleFilter(), // kriteria yang sedang diisi pengguna
    val inputError: String? = null,
    val activeFilter: LifestyleFilter? = null, // kriteria yang dipakai setelah tombol Cari ditekan
    val items: List<LifestyleDto> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    val hasNextPage: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null,
)

class LifestyleListViewModel(private val repository: LifestyleRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LifestyleListUiState())
    val uiState: StateFlow<LifestyleListUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun onNameChange(value: String) {
        _uiState.update {
            it.copy(input = it.input.copy(name = value.take(100)), inputError = null)
        }
    }

    // Menekan kategori yang sedang terpilih akan membatalkan pilihannya.
    fun onCategoryClick(value: LifestyleCategory) {
        _uiState.update {
            val category = if (it.input.category == value) null else value
            it.copy(input = it.input.copy(category = category), inputError = null)
        }
    }

    fun search() {
        val input = _uiState.value.input
        if (input.name.isBlank() && input.category == null) {
            _uiState.update { it.copy(inputError = "Isi nama aktivitas atau pilih kategori.") }
        } else {
            applyFilter(input)
        }
    }

    fun clearSearch() {
        _uiState.update { it.copy(input = LifestyleFilter(), inputError = null) }
        applyFilter(null)
    }

    fun loadFirstPage() = loadPage(1)

    fun loadNextPage() {
        if (!_uiState.value.isLoading) loadPage(_uiState.value.page + 1)
    }

    private fun applyFilter(filter: LifestyleFilter?) {
        _uiState.update { it.copy(activeFilter = filter, items = emptyList()) }
        loadFirstPage()
    }

    private fun loadPage(page: Int) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        // Batalkan permintaan lama agar hasilnya tidak tercampur.
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val filter = _uiState.value.activeFilter
            val result = repository.getLifestyles(
                page = page,
                search = filter?.name?.trim()?.ifEmpty { null },
                kategori = filter?.category,
            )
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