package com.example.a0138_krona.data.remote.api

import com.example.a0138_krona.data.remote.dto.ApiResponse
import com.example.a0138_krona.data.remote.dto.LifestyleDto
import com.example.a0138_krona.data.remote.dto.LifestyleRequest
import com.example.a0138_krona.data.remote.dto.MessageResponse
import com.example.a0138_krona.data.remote.dto.PaginatedResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface LifestyleApi {

    @GET("lifestyles")
    suspend fun getLifestyles(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("search") search: String?,
        @Query("kategori") kategori: String?,
    ): PaginatedResponse<LifestyleDto>

    @GET("lifestyles/{id}")
    suspend fun getLifestyle(@Path("id") id: Int): ApiResponse<LifestyleDto>

    @POST("lifestyles")
    suspend fun createLifestyle(@Body request: LifestyleRequest): ApiResponse<LifestyleDto>

    @PUT("lifestyles/{id}")
    suspend fun updateLifestyle(
        @Path("id") id: Int,
        @Body request: LifestyleRequest,
    ): ApiResponse<LifestyleDto>

    @DELETE("lifestyles/{id}")
    suspend fun deleteLifestyle(@Path("id") id: Int): MessageResponse
}