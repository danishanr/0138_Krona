package com.example.a0138_krona.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// SerialName adalah nilai yang dikirim ke API, label adalah teks yang tampil di layar.
@Serializable
enum class Severity(val label: String) {
    @SerialName("ringan") MILD("Ringan"),
    @SerialName("sedang") MODERATE("Sedang"),
    @SerialName("berat") SEVERE("Berat"),
}

@Serializable
data class SymptomRequest(
    @SerialName("nama_gejala") val namaGejala: String,
    @SerialName("tingkat_keparahan") val tingkatKeparahan: Severity,
    val waktu: String,
    val catatan: String?,
)

@Serializable
data class SymptomDto(
    @SerialName("id_gejala") val idGejala: Int,
    @SerialName("id_user") val idUser: Int,
    @SerialName("nama_gejala") val namaGejala: String,
    @SerialName("tingkat_keparahan") val tingkatKeparahan: Severity,
    val waktu: String,
    val catatan: String? = null,
    val createdAt: String,
    val updatedAt: String,
)