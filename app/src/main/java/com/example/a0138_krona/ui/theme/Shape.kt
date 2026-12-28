package com.example.a0138_krona.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val Shapes = Shapes(
    extraSmall = RoundedCornerShape(16.dp), // input
    small = RoundedCornerShape(20.dp), // chip
    medium = RoundedCornerShape(20.dp), // kartu
    large = RoundedCornerShape(28.dp), // FAB
    extraLarge = RoundedCornerShape(28.dp), // dialog
)

// Tombol Material 3 tidak mengikuti Shapes, jadi bentuknya dipasang langsung.
val ButtonShape = RoundedCornerShape(28.dp)