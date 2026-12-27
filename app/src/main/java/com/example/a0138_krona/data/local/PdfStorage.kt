package com.example.a0138_krona.data.local

import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// Menyimpan PDF di penyimpanan internal. Setiap akun punya folder sendiri agar
// laporannya tidak terlihat oleh akun lain di perangkat yang sama.
class PdfStorage(private val rootFolder: File) {

    fun getFiles(userId: Int): List<File> =
        userFolder(userId).listFiles().orEmpty()
            .filter { it.extension == "pdf" }
            .sortedByDescending { it.name }

    fun save(userId: Int, write: (OutputStream) -> Unit) {
        val folder = userFolder(userId)
        folder.mkdirs()
        val fileName = "tekanan-darah-${LocalDateTime.now().format(fileNameFormatter)}"

        // Tulis ke berkas sementara dulu agar PDF yang gagal dibuat tidak masuk daftar.
        val temporaryFile = File(folder, "$fileName.tmp")
        try {
            temporaryFile.outputStream().use(write)
            if (!temporaryFile.renameTo(File(folder, "$fileName.pdf"))) {
                throw IOException("Berkas PDF tidak dapat disimpan")
            }
        } finally {
            temporaryFile.delete()
        }
    }

    private fun userFolder(userId: Int) = File(rootFolder, userId.toString())

    private companion object {
        val fileNameFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")
    }
}