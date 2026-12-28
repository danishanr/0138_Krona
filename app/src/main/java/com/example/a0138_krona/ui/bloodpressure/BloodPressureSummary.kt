package com.example.a0138_krona.ui.bloodpressure

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.a0138_krona.R
import com.example.a0138_krona.data.remote.dto.BloodPressureDto
import com.example.a0138_krona.data.remote.dto.BloodPressureStatsDto
import com.example.a0138_krona.data.remote.dto.StatRangeDto
import com.example.a0138_krona.ui.components.FeatureCard
import com.example.a0138_krona.ui.components.KronaCard
import com.example.a0138_krona.ui.theme.BloodPressureLarge
import com.example.a0138_krona.ui.theme.ChartDiastolik
import com.example.a0138_krona.ui.theme.ChartSistolik
import com.example.a0138_krona.util.formatDateTime
import kotlin.math.roundToInt

@Composable
fun BloodPressureSummary(stats: BloodPressureStatsDto, latest: BloodPressureDto) {
    FeatureCard(image = R.drawable.img_heart) {
        Text("Pengukuran terakhir (mmHg)", style = MaterialTheme.typography.titleSmall)
        Text("${latest.sistolik}/${latest.diastolik}", style = BloodPressureLarge)
        Text(formatDateTime(latest.waktu), style = MaterialTheme.typography.bodyMedium)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        AverageCard("Sistolik", ChartSistolik, stats.sistolik, Modifier.weight(1f))
        AverageCard("Diastolik", ChartDiastolik, stats.diastolik, Modifier.weight(1f))
    }
    Text(
        text = "Dari ${stats.total} pengukuran",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

// Rata-rata, nilai terendah, dan nilai tertinggi untuk sistolik atau diastolik.
@Composable
private fun AverageCard(
    label: String,
    color: Color,
    range: StatRangeDto,
    modifier: Modifier = Modifier,
) {
    KronaCard(modifier = modifier) {
        LegendItem(label, color)
        Text(
            text = range.rataRata?.roundToInt()?.toString() ?: "-",
            style = BloodPressureLarge,
        )
        Text(
            text = "Rata-rata\nTerendah ${range.min ?: "-"}\nTertinggi ${range.max ?: "-"}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}