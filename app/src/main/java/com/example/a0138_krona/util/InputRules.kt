package com.example.a0138_krona.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

private const val BCRYPT_MAX_BYTES = 72

// Aturan karakter sama dengan validator di backend.
// \p{L} = huruf, \p{M} = tanda pada huruf, \p{N} = angka.
enum class TextRule(val pattern: Regex, val message: String) {
    PERSON_NAME(
        Regex("""^(?=.*\p{L})[\p{L}\p{M} .,'’()\-]+$"""),
        "hanya boleh berisi huruf dan tanda . , ' ( ) -",
    ),
    ITEM_NAME(
        Regex("""^(?=.*\p{L})[\p{L}\p{M}\p{N} .,'’()/\&+%\-]+$"""),
        "harus mengandung huruf, tanpa karakter khusus seperti @ # < >",
    ),
    DOSAGE(
        Regex("""^(?=.*[\p{L}×])[\p{L}\p{M}\p{N} .,:()/+%×\-]+$"""),
        "harus mengandung huruf tanpa karakter khusus, misalnya 5 mg atau 1x sehari",
    ),
    INSTRUCTION(
        Regex("""[\s\S]*\p{L}[\s\S]*"""),
        "harus mengandung huruf",
    ),
}

// Mengembalikan pesan kesalahan, atau null jika teks valid.
fun textError(label: String, value: String, maxLength: Int, rule: TextRule? = null): String? {
    val text = value.trim()
    return when {
        text.isEmpty() -> "$label wajib diisi"
        text.length > maxLength -> "$label maksimal $maxLength karakter"
        rule != null && !rule.pattern.matches(text) -> "$label ${rule.message}"
        else -> null
    }
}

fun validatePassword(password: String): String? = when {
    password.isEmpty() -> "Password wajib diisi"
    password.length < 8 || password.toByteArray().size > BCRYPT_MAX_BYTES ->
        "Password harus 8 sampai 72 karakter"
    password.none { it.isLetter() } || password.none { it in '0'..'9' } ->
        "Password harus mengandung huruf dan angka"
    else -> null
}

fun futureTimeError(tanggal: LocalDate, jam: LocalTime): String? =
    if (tanggal.atTime(jam) > LocalDateTime.now()) "Waktu tidak boleh di masa depan" else null
