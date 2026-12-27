package com.example.a0138_krona.data.repository

import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.remote.api.SymptomApi
import com.example.a0138_krona.data.remote.dto.PaginatedResponse
import com.example.a0138_krona.data.remote.dto.Severity
import com.example.a0138_krona.data.remote.dto.SymptomDto
import com.example.a0138_krona.data.remote.dto.SymptomRequest
import com.example.a0138_krona.data.remote.safeApiCall
import kotlinx.serialization.json.Json
import java.time.Instant

data class SymptomInput(
    val namaGejala: String,
    val tingkatKeparahan: Severity,
    val waktu: Instant,
    val catatan: String,
)

interface SymptomRepository {
    suspend fun getSymptoms(page: Int, search: String?): ApiResult<PaginatedResponse<SymptomDto>>

    suspend fun getSymptom(id: Int): ApiResult<SymptomDto>

    suspend fun createSymptom(input: SymptomInput): ApiResult<SymptomDto>

    suspend fun updateSymptom(id: Int, input: SymptomInput): ApiResult<SymptomDto>

    suspend fun deleteSymptom(id: Int): ApiResult<Unit>
}

class DefaultSymptomRepository(
    private val symptomApi: SymptomApi,
    private val json: Json,
) : SymptomRepository {

    override suspend fun getSymptoms(
        page: Int,
        search: String?,
    ): ApiResult<PaginatedResponse<SymptomDto>> = safeApiCall(json) {
        symptomApi.getSymptoms(page = page, limit = PAGE_SIZE, search = search)
    }

    override suspend fun getSymptom(id: Int): ApiResult<SymptomDto> =
        safeApiCall(json) { symptomApi.getSymptom(id).data }

    override suspend fun createSymptom(input: SymptomInput): ApiResult<SymptomDto> =
        safeApiCall(json) { symptomApi.createSymptom(input.toRequest()).data }

    override suspend fun updateSymptom(id: Int, input: SymptomInput): ApiResult<SymptomDto> =
        safeApiCall(json) { symptomApi.updateSymptom(id, input.toRequest()).data }

    override suspend fun deleteSymptom(id: Int): ApiResult<Unit> = safeApiCall(json) {
        symptomApi.deleteSymptom(id)
        Unit
    }

    private fun SymptomInput.toRequest() = SymptomRequest(
        namaGejala = namaGejala.trim(),
        tingkatKeparahan = tingkatKeparahan,
        waktu = waktu.toString(),
        catatan = catatan.trim().ifEmpty { null },
    )
}