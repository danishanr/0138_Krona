package com.example.a0138_krona.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.a0138_krona.R

val Syne = FontFamily(
    Font(R.font.syne_medium, FontWeight.Normal),
    Font(R.font.syne_semibold, FontWeight.SemiBold),
)

// Angka bawaan Syne tingginya naik turun. "lnum" membuatnya sama tinggi
// dan "tnum" membuatnya sama lebar, jadi angka tekanan darah sejajar.
private fun syne(size: Int, lineHeight: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(
        fontFamily = Syne,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        fontFeatureSettings = "lnum, tnum",
    )

val Typography = Typography(
    headlineMedium = syne(28, 36, FontWeight.SemiBold),
    headlineSmall = syne(24, 32, FontWeight.SemiBold),
    titleLarge = syne(20, 28, FontWeight.SemiBold),
    titleMedium = syne(16, 24, FontWeight.SemiBold),
    titleSmall = syne(14, 20, FontWeight.SemiBold),
    bodyLarge = syne(16, 24),
    bodyMedium = syne(14, 20),
    bodySmall = syne(12, 16),
    labelLarge = syne(14, 20, FontWeight.SemiBold),
    labelMedium = syne(12, 16, FontWeight.SemiBold),
    labelSmall = syne(12, 16),
)

val BloodPressureLarge = syne(32, 40, FontWeight.SemiBold)
val BloodPressureMedium = syne(20, 28, FontWeight.SemiBold)