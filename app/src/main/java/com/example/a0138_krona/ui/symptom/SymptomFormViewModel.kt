package com.example.a0138_krona.ui.symptom

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0138_krona.data.remote.ApiError
import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.remote.dto.Severity
import com.example.a0138_krona.data.repository.SymptomInput
import com.example.a0138_krona.data.repository.SymptomRepository
import com.example.a0138_krona.ui.components.NOTE_MAX_LENGTH
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import com.example.a0138_krona.util.TextRule
import com.example.a0138_krona.util.futureTimeError
import com.example.a0138_krona.util.textError

data class SymptomFormUiState(
    val namaGejala: String = "",
    val tingkatKeparahan: Severity? = null,
    val tanggal: LocalDate = LocalDate.now(),
    val jam: LocalTime = LocalTime.now().truncatedTo(ChronoUnit.MINUTES),
    val catatan: String = "",
    val errors: Map<String, String> = emptyMap(), // nama field API ke pesan kesalahan
    val isDataLoaded: Boolean = false, // hanya dipakai saat mengubah data
    val loadError: String? = null,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val message: String? = null,
)

class SymptomFormViewModel(private val repository: SymptomRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SymptomFormUiState())
    val uiState: StateFlow<SymptomFormUiState> = _uiState.asStateFlow()

    // Mengisi form dengan data lama. Data yang sudah dimuat tidak diambil ulang,
    // supaya perubahan pengguna tidak hilang saat layar diputar.
    fun load(id: Int) {
        if (_uiState.value.isDataLoaded) return
        _uiState.update { it.copy(loadError = null) }
        viewModelScope.launch {
            when (val result = repository.getSymptom(id)) {
                is ApiResult.Success -> {
                    val data = result.data
                    val waktu = OffsetDateTime.parse(data.waktu)
                        .atZoneSameInstant(ZoneId.systemDefault())
                    _uiState.update {
                        it.copy(
                            namaGejala = data.namaGejala,
                            tingkatKeparahan = data.tingkatKeparahan,
                            tanggal = waktu.toLocalDate(),
                            jam = waktu.toLocalTime(),
                            catatan = data.catatan.orEmpty(),
                            isDataLoaded = true,
                        )
                    }
                }
                is ApiResult.Failure -> _uiState.update {
                    it.copy(loadError = result.error.message)
                }
            }
        }
    }

    fun onNamaGejalaChange(value: String) {
        _uiState.update { it.copy(namaGejala = value, errors = it.errors - "nama_gejala") }
    }

    fun onTingkatKeparahanChange(value: Severity) {
        _uiState.update {
            it.copy(tingkatKeparahan = value, errors = it.errors - "tingkat_keparahan")
        }
    }

    fun onTanggalChange(value: LocalDate) {
        _uiState.update { it.copy(tanggal = value, errors = it.errors - "waktu") }
    }

    fun onJamChange(value: LocalTime) {
        _uiState.update { it.copy(jam = value, errors = it.errors - "waktu") }
    }

    fun onCatatanChange(value: String) {
        _uiState.update { it.copy(catatan = value, errors = it.errors - "catatan") }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }

    // Tanpa id berarti menambah data baru, dengan id berarti mengubah data lama.
    fun save(id: Int?) {
        val state = _uiState.value
        if (state.isLoading) return

        val errors = validate(state)
        if (state.tingkatKeparahan == null || errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors, message = INVALID_MESSAGE) }
            return
        }

        val input = SymptomInput(
            namaGejala = state.namaGejala,
            tingkatKeparahan = state.tingkatKeparahan,
            waktu = state.tanggal.atTime(state.jam).atZone(ZoneId.systemDefault()).toInstant(),
            catatan = state.catatan,
        )
        _uiState.update { it.copy(isLoading = true, errors = emptyMap()) }
        viewModelScope.launch {
            val result = if (id == null) {
                repository.createSymptom(input)
            } else {
                repository.updateSymptom(id, input)
            }
            when (result) {
                is ApiResult.Success -> _uiState.update { it.copy(isSaved = true) }
                is ApiResult.Failure -> showError(result.error)
            }
        }
    }

    private fun showError(error: ApiError) {
        val fieldErrors = (error as? ApiError.Validation)?.fieldErrors.orEmpty()
        _uiState.update {
            it.copy(
                isLoading = false,
                errors = fieldErrors,
                message = if (fieldErrors.isEmpty()) error.message else INVALID_MESSAGE,
            )
        }
    }

    private fun validate(state: SymptomFormUiState) = buildMap {
        textError("Nama gejala", state.namaGejala, maxLength = 100, rule = TextRule.ITEM_NAME)
            ?.let { put("nama_gejala", it) }
        if (state.tingkatKeparahan == null) {
            put("tingkat_keparahan", "Tingkat keparahan wajib dipilih")
        }
        futureTimeError(state.tanggal, state.jam)?.let { put("waktu", it) }
        if (state.catatan.length > NOTE_MAX_LENGTH) {
            put("catatan", "Catatan maksimal $NOTE_MAX_LENGTH karakter")
        }
    }

    private companion object {
        const val INVALID_MESSAGE = "Data tidak valid"
    }
}