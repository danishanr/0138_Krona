package com.example.a0138_krona.ui.bloodpressure

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0138_krona.ui.AppViewModelProvider
import com.example.a0138_krona.ui.components.EmptyContent
import com.example.a0138_krona.ui.components.ErrorContent
import com.example.a0138_krona.ui.components.KronaTopBar
import com.example.a0138_krona.ui.components.LoadingContent

@Composable
fun BloodPressureStatsScreen(
    onBackClick: () -> Unit,
    viewModel: BloodPressureStatsViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { KronaTopBar(title = "Statistik Tekanan Darah", onBackClick = onBackClick) },
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatsPeriod.entries.forEach { period ->
                    FilterChip(
                        selected = period == uiState.period,
                        onClick = { viewModel.onPeriodChange(period) },
                        label = { Text(period.label) },
                    )
                }
            }
            StatsContent(uiState = uiState, onRetry = viewModel::load)
        }
    }
}

@Composable
private fun StatsContent(uiState: BloodPressureStatsUiState, onRetry: () -> Unit) {
    val stats = uiState.stats
    val latest = stats?.terbaru

    when {
        uiState.isLoading -> LoadingContent(Modifier.padding(24.dp))
        uiState.error != null -> ErrorContent(uiState.error, onRetry)
        // Saat total 0, server mengirim null untuk rata-rata, min, max, dan terbaru.
        stats == null || latest == null || uiState.chartData.isEmpty() ->
            EmptyContent("Belum ada pengukuran pada periode ini.")
        else -> {
            SectionCard { BloodPressureSummary(stats = stats, latest = latest) }
            SectionCard {
                Text("Tren tekanan darah (mmHg)", style = MaterialTheme.typography.titleMedium)
                BloodPressureChart(uiState.chartData)
                if (stats.total > uiState.chartData.size) {
                    Text(
                        text = "Menampilkan ${uiState.chartData.size} pengukuran terbaru " +
                                "dari ${stats.total}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp),
            content = content,
        )
    }
}