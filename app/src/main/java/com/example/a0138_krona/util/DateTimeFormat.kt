package com.example.a0138_krona.util

import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val indonesia = Locale.forLanguageTag("id-ID")
private val dateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", indonesia)
private val dateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy, HH.mm", indonesia)

// Contoh hasil: "23 Des 2026".
fun formatDate(date: LocalDate): String = date.format(dateFormatter)

// Mengubah waktu ISO8601 dari server menjadi waktu lokal, misalnya "23 Des 2026, 08.00".
fun formatDateTime(isoDateTime: String): String =
    OffsetDateTime.parse(isoDateTime)
        .atZoneSameInstant(ZoneId.systemDefault())
        .format(dateTimeFormatter)