package com.example.a0138_krona.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String,
)

@Serializable
data class RefreshTokenRequest(
    val refreshToken: String,
)

@Serializable
data class UserBasicDto(
    @SerialName("id_user") val idUser: Int,
    val nama: String,
    val email: String,
)

@Serializable
data class UserDto(
    @SerialName("id_user") val idUser: Int,
    val nama: String,
    val email: String,
    val createdAt: String,
    val updatedAt: String,
)

@Serializable
data class LoginDataDto(
    val user: UserBasicDto,
    val accessToken: String,
    val refreshToken: String,
)

@Serializable
data class AccessTokenDto(
    val accessToken: String,
)