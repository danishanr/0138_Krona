package com.example.a0138_krona.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DoctorVisitRequest(
    @SerialName("nama_dokter") val namaDokter: String,
    val tanggal: String,
    @SerialName("target_sistolik") val targetSistolik: Int?,
    @SerialName("target_diastolik") val targetDiastolik: Int?,
    val catatan: String?,
)

@Serializable
data class DoctorVisitDto(
    @SerialName("id_kontrol") val idKontrol: Int,
    @SerialName("id_user") val idUser: Int,
    @SerialName("nama_dokter") val namaDokter: String,
    val tanggal: String,
    @SerialName("target_sistolik") val targetSistolik: Int? = null,
    @SerialName("target_diastolik") val targetDiastolik: Int? = null,
    val catatan: String? = null,
    val obat: List<MedicineDto> = emptyList(), // hanya dikirim server di halaman detail
    val createdAt: String,
    val updatedAt: String,
)