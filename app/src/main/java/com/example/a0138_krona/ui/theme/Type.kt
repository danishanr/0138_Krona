package com.example.a0138_krona.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.a0138_krona.R

val Manrope = FontFamily(
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold),
)

private fun manrope(size: Int, lineHeight: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(
        fontFamily = Manrope,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
    )

val Typography = Typography(
    headlineMedium = manrope(28, 36, FontWeight.Bold),
    headlineSmall = manrope(24, 32, FontWeight.Bold),
    titleLarge = manrope(20, 28, FontWeight.Bold),
    titleMedium = manrope(16, 24, FontWeight.SemiBold),
    titleSmall = manrope(14, 20, FontWeight.SemiBold),
    bodyLarge = manrope(16, 24),
    bodyMedium = manrope(14, 20),
    bodySmall = manrope(12, 16),
    labelLarge = manrope(14, 20, FontWeight.SemiBold),
    labelMedium = manrope(12, 16, FontWeight.SemiBold),
    labelSmall = manrope(12, 16),
)

// Lebar digit Manrope berbeda-beda. "tnum" menyamakannya agar angka tekanan darah sejajar.
val BloodPressureLarge = manrope(32, 40, FontWeight.Bold).copy(fontFeatureSettings = "tnum")
val BloodPressureMedium = manrope(20, 28, FontWeight.SemiBold).copy(fontFeatureSettings = "tnum")