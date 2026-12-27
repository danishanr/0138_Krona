package com.example.a0138_krona.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class MedicineStatus(val label: String) {
    @SerialName("aktif") ACTIVE("Aktif"),
    @SerialName("selesai") FINISHED("Selesai"),
    @SerialName("dihentikan") STOPPED("Dihentikan"),
}

@Serializable
data class MedicineRequest(
    @SerialName("id_kontrol") val idKontrol: Int,
    @SerialName("nama_obat") val namaObat: String,
    val dosis: String,
    val frekuensi: String,
    @SerialName("aturan_penggunaan") val aturanPenggunaan: String,
    @SerialName("tanggal_mulai") val tanggalMulai: String,
    @SerialName("tanggal_akhir") val tanggalAkhir: String?,
    val status: MedicineStatus,
)

@Serializable
data class MedicineDto(
    @SerialName("id_obat") val idObat: Int,
    @SerialName("id_kontrol") val idKontrol: Int,
    @SerialName("nama_obat") val namaObat: String,
    val dosis: String,
    val frekuensi: String,
    @SerialName("aturan_penggunaan") val aturanPenggunaan: String,
    @SerialName("tanggal_mulai") val tanggalMulai: String,
    @SerialName("tanggal_akhir") val tanggalAkhir: String? = null,
    val status: MedicineStatus,
    // Tidak dikirim server saat menambah obat dan di dalam detail kontrol dokter.
    @SerialName("kontrol_dokter") val kontrolDokter: DoctorVisitSummaryDto? = null,
    val createdAt: String,
    val updatedAt: String,
)

@Serializable
data class DoctorVisitSummaryDto(
    @SerialName("id_kontrol") val idKontrol: Int,
    @SerialName("nama_dokter") val namaDokter: String,
    val tanggal: String,
)