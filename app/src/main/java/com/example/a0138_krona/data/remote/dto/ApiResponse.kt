package com.example.a0138_krona.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val message: String = "",
    val data: T,
)

@Serializable
data class PaginatedResponse<T>(
    val success: Boolean,
    val message: String = "",
    val data: List<T>,
    val meta: PaginationMeta,
)

@Serializable
data class PaginationMeta(
    val page: Int,
    val limit: Int,
    val total: Int,
    val totalPages: Int,
)

@Serializable
data class MessageResponse(
    val success: Boolean,
    val message: String = "",
)

@Serializable
data class ErrorResponse(
    val success: Boolean = false,
    val message: String = "",
    val errors: List<FieldError> = emptyList(),
)

@Serializable
data class FieldError(
    val field: String,
    val message: String,
)