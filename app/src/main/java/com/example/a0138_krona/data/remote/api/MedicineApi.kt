package com.example.a0138_krona.data.remote.api

import com.example.a0138_krona.data.remote.dto.ApiResponse
import com.example.a0138_krona.data.remote.dto.MedicineDto
import com.example.a0138_krona.data.remote.dto.MedicineRequest
import com.example.a0138_krona.data.remote.dto.MessageResponse
import com.example.a0138_krona.data.remote.dto.PaginatedResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface MedicineApi {

    @GET("medicines")
    suspend fun getMedicines(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("search") search: String?,
    ): PaginatedResponse<MedicineDto>

    @GET("medicines/{id}")
    suspend fun getMedicine(@Path("id") id: Int): ApiResponse<MedicineDto>

    @POST("medicines")
    suspend fun createMedicine(@Body request: MedicineRequest): ApiResponse<MedicineDto>

    @PUT("medicines/{id}")
    suspend fun updateMedicine(
        @Path("id") id: Int,
        @Body request: MedicineRequest,
    ): ApiResponse<MedicineDto>

    @DELETE("medicines/{id}")
    suspend fun deleteMedicine(@Path("id") id: Int): MessageResponse
}