package com.example.a0138_krona.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val Shapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp), // input
    small = RoundedCornerShape(8.dp), // chip
    medium = RoundedCornerShape(16.dp), // kartu
    large = RoundedCornerShape(16.dp), // FAB
    extraLarge = RoundedCornerShape(24.dp), // dialog
)

// Tombol Material 3 tidak mengikuti Shapes, jadi bentuknya dipasang langsung.
val ButtonShape = RoundedCornerShape(12.dp)

val HeaderShape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)