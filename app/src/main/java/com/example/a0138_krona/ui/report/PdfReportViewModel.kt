package com.example.a0138_krona.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0138_krona.data.local.PdfStorage
import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.remote.dto.BloodPressureDto
import com.example.a0138_krona.data.remote.dto.UserDto
import com.example.a0138_krona.data.repository.AuthRepository
import com.example.a0138_krona.data.repository.BloodPressureRepository
import com.example.a0138_krona.util.BloodPressurePdf
import com.example.a0138_krona.util.formatDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.time.LocalDate

data class PdfReportUiState(
    val user: UserDto? = null,
    val files: List<File> = emptyList(),
    val loadError: String? = null,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val dateError: String? = null,
    val isExporting: Boolean = false,
    val message: String? = null,
)

class PdfReportViewModel(
    private val authRepository: AuthRepository,
    private val bloodPressureRepository: BloodPressureRepository,
    private val pdfStorage: PdfStorage,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PdfReportUiState())
    val uiState: StateFlow<PdfReportUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    // Profil dibutuhkan untuk nama di laporan dan folder PDF milik akun ini.
    fun load() {
        _uiState.update { it.copy(loadError = null) }
        viewModelScope.launch {
            when (val result = authRepository.getProfile()) {
                is ApiResult.Success -> {
                    val files = getFiles(result.data.idUser)
                    _uiState.update { it.copy(user = result.data, files = files) }
                }
                is ApiResult.Failure ->
                    _uiState.update { it.copy(loadError = result.error.message) }
            }
        }
    }

    fun onStartDateChange(date: LocalDate) {
        _uiState.update { it.copy(startDate = date, dateError = null) }
    }

    fun onEndDateChange(date: LocalDate) {
        _uiState.update { it.copy(endDate = date, dateError = null) }
    }

    fun clearDates() {
        _uiState.update { it.copy(startDate = null, endDate = null, dateError = null) }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }

    fun export() {
        val state = _uiState.value
        val user = state.user ?: return
        if (state.isExporting) return
        if (state.startDate != null && state.endDate != null && state.endDate < state.startDate) {
            _uiState.update { it.copy(dateError = "Tanggal akhir tidak boleh sebelum tanggal awal.") }
            return
        }

        _uiState.update { it.copy(isExporting = true) }
        viewModelScope.launch {
            val result = bloodPressureRepository.getAllBloodPressures(state.startDate, state.endDate)
            val message = when {
                result is ApiResult.Failure -> result.error.message
                result is ApiResult.Success && result.data.isNotEmpty() ->
                    savePdf(user, formatPeriod(state.startDate, state.endDate), result.data)
                else -> "Tidak ada data pada periode ini. PDF tidak dibuat."
            }
            val files = getFiles(user.idUser)
            _uiState.update { it.copy(isExporting = false, files = files, message = message) }
        }
    }

    // Mengembalikan pesan hasil untuk ditampilkan di layar.
    private suspend fun savePdf(
        user: UserDto,
        period: String,
        items: List<BloodPressureDto>,
    ): String = withContext(Dispatchers.IO) {
        try {
            pdfStorage.save(user.idUser) { output ->
                BloodPressurePdf(user.nama, period, items).writeTo(output)
            }
            "PDF berhasil dibuat"
        } catch (_: IOException) {
            "PDF gagal dibuat. Periksa ruang penyimpanan, lalu coba lagi."
        }
    }

    private suspend fun getFiles(userId: Int): List<File> =
        withContext(Dispatchers.IO) { pdfStorage.getFiles(userId) }

    private fun formatPeriod(startDate: LocalDate?, endDate: LocalDate?): String = when {
        startDate != null && endDate != null -> "${formatDate(startDate)} - ${formatDate(endDate)}"
        startDate != null -> "Sejak ${formatDate(startDate)}"
        endDate != null -> "Sampai ${formatDate(endDate)}"
        else -> "Semua data"
    }
}