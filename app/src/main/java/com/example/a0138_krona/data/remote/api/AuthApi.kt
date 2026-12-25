package com.example.a0138_krona.data.remote.api

import com.example.a0138_krona.data.remote.dto.AccessTokenDto
import com.example.a0138_krona.data.remote.dto.ApiResponse
import com.example.a0138_krona.data.remote.dto.LoginDataDto
import com.example.a0138_krona.data.remote.dto.LoginRequest
import com.example.a0138_krona.data.remote.dto.MessageResponse
import com.example.a0138_krona.data.remote.dto.RefreshTokenRequest
import com.example.a0138_krona.data.remote.dto.RegisterRequest
import com.example.a0138_krona.data.remote.dto.UserBasicDto
import com.example.a0138_krona.data.remote.dto.UserDto
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): ApiResponse<UserBasicDto>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<LoginDataDto>

    @POST("auth/refresh")
    fun refresh(@Body request: RefreshTokenRequest): Call<ApiResponse<AccessTokenDto>>

    @POST("auth/logout")
    suspend fun logout(): MessageResponse

    @GET("auth/me")
    suspend fun getMe(): ApiResponse<UserDto>
}