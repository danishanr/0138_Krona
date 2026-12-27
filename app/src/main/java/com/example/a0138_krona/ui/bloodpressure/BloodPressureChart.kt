package com.example.a0138_krona.ui.bloodpressure

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.example.a0138_krona.data.remote.dto.BloodPressureDto
import com.example.a0138_krona.ui.theme.ChartDiastolik
import com.example.a0138_krona.ui.theme.ChartSistolik
import com.example.a0138_krona.util.formatShortDate
import java.time.OffsetDateTime

// data harus sudah urut dari yang terlama ke yang terbaru.
@Composable
fun BloodPressureChart(data: List<BloodPressureDto>) {
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.bodySmall
        .copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    // Batas sumbu Y dibulatkan ke kelipatan 20 di bawah dan di atas data.
    val minY = data.minOf { it.diastolik } / 20 * 20
    val maxY = (data.maxOf { it.sistolik } / 20 + 1) * 20
    val step = if (maxY - minY > 120) 40 else 20

    val times = data.map { OffsetDateTime.parse(it.waktu).toEpochSecond() }
    val duration = times.last() - times.first()

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .semantics {
                contentDescription = "Grafik tren sistolik dan diastolik, ${data.size} pengukuran"
            },
    ) {
        val left = 36.dp.toPx() // ruang untuk angka sumbu Y
        val right = size.width - 8.dp.toPx()
        val top = 8.dp.toPx()
        val bottom = size.height - 24.dp.toPx() // ruang untuk tanggal

        // Mengubah nilai mmHg dan urutan data menjadi posisi di layar.
        fun y(value: Int) = bottom - (bottom - top) * (value - minY) / (maxY - minY)
        fun x(index: Int) =
            if (duration == 0L) (left + right) / 2
            else left + (right - left) * (times[index] - times.first()) / duration

        for (value in minY..maxY step step) {
            drawLine(gridColor, Offset(left, y(value)), Offset(right, y(value)), 1.dp.toPx())
            val label = textMeasurer.measure("$value", labelStyle)
            drawText(label, topLeft = Offset(0f, y(value) - label.size.height / 2))
        }

        val firstDate = textMeasurer.measure(formatShortDate(data.first().waktu), labelStyle)
        val lastDate = textMeasurer.measure(formatShortDate(data.last().waktu), labelStyle)
        val dateY = size.height - firstDate.size.height
        if (duration == 0L) {
            drawText(lastDate, topLeft = Offset(x(0) - lastDate.size.width / 2, dateY))
        } else {
            drawText(firstDate, topLeft = Offset(left, dateY))
            drawText(lastDate, topLeft = Offset(right - lastDate.size.width, dateY))
        }

        drawSeries(data.indices.map { Offset(x(it), y(data[it].sistolik)) }, ChartSistolik)
        drawSeries(data.indices.map { Offset(x(it), y(data[it].diastolik)) }, ChartDiastolik)
    }

    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        LegendItem("Sistolik", ChartSistolik)
        LegendItem("Diastolik", ChartDiastolik)
    }
}

// Menggambar satu garis: penghubung antar titik, lalu titiknya di atas garis.
private fun DrawScope.drawSeries(points: List<Offset>, color: Color) {
    points.zipWithNext { start, end ->
        drawLine(color, start, end, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
    }
    points.forEach { drawCircle(color, radius = 4.dp.toPx(), center = it) }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(12.dp)
                .background(color, CircleShape),
        )
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}