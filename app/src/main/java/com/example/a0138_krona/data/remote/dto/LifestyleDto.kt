package com.example.a0138_krona.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// SerialName dipakai di isi JSON, value dipakai sebagai filter di URL pencarian.
@Serializable
enum class LifestyleCategory(val value: String, val label: String) {
    @SerialName("aktivitas_fisik") PHYSICAL_ACTIVITY("aktivitas_fisik", "Aktivitas fisik"),
    @SerialName("pola_makan") DIET("pola_makan", "Pola makan"),
    @SerialName("tidur") SLEEP("tidur", "Tidur"),
    @SerialName("lainnya") OTHER("lainnya", "Lainnya"),
}

@Serializable
data class LifestyleRequest(
    val judul: String,
    val kategori: LifestyleCategory,
    val target: String?,
    val nilai: String?,
    val waktu: String,
)

@Serializable
data class LifestyleDto(
    @SerialName("id_gaya_hidup") val idGayaHidup: Int,
    @SerialName("id_user") val idUser: Int,
    val judul: String,
    val kategori: LifestyleCategory,
    val target: String? = null,
    val nilai: String? = null, // progres pelaksanaan
    val waktu: String,
    val createdAt: String,
    val updatedAt: String,
)