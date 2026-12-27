package com.example.a0138_krona.ui.bloodpressure

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.example.a0138_krona.data.remote.dto.BloodPressureDto
import com.example.a0138_krona.data.remote.dto.BloodPressureStatsDto
import com.example.a0138_krona.data.remote.dto.StatRangeDto
import com.example.a0138_krona.ui.theme.BloodPressureLarge
import com.example.a0138_krona.util.formatDateTime
import kotlin.math.roundToInt

@Composable
fun BloodPressureSummary(stats: BloodPressureStatsDto, latest: BloodPressureDto) {
    Text("Pengukuran terakhir", style = MaterialTheme.typography.titleMedium)
    Text("${latest.sistolik}/${latest.diastolik} mmHg", style = BloodPressureLarge)
    Text(
        text = formatDateTime(latest.waktu),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    HorizontalDivider()
    StatsRow("mmHg", "Rata-rata", "Terendah", "Tertinggi")
    StatsRow("Sistolik", stats.sistolik)
    StatsRow("Diastolik", stats.diastolik)
    Text(
        text = "Dari ${stats.total} pengukuran",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun StatsRow(label: String, range: StatRangeDto) {
    StatsRow(
        label = label,
        average = range.rataRata?.roundToInt()?.toString() ?: "-",
        min = range.min?.toString() ?: "-",
        max = range.max?.toString() ?: "-",
    )
}

@Composable
private fun StatsRow(label: String, average: String, min: String, max: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        listOf(average, min, max).forEach { value ->
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
            )
        }
    }
}