package com.example.a0138_krona.ui.medicine

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0138_krona.data.remote.dto.MedicineDto
import com.example.a0138_krona.ui.AppViewModelProvider
import com.example.a0138_krona.ui.components.DetailRow
import com.example.a0138_krona.ui.components.ErrorContent
import com.example.a0138_krona.ui.components.KronaButton
import com.example.a0138_krona.ui.components.KronaTopBar
import com.example.a0138_krona.ui.components.LoadingContent
import com.example.a0138_krona.util.formatDate
import com.example.a0138_krona.util.parseDate

// Sesuai Activity Diagram, detail dan formulir ubah obat berada di satu halaman.
@Composable
fun MedicineDetailScreen(
    id: Int,
    onBackClick: () -> Unit,
    viewModel: MedicineFormViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val item = uiState.item
    val loadError = uiState.loadError
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(id) { viewModel.load(id) }
    LaunchedEffect(uiState.message) {
        uiState.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.onMessageShown()
        }
    }

    Scaffold(
        topBar = { KronaTopBar(title = "Detail Obat", onBackClick = onBackClick) },
        snackbarHost = { SnackbarHost(snackbarHostState, Modifier.imePadding()) },
    ) { innerPadding ->
        val modifier = Modifier
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)
        when {
            item != null -> Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            ) {
                MedicineInfo(item)
                Text("Ubah data obat", style = MaterialTheme.typography.titleMedium)
                MedicineFormFields(uiState = uiState, viewModel = viewModel)
                KronaButton(
                    text = "Simpan",
                    onClick = viewModel::update,
                    isLoading = uiState.isLoading,
                )
            }
            loadError != null -> ErrorContent(loadError, { viewModel.load(id) }, modifier)
            else -> LoadingContent(modifier)
        }
    }
}

@Composable
private fun MedicineInfo(item: MedicineDto) {
    val tanggalMulai = formatDate(parseDate(item.tanggalMulai))
    val tanggalAkhir = item.tanggalAkhir?.let { formatDate(parseDate(it)) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            Text(item.namaObat, style = MaterialTheme.typography.titleLarge)
            HorizontalDivider()
            DetailRow("Dosis dan frekuensi", "${item.dosis}, ${item.frekuensi}")
            DetailRow("Aturan penggunaan", item.aturanPenggunaan)
            DetailRow(
                label = "Masa penggunaan",
                value = if (tanggalAkhir == null) {
                    "Mulai $tanggalMulai"
                } else {
                    "$tanggalMulai - $tanggalAkhir"
                },
            )
            DetailRow("Status", item.status.label)
            item.kontrolDokter?.let { visit ->
                DetailRow(
                    label = "Kontrol dokter",
                    value = "${visit.namaDokter}, ${formatDate(parseDate(visit.tanggal))}",
                )
            }
        }
    }
}