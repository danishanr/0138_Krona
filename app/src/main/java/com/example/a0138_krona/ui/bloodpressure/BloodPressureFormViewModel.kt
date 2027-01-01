package com.example.a0138_krona.ui.bloodpressure

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0138_krona.data.remote.ApiError
import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.repository.BloodPressureInput
import com.example.a0138_krona.data.repository.BloodPressureRepository
import com.example.a0138_krona.ui.components.NOTE_MAX_LENGTH
import com.example.a0138_krona.util.futureTimeError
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

data class BloodPressureFormUiState(
    val sistolik: String = "",
    val diastolik: String = "",
    val tanggal: LocalDate = LocalDate.now(),
    val jam: LocalTime = LocalTime.now().truncatedTo(ChronoUnit.MINUTES),
    val catatan: String = "",
    val errors: Map<String, String> = emptyMap(), // nama field API ke pesan kesalahan
    val isDataLoaded: Boolean = false, // hanya dipakai saat mengubah data
    val loadError: String? = null,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val message: String? = null,
) {
    // Hanya pengingat untuk memeriksa angka, bukan diagnosis. Data tetap bisa disimpan.
    val readingReminder: String?
        get() {
            val sis = sistolik.toIntOrNull() ?: 0
            val dia = diastolik.toIntOrNull() ?: 0
            return when {
                sis > 180 || dia > 120 -> HIGH_REMINDER
                sis in 40..89 || dia in 30..59 -> LOW_REMINDER
                else -> null
            }
        }
}

private const val HIGH_REMINDER =
    "Periksa kembali angka pada alat ukur. Jika sudah benar, istirahat lalu ukur ulang. " +
        "Jika tetap tinggi atau Anda merasa tidak sehat, segera hubungi tenaga kesehatan."
private const val LOW_REMINDER =
    "Periksa kembali angka pada alat ukur. Jika sudah benar dan Anda merasa tidak sehat, " +
        "segera hubungi tenaga kesehatan."

class BloodPressureFormViewModel(
    private val repository: BloodPressureRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BloodPressureFormUiState())
    val uiState: StateFlow<BloodPressureFormUiState> = _uiState.asStateFlow()

    // Mengisi form dengan data lama. Data yang sudah dimuat tidak diambil ulang,
    // supaya perubahan pengguna tidak hilang saat layar diputar.
    fun load(id: Int) {
        if (_uiState.value.isDataLoaded) return
        _uiState.update { it.copy(loadError = null) }
        viewModelScope.launch {
            when (val result = repository.getBloodPressure(id)) {
                is ApiResult.Success -> {
                    val data = result.data
                    val waktu = OffsetDateTime.parse(data.waktu)
                        .atZoneSameInstant(ZoneId.systemDefault())
                    _uiState.update {
                        it.copy(
                            sistolik = data.sistolik.toString(),
                            diastolik = data.diastolik.toString(),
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

    fun onSistolikChange(value: String) {
        _uiState.update { it.copy(sistolik = onlyDigits(value), errors = it.errors - "sistolik") }
    }

    fun onDiastolikChange(value: String) {
        _uiState.update { it.copy(diastolik = onlyDigits(value), errors = it.errors - "diastolik") }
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

        val sistolik = state.sistolik.toIntOrNull()
        val diastolik = state.diastolik.toIntOrNull()
        val errors = validate(state, sistolik, diastolik)

        if (sistolik == null || diastolik == null || errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors, message = INVALID_MESSAGE) }
            return
        }

        val input = BloodPressureInput(
            sistolik = sistolik,
            diastolik = diastolik,
            waktu = state.tanggal.atTime(state.jam).atZone(ZoneId.systemDefault()).toInstant(),
            catatan = state.catatan,
        )
        _uiState.update { it.copy(isLoading = true, errors = emptyMap()) }
        viewModelScope.launch {
            val result = if (id == null) {
                repository.createBloodPressure(input)
            } else {
                repository.updateBloodPressure(id, input)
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
        state: BloodPressureFormUiState,
        sistolik: Int?,
        diastolik: Int?,
    ) = buildMap {
        if (sistolik == null) {
            put("sistolik", "Sistolik wajib diisi")
        } else if (sistolik !in 40..300) {
            put("sistolik", "Sistolik harus 40 sampai 300")
        }

        if (diastolik == null) {
            put("diastolik", "Diastolik wajib diisi")
        } else if (diastolik !in 30..200) {
            put("diastolik", "Diastolik harus 30 sampai 200")
        } else if (sistolik != null && diastolik >= sistolik) {
            put("diastolik", "Diastolik harus lebih kecil dari sistolik")
        }

        futureTimeError(state.tanggal, state.jam)?.let { put("waktu", it) }

        if (state.catatan.length > NOTE_MAX_LENGTH) {
            put("catatan", "Catatan maksimal $NOTE_MAX_LENGTH karakter")
        }
    }

    private fun onlyDigits(value: String) = value.filter { it in '0'..'9' }.take(3)

    private companion object {
        const val INVALID_MESSAGE = "Data tidak valid"
    }
}
