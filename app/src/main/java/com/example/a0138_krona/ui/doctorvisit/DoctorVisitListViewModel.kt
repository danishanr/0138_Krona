package com.example.a0138_krona.ui.doctorvisit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.remote.dto.DoctorVisitDto
import com.example.a0138_krona.data.repository.DoctorVisitRepository
import com.example.a0138_krona.ui.bloodpressure.DateFilter
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class DoctorVisitListUiState(
    val input: DateFilter = DateFilter(), // tanggal yang sedang diisi pengguna
    val inputError: String? = null,
    val activeFilter: DateFilter? = null, // tanggal yang dipakai setelah tombol Cari ditekan
    val items: List<DoctorVisitDto> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    val totalPages: Int = 1,
    val isLoading: Boolean = true,
    val error: String? = null,
)

class DoctorVisitListViewModel(
    private val repository: DoctorVisitRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DoctorVisitListUiState())
    val uiState: StateFlow<DoctorVisitListUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun onStartDateChange(date: LocalDate) {
        _uiState.update { it.copy(input = it.input.copy(startDate = date), inputError = null) }
    }

    fun onEndDateChange(date: LocalDate) {
        _uiState.update { it.copy(input = it.input.copy(endDate = date), inputError = null) }
    }

    fun search() {
        val input = _uiState.value.input
        val error = validate(input)
        if (error != null) {
            _uiState.update { it.copy(inputError = error) }
        } else {
            applyFilter(input)
        }
    }

    fun clearSearch() {
        _uiState.update { it.copy(input = DateFilter(), inputError = null) }
        applyFilter(null)
    }

    fun loadFirstPage() = loadPage(1)

    // Daftar lama dikosongkan, jadi layar hanya berisi data dari satu halaman.
    fun changePage(page: Int) {
        _uiState.update { it.copy(items = emptyList()) }
        loadPage(page)
    }

    private fun validate(input: DateFilter): String? {
        val (startDate, endDate) = input
        return when {
            startDate == null && endDate == null -> "Pilih tanggal terlebih dahulu."
            startDate != null && endDate != null && endDate < startDate ->
                "Tanggal akhir tidak boleh sebelum tanggal awal."
            else -> null
        }
    }

    private fun applyFilter(filter: DateFilter?) {
        _uiState.update { it.copy(activeFilter = filter, items = emptyList()) }
        loadFirstPage()
    }

    private fun loadPage(page: Int) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        // Batalkan permintaan lama agar hasilnya tidak tercampur.
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val filter = _uiState.value.activeFilter
            val result = repository.getDoctorVisits(
                page = page,
                startDate = filter?.startDate,
                endDate = filter?.endDate,
            )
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