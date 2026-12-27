package com.example.a0138_krona.data.repository

import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.remote.api.MedicineApi
import com.example.a0138_krona.data.remote.dto.MedicineDto
import com.example.a0138_krona.data.remote.dto.MedicineRequest
import com.example.a0138_krona.data.remote.dto.MedicineStatus
import com.example.a0138_krona.data.remote.dto.PaginatedResponse
import com.example.a0138_krona.data.remote.safeApiCall
import kotlinx.serialization.json.Json
import java.time.LocalDate

data class MedicineInput(
    val idKontrol: Int,
    val namaObat: String,
    val dosis: String,
    val frekuensi: String,
    val aturanPenggunaan: String,
    val tanggalMulai: LocalDate,
    val tanggalAkhir: LocalDate?,
    val status: MedicineStatus,
)

interface MedicineRepository {
    suspend fun getMedicines(page: Int, search: String?): ApiResult<PaginatedResponse<MedicineDto>>

    suspend fun getMedicine(id: Int): ApiResult<MedicineDto>

    suspend fun createMedicine(input: MedicineInput): ApiResult<MedicineDto>

    suspend fun updateMedicine(id: Int, input: MedicineInput): ApiResult<MedicineDto>

    suspend fun deleteMedicine(id: Int): ApiResult<Unit>
}

class DefaultMedicineRepository(
    private val medicineApi: MedicineApi,
    private val json: Json,
) : MedicineRepository {

    override suspend fun getMedicines(
        page: Int,
        search: String?,
    ): ApiResult<PaginatedResponse<MedicineDto>> = safeApiCall(json) {
        medicineApi.getMedicines(page = page, limit = PAGE_SIZE, search = search)
    }

    override suspend fun getMedicine(id: Int): ApiResult<MedicineDto> =
        safeApiCall(json) { medicineApi.getMedicine(id).data }

    override suspend fun createMedicine(input: MedicineInput): ApiResult<MedicineDto> =
        safeApiCall(json) { medicineApi.createMedicine(input.toRequest()).data }

    override suspend fun updateMedicine(id: Int, input: MedicineInput): ApiResult<MedicineDto> =
        safeApiCall(json) { medicineApi.updateMedicine(id, input.toRequest()).data }

    override suspend fun deleteMedicine(id: Int): ApiResult<Unit> = safeApiCall(json) {
        medicineApi.deleteMedicine(id)
        Unit
    }

    private fun MedicineInput.toRequest() = MedicineRequest(
        idKontrol = idKontrol,
        namaObat = namaObat.trim(),
        dosis = dosis.trim(),
        frekuensi = frekuensi.trim(),
        aturanPenggunaan = aturanPenggunaan.trim(),
        tanggalMulai = tanggalMulai.toString(),
        tanggalAkhir = tanggalAkhir?.toString(),
        status = status,
    )
}