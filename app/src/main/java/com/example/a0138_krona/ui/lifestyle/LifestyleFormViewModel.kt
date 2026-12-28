package com.example.a0138_krona.ui.lifestyle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0138_krona.data.remote.ApiError
import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.remote.dto.LifestyleCategory
import com.example.a0138_krona.data.repository.LifestyleInput
import com.example.a0138_krona.data.repository.LifestyleRepository
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.a0138_krona.util.TextRule
import com.example.a0138_krona.util.textError

data class LifestyleFormUiState(
    val judul: String = "",
    val kategori: LifestyleCategory? = null,
    val target: String = "",
    val nilai: String = "", // progres pelaksanaan
    val tanggal: LocalDate = LocalDate.now(),
    val jam: LocalTime = LocalTime.now().truncatedTo(ChronoUnit.MINUTES),
    val errors: Map<String, String> = emptyMap(), // nama field API ke pesan kesalahan
    val isDataLoaded: Boolean = false, // hanya dipakai saat mengubah data
    val loadError: String? = null,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val message: String? = null,
)

class LifestyleFormViewModel(private val repository: LifestyleRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LifestyleFormUiState())
    val uiState: StateFlow<LifestyleFormUiState> = _uiState.asStateFlow()

    // Mengisi form dengan data lama. Data yang sudah dimuat tidak diambil ulang,
    // supaya perubahan pengguna tidak hilang saat layar diputar.
    fun load(id: Int) {
        if (_uiState.value.isDataLoaded) return
        _uiState.update { it.copy(loadError = null) }
        viewModelScope.launch {
            when (val result = repository.getLifestyle(id)) {
                is ApiResult.Success -> {
                    val data = result.data
                    val waktu = OffsetDateTime.parse(data.waktu)
                        .atZoneSameInstant(ZoneId.systemDefault())
                    _uiState.update {
                        it.copy(
                            judul = data.judul,
                            kategori = data.kategori,
                            target = data.target.orEmpty(),
                            nilai = data.nilai.orEmpty(),
                            tanggal = waktu.toLocalDate(),
                            jam = waktu.toLocalTime(),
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

    fun onJudulChange(value: String) {
        _uiState.update { it.copy(judul = value, errors = it.errors - "judul") }
    }

    fun onKategoriChange(value: LifestyleCategory) {
        _uiState.update { it.copy(kategori = value, errors = it.errors - "kategori") }
    }

    fun onTargetChange(value: String) {
        _uiState.update { it.copy(target = value, errors = it.errors - "target") }
    }

    fun onNilaiChange(value: String) {
        _uiState.update { it.copy(nilai = value, errors = it.errors - "nilai") }
    }

    fun onTanggalChange(value: LocalDate) {
        _uiState.update { it.copy(tanggal = value, errors = it.errors - "waktu") }
    }

    fun onJamChange(value: LocalTime) {
        _uiState.update { it.copy(jam = value, errors = it.errors - "waktu") }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }

    // Tanpa id berarti menambah data baru, dengan id berarti mengubah data lama.
    fun save(id: Int?) {
        val state = _uiState.value
        if (state.isLoading) return

        val errors = validate(state)
        if (state.kategori == null || errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors, message = INVALID_MESSAGE) }
            return
        }

        val input = LifestyleInput(
            judul = state.judul,
            kategori = state.kategori,
            target = state.target,
            nilai = state.nilai,
            waktu = state.tanggal.atTime(state.jam).atZone(ZoneId.systemDefault()).toInstant(),
        )
        _uiState.update { it.copy(isLoading = true, errors = emptyMap()) }
        viewModelScope.launch {
            val result = if (id == null) {
                repository.createLifestyle(input)
            } else {
                repository.updateLifestyle(id, input)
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

    private fun validate(state: LifestyleFormUiState) = buildMap {
        textError("Nama aktivitas", state.judul, maxLength = 100, rule = TextRule.ITEM_NAME)
            ?.let { put("judul", it) }
        if (state.kategori == null) put("kategori", "Kategori wajib dipilih")
        if (state.target.trim().length > 255) put("target", "Target maksimal 255 karakter")
        if (state.nilai.trim().length > 100) put("nilai", "Progres maksimal 100 karakter")
    }

    private companion object {
        const val INVALID_MESSAGE = "Data tidak valid"
    }
}