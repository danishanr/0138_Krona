package com.example.a0138_krona.data.remote.api

import com.example.a0138_krona.data.remote.dto.ApiResponse
import com.example.a0138_krona.data.remote.dto.DoctorVisitDto
import com.example.a0138_krona.data.remote.dto.DoctorVisitRequest
import com.example.a0138_krona.data.remote.dto.MessageResponse
import com.example.a0138_krona.data.remote.dto.PaginatedResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface DoctorVisitApi {

    @GET("doctor-visits")
    suspend fun getDoctorVisits(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("startDate") startDate: String?,
        @Query("endDate") endDate: String?,
    ): PaginatedResponse<DoctorVisitDto>

    @GET("doctor-visits/{id}")
    suspend fun getDoctorVisit(@Path("id") id: Int): ApiResponse<DoctorVisitDto>

    @POST("doctor-visits")
    suspend fun createDoctorVisit(@Body request: DoctorVisitRequest): ApiResponse<DoctorVisitDto>

    @PUT("doctor-visits/{id}")
    suspend fun updateDoctorVisit(
        @Path("id") id: Int,
        @Body request: DoctorVisitRequest,
    ): ApiResponse<DoctorVisitDto>

    @DELETE("doctor-visits/{id}")
    suspend fun deleteDoctorVisit(@Path("id") id: Int): MessageResponse
}