package com.example.a0138_krona.ui.medicine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0138_krona.data.remote.ApiError
import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.remote.dto.MedicineDto
import com.example.a0138_krona.data.remote.dto.MedicineStatus
import com.example.a0138_krona.data.repository.MedicineInput
import com.example.a0138_krona.data.repository.MedicineRepository
import com.example.a0138_krona.util.parseDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import com.example.a0138_krona.util.TextRule
import com.example.a0138_krona.util.textError

data class MedicineFormUiState(
    val item: MedicineDto? = null, // data tersimpan, hanya ada di halaman detail
    val loadError: String? = null,
    val namaObat: String = "",
    val dosis: String = "",
    val frekuensi: String = "",
    val aturanPenggunaan: String = "",
    val tanggalMulai: LocalDate = LocalDate.now(),
    val tanggalAkhir: LocalDate? = null,
    val status: MedicineStatus = MedicineStatus.ACTIVE,
    val errors: Map<String, String> = emptyMap(), // nama field API ke pesan kesalahan
    val isLoading: Boolean = false,
    val isCreated: Boolean = false,
    val message: String? = null,
)

// Dipakai oleh halaman tambah obat dan halaman detail yang berisi formulir ubah.
class MedicineFormViewModel(private val repository: MedicineRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(MedicineFormUiState())
    val uiState: StateFlow<MedicineFormUiState> = _uiState.asStateFlow()

    // Data yang sudah dimuat tidak diambil ulang, supaya perubahan pengguna
    // tidak hilang saat layar diputar.
    fun load(id: Int) {
        if (_uiState.value.item != null) return
        _uiState.update { it.copy(loadError = null) }
        viewModelScope.launch {
            when (val result = repository.getMedicine(id)) {
                is ApiResult.Success -> showData(result.data)
                is ApiResult.Failure -> _uiState.update {
                    it.copy(loadError = result.error.message)
                }
            }
        }
    }

    fun onNamaObatChange(value: String) {
        _uiState.update { it.copy(namaObat = value, errors = it.errors - "nama_obat") }
    }

    fun onDosisChange(value: String) {
        _uiState.update { it.copy(dosis = value, errors = it.errors - "dosis") }
    }

    fun onFrekuensiChange(value: String) {
        _uiState.update { it.copy(frekuensi = value, errors = it.errors - "frekuensi") }
    }

    fun onAturanPenggunaanChange(value: String) {
        _uiState.update {
            it.copy(aturanPenggunaan = value, errors = it.errors - "aturan_penggunaan")
        }
    }

    fun onTanggalMulaiChange(value: LocalDate) {
        _uiState.update {
            it.copy(tanggalMulai = value, errors = it.errors - "tanggal_mulai" - "tanggal_akhir")
        }
    }

    // null berarti tanggal akhir dikosongkan.
    fun onTanggalAkhirChange(value: LocalDate?) {
        _uiState.update { it.copy(tanggalAkhir = value, errors = it.errors - "tanggal_akhir") }
    }

    fun onStatusChange(value: MedicineStatus) {
        _uiState.update { it.copy(status = value, errors = it.errors - "status") }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }

    fun create(idKontrol: Int) = save(idKontrol) { input ->
        val result = repository.createMedicine(input)
        if (result is ApiResult.Success) _uiState.update { it.copy(isCreated = true) }
        result
    }

    // Relasi ke kontrol dokter tidak berubah karena idKontrol diambil dari data lama.
    fun update() {
        val item = _uiState.value.item ?: return
        save(item.idKontrol) { input ->
            val result = repository.updateMedicine(item.idObat, input)
            if (result is ApiResult.Success) {
                showData(result.data)
                _uiState.update { it.copy(message = "Data berhasil diperbarui") }
            }
            result
        }
    }

    // Validasi, status loading, dan pesan gagal sama untuk tambah dan ubah.
    private fun save(idKontrol: Int, send: suspend (MedicineInput) -> ApiResult<MedicineDto>) {
        val state = _uiState.value
        if (state.isLoading) return

        val errors = validate(state)
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors, message = INVALID_MESSAGE) }
            return
        }

        val input = MedicineInput(
            idKontrol = idKontrol,
            namaObat = state.namaObat,
            dosis = state.dosis,
            frekuensi = state.frekuensi,
            aturanPenggunaan = state.aturanPenggunaan,
            tanggalMulai = state.tanggalMulai,
            tanggalAkhir = state.tanggalAkhir,
            status = state.status,
        )
        _uiState.update { it.copy(isLoading = true, errors = emptyMap()) }
        viewModelScope.launch {
            val result = send(input)
            if (result is ApiResult.Failure) showError(result.error)
        }
    }

    private fun showData(item: MedicineDto) {
        _uiState.update {
            it.copy(
                item = item,
                namaObat = item.namaObat,
                dosis = item.dosis,
                frekuensi = item.frekuensi,
                aturanPenggunaan = item.aturanPenggunaan,
                tanggalMulai = parseDate(item.tanggalMulai),
                tanggalAkhir = item.tanggalAkhir?.let(::parseDate),
                status = item.status,
                isLoading = false,
            )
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

    private fun validate(state: MedicineFormUiState) = buildMap {
        textError("Nama obat", state.namaObat, maxLength = 100, rule = TextRule.ITEM_NAME)
            ?.let { put("nama_obat", it) }
        textError("Dosis", state.dosis, maxLength = 100, rule = TextRule.DOSAGE)
            ?.let { put("dosis", it) }
        textError("Frekuensi", state.frekuensi, maxLength = 100, rule = TextRule.DOSAGE)
            ?.let { put("frekuensi", it) }
        textError("Aturan penggunaan", state.aturanPenggunaan, maxLength = 255)
            ?.let { put("aturan_penggunaan", it) }
        if (state.tanggalAkhir != null && state.tanggalAkhir < state.tanggalMulai) {
            put("tanggal_akhir", "Tanggal akhir tidak boleh sebelum tanggal mulai")
        }
    }

    private fun MutableMap<String, String>.checkText(
        field: String,
        label: String,
        value: String,
        maxLength: Int,
    ) {
        if (value.isBlank()) {
            put(field, "$label wajib diisi")
        } else if (value.trim().length > maxLength) {
            put(field, "$label maksimal $maxLength karakter")
        }
    }

    private companion object {
        const val INVALID_MESSAGE = "Data tidak valid"
    }
}