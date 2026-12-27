package com.example.a0138_krona.data.repository

import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.remote.api.DoctorVisitApi
import com.example.a0138_krona.data.remote.dto.DoctorVisitDto
import com.example.a0138_krona.data.remote.dto.DoctorVisitRequest
import com.example.a0138_krona.data.remote.dto.PaginatedResponse
import com.example.a0138_krona.data.remote.safeApiCall
import kotlinx.serialization.json.Json
import java.time.LocalDate

data class DoctorVisitInput(
    val namaDokter: String,
    val tanggal: LocalDate,
    val targetSistolik: Int?,
    val targetDiastolik: Int?,
    val catatan: String,
)

interface DoctorVisitRepository {
    suspend fun getDoctorVisits(
        page: Int,
        startDate: LocalDate?,
        endDate: LocalDate?,
    ): ApiResult<PaginatedResponse<DoctorVisitDto>>

    suspend fun getDoctorVisit(id: Int): ApiResult<DoctorVisitDto>

    suspend fun createDoctorVisit(input: DoctorVisitInput): ApiResult<DoctorVisitDto>

    suspend fun updateDoctorVisit(id: Int, input: DoctorVisitInput): ApiResult<DoctorVisitDto>

    suspend fun deleteDoctorVisit(id: Int): ApiResult<Unit>
}

class DefaultDoctorVisitRepository(
    private val doctorVisitApi: DoctorVisitApi,
    private val json: Json,
) : DoctorVisitRepository {

    // LocalDate.toString() menghasilkan format YYYY-MM-DD yang diminta API.
    override suspend fun getDoctorVisits(
        page: Int,
        startDate: LocalDate?,
        endDate: LocalDate?,
    ): ApiResult<PaginatedResponse<DoctorVisitDto>> = safeApiCall(json) {
        doctorVisitApi.getDoctorVisits(
            page = page,
            limit = PAGE_SIZE,
            startDate = startDate?.toString(),
            endDate = endDate?.toString(),
        )
    }

    override suspend fun getDoctorVisit(id: Int): ApiResult<DoctorVisitDto> =
        safeApiCall(json) { doctorVisitApi.getDoctorVisit(id).data }

    override suspend fun createDoctorVisit(input: DoctorVisitInput): ApiResult<DoctorVisitDto> =
        safeApiCall(json) { doctorVisitApi.createDoctorVisit(input.toRequest()).data }

    override suspend fun updateDoctorVisit(
        id: Int,
        input: DoctorVisitInput,
    ): ApiResult<DoctorVisitDto> = safeApiCall(json) {
        doctorVisitApi.updateDoctorVisit(id, input.toRequest()).data
    }

    override suspend fun deleteDoctorVisit(id: Int): ApiResult<Unit> = safeApiCall(json) {
        doctorVisitApi.deleteDoctorVisit(id)
        Unit
    }

    private fun DoctorVisitInput.toRequest() = DoctorVisitRequest(
        namaDokter = namaDokter.trim(),
        tanggal = tanggal.toString(),
        targetSistolik = targetSistolik,
        targetDiastolik = targetDiastolik,
        catatan = catatan.trim().ifEmpty { null },
    )
}