package com.example.a0138_krona.data.repository

import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.remote.api.LifestyleApi
import com.example.a0138_krona.data.remote.dto.LifestyleCategory
import com.example.a0138_krona.data.remote.dto.LifestyleDto
import com.example.a0138_krona.data.remote.dto.LifestyleRequest
import com.example.a0138_krona.data.remote.dto.PaginatedResponse
import com.example.a0138_krona.data.remote.safeApiCall
import java.time.Instant
import kotlinx.serialization.json.Json

data class LifestyleInput(
    val judul: String,
    val kategori: LifestyleCategory,
    val target: String,
    val nilai: String,
    val waktu: Instant,
)

interface LifestyleRepository {
    suspend fun getLifestyles(
        page: Int,
        search: String?,
        kategori: LifestyleCategory?,
    ): ApiResult<PaginatedResponse<LifestyleDto>>

    suspend fun getLifestyle(id: Int): ApiResult<LifestyleDto>

    suspend fun createLifestyle(input: LifestyleInput): ApiResult<LifestyleDto>

    suspend fun updateLifestyle(id: Int, input: LifestyleInput): ApiResult<LifestyleDto>

    suspend fun deleteLifestyle(id: Int): ApiResult<Unit>
}

class DefaultLifestyleRepository(
    private val lifestyleApi: LifestyleApi,
    private val json: Json,
) : LifestyleRepository {

    override suspend fun getLifestyles(
        page: Int,
        search: String?,
        kategori: LifestyleCategory?,
    ): ApiResult<PaginatedResponse<LifestyleDto>> = safeApiCall(json) {
        lifestyleApi.getLifestyles(
            page = page,
            limit = PAGE_SIZE,
            search = search,
            kategori = kategori?.value,
        )
    }

    override suspend fun getLifestyle(id: Int): ApiResult<LifestyleDto> =
        safeApiCall(json) { lifestyleApi.getLifestyle(id).data }

    override suspend fun createLifestyle(input: LifestyleInput): ApiResult<LifestyleDto> =
        safeApiCall(json) { lifestyleApi.createLifestyle(input.toRequest()).data }

    override suspend fun updateLifestyle(id: Int, input: LifestyleInput): ApiResult<LifestyleDto> =
        safeApiCall(json) { lifestyleApi.updateLifestyle(id, input.toRequest()).data }

    override suspend fun deleteLifestyle(id: Int): ApiResult<Unit> = safeApiCall(json) {
        lifestyleApi.deleteLifestyle(id)
        Unit
    }

    private fun LifestyleInput.toRequest() = LifestyleRequest(
        judul = judul.trim(),
        kategori = kategori,
        target = target.trim().ifEmpty { null },
        nilai = nilai.trim().ifEmpty { null },
        waktu = waktu.toString(),
    )
}