package com.example.a0138_krona.util

import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val indonesia = Locale.forLanguageTag("id-ID")
private val dateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", indonesia)
private val fullDateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", indonesia)
private val shortDateFormatter = DateTimeFormatter.ofPattern("d MMM", indonesia)
private val timeFormatter = DateTimeFormatter.ofPattern("HH.mm", indonesia)
private val dateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy, HH.mm", indonesia)

// Contoh hasil: "23 Des 2026".
fun formatDate(date: LocalDate): String = date.format(dateFormatter)

// Contoh hasil: "Senin, 28 Desember 2026", dipakai di Beranda.
fun formatFullDate(date: LocalDate): String = date.format(fullDateFormatter)

// Membaca tanggal dari API. Hanya 10 huruf pertama (YYYY-MM-DD) yang dipakai.
fun parseDate(value: String): LocalDate = LocalDate.parse(value.take(10))

// Contoh hasil: "08.00".
fun formatTime(time: LocalTime): String = time.format(timeFormatter)

// Mengubah waktu ISO8601 dari server menjadi waktu lokal, misalnya "23 Des 2026, 08.00".
fun formatDateTime(isoDateTime: String): String =
    toLocalTimeZone(isoDateTime).format(dateTimeFormatter)

// Contoh hasil: "23 Des", dipakai di sumbu grafik.
fun formatShortDate(isoDateTime: String): String =
    toLocalTimeZone(isoDateTime).format(shortDateFormatter)

private fun toLocalTimeZone(isoDateTime: String) =
    OffsetDateTime.parse(isoDateTime).atZoneSameInstant(ZoneId.systemDefault())