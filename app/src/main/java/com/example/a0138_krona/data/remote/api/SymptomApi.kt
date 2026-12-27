package com.example.a0138_krona.data.remote.api

import com.example.a0138_krona.data.remote.dto.ApiResponse
import com.example.a0138_krona.data.remote.dto.MessageResponse
import com.example.a0138_krona.data.remote.dto.PaginatedResponse
import com.example.a0138_krona.data.remote.dto.SymptomDto
import com.example.a0138_krona.data.remote.dto.SymptomRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface SymptomApi {

    @GET("symptoms")
    suspend fun getSymptoms(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("search") search: String?,
    ): PaginatedResponse<SymptomDto>

    @GET("symptoms/{id}")
    suspend fun getSymptom(@Path("id") id: Int): ApiResponse<SymptomDto>

    @POST("symptoms")
    suspend fun createSymptom(@Body request: SymptomRequest): ApiResponse<SymptomDto>

    @PUT("symptoms/{id}")
    suspend fun updateSymptom(
        @Path("id") id: Int,
        @Body request: SymptomRequest,
    ): ApiResponse<SymptomDto>

    @DELETE("symptoms/{id}")
    suspend fun deleteSymptom(@Path("id") id: Int): MessageResponse
}