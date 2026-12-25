package com.example.a0138_krona.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.a0138_krona.R

val OpenSans = FontFamily(
    Font(R.font.open_sans_regular, FontWeight.Normal),
    Font(R.font.open_sans_semibold, FontWeight.SemiBold),
    Font(R.font.open_sans_bold, FontWeight.Bold),
)

private fun openSans(size: Int, lineHeight: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(
        fontFamily = OpenSans,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
    )

val Typography = Typography(
    headlineMedium = openSans(28, 36, FontWeight.Bold),
    headlineSmall = openSans(24, 32, FontWeight.Bold),
    titleLarge = openSans(20, 28, FontWeight.Bold),
    titleMedium = openSans(16, 24, FontWeight.SemiBold),
    titleSmall = openSans(14, 20, FontWeight.SemiBold),
    bodyLarge = openSans(16, 24),
    bodyMedium = openSans(14, 20),
    bodySmall = openSans(12, 16),
    labelLarge = openSans(14, 20, FontWeight.SemiBold),
    labelMedium = openSans(12, 16, FontWeight.SemiBold),
    labelSmall = openSans(12, 16),
)

// "tnum" membuat semua digit sama lebar sehingga angka tekanan darah sejajar.
val BloodPressureLarge = openSans(32, 40, FontWeight.Bold).copy(fontFeatureSettings = "tnum")
val BloodPressureMedium = openSans(20, 28, FontWeight.SemiBold).copy(fontFeatureSettings = "tnum")