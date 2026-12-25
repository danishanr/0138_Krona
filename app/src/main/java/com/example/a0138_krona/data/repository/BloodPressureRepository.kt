package com.example.a0138_krona.data.repository

import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.remote.api.BloodPressureApi
import com.example.a0138_krona.data.remote.dto.BloodPressureDto
import com.example.a0138_krona.data.remote.dto.BloodPressureRequest
import com.example.a0138_krona.data.remote.dto.BloodPressureStatsDto
import com.example.a0138_krona.data.remote.dto.PaginatedResponse
import com.example.a0138_krona.data.remote.safeApiCall
import com.example.a0138_krona.util.endOfDayIso
import com.example.a0138_krona.util.startOfDayIso
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.LocalDate

const val PAGE_SIZE = 20

data class BloodPressureInput(
    val sistolik: Int,
    val diastolik: Int,
    val waktu: Instant,
    val catatan: String,
)

interface BloodPressureRepository {
    suspend fun getBloodPressures(
        page: Int = 1,
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
    ): ApiResult<PaginatedResponse<BloodPressureDto>>

    suspend fun getStats(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
    ): ApiResult<BloodPressureStatsDto>

    suspend fun getBloodPressure(id: Int): ApiResult<BloodPressureDto>

    suspend fun createBloodPressure(input: BloodPressureInput): ApiResult<BloodPressureDto>

    suspend fun updateBloodPressure(id: Int, input: BloodPressureInput): ApiResult<BloodPressureDto>

    suspend fun deleteBloodPressure(id: Int): ApiResult<Unit>
}

class DefaultBloodPressureRepository(
    private val bloodPressureApi: BloodPressureApi,
    private val json: Json,
) : BloodPressureRepository {

    override suspend fun getBloodPressures(
        page: Int,
        startDate: LocalDate?,
        endDate: LocalDate?,
    ): ApiResult<PaginatedResponse<BloodPressureDto>> = safeApiCall(json) {
        bloodPressureApi.getBloodPressures(
            page = page,
            limit = PAGE_SIZE,
            startDate = startDate?.startOfDayIso(),
            endDate = endDate?.endOfDayIso(),
        )
    }

    override suspend fun getStats(
        startDate: LocalDate?,
        endDate: LocalDate?,
    ): ApiResult<BloodPressureStatsDto> = safeApiCall(json) {
        bloodPressureApi.getStats(
            startDate = startDate?.startOfDayIso(),
            endDate = endDate?.endOfDayIso(),
        ).data
    }

    override suspend fun getBloodPressure(id: Int): ApiResult<BloodPressureDto> =
        safeApiCall(json) { bloodPressureApi.getBloodPressure(id).data }

    override suspend fun createBloodPressure(
        input: BloodPressureInput,
    ): ApiResult<BloodPressureDto> = safeApiCall(json) {
        bloodPressureApi.createBloodPressure(input.toRequest()).data
    }

    override suspend fun updateBloodPressure(
        id: Int,
        input: BloodPressureInput,
    ): ApiResult<BloodPressureDto> = safeApiCall(json) {
        bloodPressureApi.updateBloodPressure(id, input.toRequest()).data
    }

    override suspend fun deleteBloodPressure(id: Int): ApiResult<Unit> = safeApiCall(json) {
        bloodPressureApi.deleteBloodPressure(id)
        Unit
    }

    private fun BloodPressureInput.toRequest() = BloodPressureRequest(
        sistolik = sistolik,
        diastolik = diastolik,
        waktu = waktu.toString(),
        catatan = catatan.trim().ifEmpty { null },
    )
}