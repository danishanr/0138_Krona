package com.example.a0138_krona.data.remote

import com.example.a0138_krona.data.remote.dto.ErrorResponse
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.net.HttpURLConnection.HTTP_BAD_REQUEST
import java.net.HttpURLConnection.HTTP_CONFLICT
import java.net.HttpURLConnection.HTTP_NOT_FOUND
import java.net.HttpURLConnection.HTTP_UNAUTHORIZED

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Failure(val error: ApiError) : ApiResult<Nothing>
}

sealed interface ApiError {
    val message: String

    data class Validation(
        override val message: String,
        val fieldErrors: Map<String, String>,
    ) : ApiError

    data class Unauthorized(override val message: String) : ApiError

    data class NotFound(override val message: String) : ApiError

    data class Conflict(override val message: String) : ApiError

    data class Server(override val message: String) : ApiError

    data object Network : ApiError {
        override val message = "Tidak dapat terhubung ke server. Periksa koneksi internet Anda."
    }
}

suspend fun <T> safeApiCall(json: Json, call: suspend () -> T): ApiResult<T> =
    try {
        ApiResult.Success(call())
    } catch (error: HttpException) {
        ApiResult.Failure(error.toApiError(json))
    } catch (_: SerializationException) {
        ApiResult.Failure(ApiError.Server("Respons server tidak dapat dibaca."))
    } catch (_: IOException) {
        ApiResult.Failure(ApiError.Network)
    }

private fun HttpException.toApiError(json: Json): ApiError {
    val body = parseErrorBody(json)
    val serverMessage = body?.message?.takeIf(String::isNotBlank)

    return when (code()) {
        HTTP_BAD_REQUEST -> ApiError.Validation(
            message = serverMessage ?: "Data tidak valid",
            fieldErrors = body?.errors.orEmpty()
                .groupBy({ it.field }, { it.message })
                .mapValues { (_, messages) -> messages.first() },
        )

        HTTP_UNAUTHORIZED -> ApiError.Unauthorized(
            serverMessage ?: "Sesi Anda telah berakhir. Silakan login kembali.",
        )

        HTTP_NOT_FOUND -> ApiError.NotFound(serverMessage ?: "Data tidak ditemukan")

        HTTP_CONFLICT -> ApiError.Conflict(
            serverMessage ?: "Data bentrok dengan data yang sudah ada.",
        )

        else -> ApiError.Server("Terjadi kesalahan pada server. Silakan coba lagi.")
    }
}

private fun HttpException.parseErrorBody(json: Json): ErrorResponse? {
    val body = response()?.errorBody()?.string() ?: return null
    return try {
        json.decodeFromString<ErrorResponse>(body)
    } catch (_: SerializationException) {
        null
    }
}