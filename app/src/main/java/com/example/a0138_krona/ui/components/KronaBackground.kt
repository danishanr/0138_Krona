package com.example.a0138_krona.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.a0138_krona.ui.theme.GradientBlue
import com.example.a0138_krona.ui.theme.GradientCyan
import com.example.a0138_krona.ui.theme.GradientPurple

// Latar gradasi yang dipakai semua layar.
@Composable
fun KronaBackground(content: @Composable () -> Unit) {
    Box {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Tiga cahaya warna dari pojok layar.
            drawGlow(GradientPurple, center = Offset(size.width, 0f), radius = size.width * 1.1f)
            drawGlow(GradientCyan, center = Offset(0f, size.height), radius = size.width * 0.8f)
            drawGlow(GradientBlue, center = Offset(size.width, size.height), radius = size.width * 0.8f)

            // Dua garis orbit di kanan atas.
            drawCircle(
                color = Color.White.copy(alpha = 0.5f),
                radius = 150.dp.toPx(),
                center = Offset(size.width - 48.dp.toPx(), 150.dp.toPx()),
                style = Stroke(width = 1.dp.toPx()),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.8f),
                radius = 76.dp.toPx(),
                center = Offset(size.width - 64.dp.toPx(), 40.dp.toPx()),
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 6.dp.toPx())),
                ),
            )
        }
        content()
    }
}

// Warna penuh di titik pusat, lalu memudar sampai transparan di tepi radius.
private fun DrawScope.drawGlow(color: Color, center: Offset, radius: Float) {
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(color, color.copy(alpha = 0f)),
            center = center,
            radius = radius,
        ),
    )
}