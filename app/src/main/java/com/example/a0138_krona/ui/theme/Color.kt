package com.example.a0138_krona.ui.theme

import androidx.compose.ui.graphics.Color

// Warna utama
val Primary = Color(0xFF0068D9)
val PrimaryContainer = Color(0xFFBFEFFC)
val OnPrimaryContainer = Color(0xFF00384A)

// Warna netral
val Background = Color(0xFFF7FAFD)
val Surface = Color(0xFFFFFFFF)
val SurfaceVariant = Color(0xFFEAF0F7)
val TextPrimary = Color(0xFF15202E)
val TextSecondary = Color(0xFF526072)
val Outline = Color(0xFF74839A)
val Border = Color(0xFFDCE4EE)

// Warna status
val Error = Color(0xFFB3261E)
val ErrorContainer = Color(0xFFF9DEDC)
val OnErrorContainer = Color(0xFF7A1C16)
val SuccessContainer = Color(0xFFDDF1E5)
val OnSuccessContainer = Color(0xFF1F5A3C)

// Warna garis grafik tekanan darah
val ChartSistolik = Primary
val ChartDiastolik = Color(0xFFB3478A)

// Warna kartu untuk setiap modul
data class ModuleColor(val container: Color, val content: Color)

val BloodPressureColor = ModuleColor(Color(0xFFA5EBFA), Color(0xFF003F4F))
val SymptomColor = ModuleColor(Color(0xFFFFC9DB), Color(0xFF6E1C3B))
val DoctorVisitColor = ModuleColor(Color(0xFFC5DDFF), Color(0xFF0B3767))
val MedicineColor = ModuleColor(Color(0xFFFFE38A), Color(0xFF523C00))
val LifestyleColor = ModuleColor(Color(0xFFA3EFE6), Color(0xFF00453F))
val ReportColor = ModuleColor(Color(0xFFDCE4EE), Color(0xFF26364A))