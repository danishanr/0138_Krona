package com.example.a0138_krona.util

import java.time.LocalDate
import java.time.ZoneId

// Backend membaca tanggal tanpa jam sebagai hari UTC. Karena itu batas hari dihitung
// dengan zona waktu perangkat, lalu dikirim sebagai waktu ISO8601 lengkap.
fun LocalDate.startOfDayIso(zone: ZoneId = ZoneId.systemDefault()): String =
    atStartOfDay(zone).toInstant().toString()

fun LocalDate.endOfDayIso(zone: ZoneId = ZoneId.systemDefault()): String =
    plusDays(1).atStartOfDay(zone).toInstant().minusMillis(1).toString()