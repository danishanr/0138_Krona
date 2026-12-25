package com.example.a0138_krona.util

import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy, HH.mm", Locale.forLanguageTag("id-ID"))

// Mengubah waktu ISO8601 dari server menjadi waktu lokal, misalnya "23 Des 2026, 08.00".
fun formatDateTime(isoDateTime: String): String =
    OffsetDateTime.parse(isoDateTime)
        .atZoneSameInstant(ZoneId.systemDefault())
        .format(dateTimeFormatter)