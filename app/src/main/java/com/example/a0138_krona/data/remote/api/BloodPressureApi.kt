package com.example.a0138_krona.data.remote.api

import com.example.a0138_krona.data.remote.dto.ApiResponse
import com.example.a0138_krona.data.remote.dto.BloodPressureDto
import com.example.a0138_krona.data.remote.dto.BloodPressureRequest
import com.example.a0138_krona.data.remote.dto.BloodPressureStatsDto
import com.example.a0138_krona.data.remote.dto.MessageResponse
import com.example.a0138_krona.data.remote.dto.PaginatedResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface BloodPressureApi {

    @GET("blood-pressures")
    suspend fun getBloodPressures(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("startDate") startDate: String?,
        @Query("endDate") endDate: String?,
    ): PaginatedResponse<BloodPressureDto>

    @GET("blood-pressures/stats")
    suspend fun getStats(
        @Query("startDate") startDate: String?,
        @Query("endDate") endDate: String?,
    ): ApiResponse<BloodPressureStatsDto>

    @GET("blood-pressures/{id}")
    suspend fun getBloodPressure(@Path("id") id: Int): ApiResponse<BloodPressureDto>

    @POST("blood-pressures")
    suspend fun createBloodPressure(
        @Body request: BloodPressureRequest,
    ): ApiResponse<BloodPressureDto>

    @PUT("blood-pressures/{id}")
    suspend fun updateBloodPressure(
        @Path("id") id: Int,
        @Body request: BloodPressureRequest,
    ): ApiResponse<BloodPressureDto>

    @DELETE("blood-pressures/{id}")
    suspend fun deleteBloodPressure(@Path("id") id: Int): MessageResponse
}