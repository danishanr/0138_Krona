package com.example.a0138_krona.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BloodPressureRequest(
    val sistolik: Int,
    val diastolik: Int,
    val waktu: String,
    val catatan: String?,
)

@Serializable
data class BloodPressureDto(
    @SerialName("id_pengukuran") val idPengukuran: Int,
    @SerialName("id_user") val idUser: Int,
    val sistolik: Int,
    val diastolik: Int,
    val waktu: String,
    val catatan: String? = null,
    val createdAt: String,
    val updatedAt: String,
)

@Serializable
data class BloodPressureStatsDto(
    val total: Int,
    val sistolik: StatRangeDto,
    val diastolik: StatRangeDto,
    val terbaru: BloodPressureDto? = null,
)

@Serializable
data class StatRangeDto(
    @SerialName("rata_rata") val rataRata: Double? = null,
    val min: Int? = null,
    val max: Int? = null,
)