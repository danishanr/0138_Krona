package com.example.a0138_krona.ui.theme

import androidx.compose.ui.graphics.Color

// Warna utama
val Primary = Color(0xFF0B62B8)
val PrimaryContainer = Color(0xFFDCEBFA)
val OnPrimaryContainer = Color(0xFF0A3E73)

// Warna netral
val Background = Color(0xFFF7F9FB)
val Surface = Color(0xFFFFFFFF)
val SurfaceVariant = Color(0xFFEDF1F5)
val TextPrimary = Color(0xFF1B2430)
val TextSecondary = Color(0xFF55606E)
val Outline = Color(0xFF788492)
val Border = Color(0xFFDCE2E8)

// Warna status
val Error = Color(0xFFB3261E)
val ErrorContainer = Color(0xFFF9DEDC)
val OnErrorContainer = Color(0xFF7A1C16)
val SuccessContainer = Color(0xFFDDF1E5)
val OnSuccessContainer = Color(0xFF1F5A3C)

// Warna garis grafik tekanan darah
val ChartSistolik = Primary
val ChartDiastolik = Color(0xFFB4506A)

// Warna kartu untuk setiap modul
data class ModuleColor(val container: Color, val content: Color)

val BloodPressureColor = ModuleColor(Color(0xFFD3EFF1), Color(0xFF0F4F55))
val SymptomColor = ModuleColor(Color(0xFFFBE1E8), Color(0xFF7A2F45))
val DoctorVisitColor = ModuleColor(Color(0xFFDFE6F3), Color(0xFF2F4468))
val MedicineColor = ModuleColor(Color(0xFFFCEBB8), Color(0xFF654600))
val LifestyleColor = ModuleColor(Color(0xFFD7EFE4), Color(0xFF1F5140))