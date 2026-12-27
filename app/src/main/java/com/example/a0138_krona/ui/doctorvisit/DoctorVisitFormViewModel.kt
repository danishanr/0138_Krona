package com.example.a0138_krona.ui.doctorvisit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0138_krona.data.remote.ApiError
import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.repository.DoctorVisitInput
import com.example.a0138_krona.data.repository.DoctorVisitRepository
import com.example.a0138_krona.ui.components.NOTE_MAX_LENGTH
import com.example.a0138_krona.util.parseDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class DoctorVisitFormUiState(
    val namaDokter: String = "",
    val tanggal: LocalDate = LocalDate.now(),
    val targetSistolik: String = "",
    val targetDiastolik: String = "",
    val catatan: String = "",
    val errors: Map<String, String> = emptyMap(), // nama field API ke pesan kesalahan
    val isDataLoaded: Boolean = false, // hanya dipakai saat mengubah data
    val loadError: String? = null,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val message: String? = null,
)

class DoctorVisitFormViewModel(private val repository: DoctorVisitRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(DoctorVisitFormUiState())
    val uiState: StateFlow<DoctorVisitFormUiState> = _uiState.asStateFlow()

    // Mengisi form dengan data lama. Data yang sudah dimuat tidak diambil ulang,
    // supaya perubahan pengguna tidak hilang saat layar diputar.
    fun load(id: Int) {
        if (_uiState.value.isDataLoaded) return
        _uiState.update { it.copy(loadError = null) }
        viewModelScope.launch {
            when (val result = repository.getDoctorVisit(id)) {
                is ApiResult.Success -> {
                    val data = result.data
                    _uiState.update {
                        it.copy(
                            namaDokter = data.namaDokter,
                            tanggal = parseDate(data.tanggal),
                            targetSistolik = data.targetSistolik?.toString().orEmpty(),
                            targetDiastolik = data.targetDiastolik?.toString().orEmpty(),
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

    fun onNamaDokterChange(value: String) {
        _uiState.update { it.copy(namaDokter = value, errors = it.errors - "nama_dokter") }
    }

    fun onTanggalChange(value: LocalDate) {
        _uiState.update { it.copy(tanggal = value, errors = it.errors - "tanggal") }
    }

    fun onTargetSistolikChange(value: String) {
        _uiState.update {
            it.copy(targetSistolik = onlyDigits(value), errors = it.errors - "target_sistolik")
        }
    }

    fun onTargetDiastolikChange(value: String) {
        _uiState.update {
            it.copy(targetDiastolik = onlyDigits(value), errors = it.errors - "target_diastolik")
        }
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

        // Target boleh kosong. Teks kosong berubah menjadi null.
        val targetSistolik = state.targetSistolik.toIntOrNull()
        val targetDiastolik = state.targetDiastolik.toIntOrNull()
        val errors = validate(state, targetSistolik, targetDiastolik)
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors, message = INVALID_MESSAGE) }
            return
        }

        val input = DoctorVisitInput(
            namaDokter = state.namaDokter,
            tanggal = state.tanggal,
            targetSistolik = targetSistolik,
            targetDiastolik = targetDiastolik,
            catatan = state.catatan,
        )
        _uiState.update { it.copy(isLoading = true, errors = emptyMap()) }
        viewModelScope.launch {
            val result = if (id == null) {
                repository.createDoctorVisit(input)
            } else {
                repository.updateDoctorVisit(id, input)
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

    private fun validate(
        state: DoctorVisitFormUiState,
        targetSistolik: Int?,
        targetDiastolik: Int?,
    ) = buildMap {
        if (state.namaDokter.isBlank()) {
            put("nama_dokter", "Nama dokter wajib diisi")
        } else if (state.namaDokter.trim().length > NAME_MAX_LENGTH) {
            put("nama_dokter", "Nama dokter maksimal $NAME_MAX_LENGTH karakter")
        }

        if (targetSistolik != null && targetSistolik !in 40..300) {
            put("target_sistolik", "Target sistolik harus 40 sampai 300")
        }
        if (targetDiastolik != null && targetDiastolik !in 30..200) {
            put("target_diastolik", "Target diastolik harus 30 sampai 200")
        } else if (
            targetSistolik != null && targetDiastolik != null && targetDiastolik >= targetSistolik
        ) {
            put("target_diastolik", "Target diastolik harus lebih kecil dari sistolik")
        }

        if (state.catatan.length > NOTE_MAX_LENGTH) {
            put("catatan", "Catatan maksimal $NOTE_MAX_LENGTH karakter")
        }
    }

    private fun onlyDigits(value: String) = value.filter { it in '0'..'9' }.take(3)

    private companion object {
        const val NAME_MAX_LENGTH = 100
        const val INVALID_MESSAGE = "Data tidak valid"
    }
}