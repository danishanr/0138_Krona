package com.example.a0138_krona.ui.doctorvisit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0138_krona.R
import com.example.a0138_krona.data.remote.dto.DoctorVisitDto
import com.example.a0138_krona.data.remote.dto.MedicineDto
import com.example.a0138_krona.ui.AppViewModelProvider
import com.example.a0138_krona.ui.components.DeleteButton
import com.example.a0138_krona.ui.components.DetailRow
import com.example.a0138_krona.ui.components.ErrorContent
import com.example.a0138_krona.ui.components.KronaButton
import com.example.a0138_krona.ui.components.KronaCard
import com.example.a0138_krona.ui.components.KronaTopBar
import com.example.a0138_krona.ui.components.LoadingContent
import com.example.a0138_krona.util.formatDate
import com.example.a0138_krona.util.parseDate

@Composable
fun DoctorVisitDetailScreen(
    id: Int,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleted: () -> Unit,
    successMessage: String?,
    onSuccessMessageShown: () -> Unit,
    viewModel: DoctorVisitDetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val item = uiState.item
    val error = uiState.error
    val snackbarHostState = remember { SnackbarHostState() }

    LifecycleResumeEffect(id) {
        viewModel.load(id)
        onPauseOrDispose { }
    }
    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) onDeleted()
    }
    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            snackbarHostState.showSnackbar(successMessage)
            onSuccessMessageShown()
        }
    }
    LaunchedEffect(uiState.message) {
        uiState.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.onMessageShown()
        }
    }

    Scaffold(
        topBar = {
            KronaTopBar(
                title = "Detail Kontrol Dokter",
                onBackClick = onBackClick,
                image = R.drawable.img_stethoscope,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when {
            item != null -> Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            ) {
                DoctorVisitInfo(item)
                MedicineInfo(item.obat)
                KronaButton(
                    text = "Ubah",
                    onClick = { if (!uiState.isDeleting) onEditClick() },
                    isLoading = false,
                )
                DeleteButton(
                    onDelete = { viewModel.delete(id) },
                    isLoading = uiState.isDeleting,
                )
            }
            error != null -> ErrorContent(error, onRetry = { viewModel.load(id) }, modifier)
            else -> LoadingContent(modifier)
        }
    }
}

@Composable
private fun DoctorVisitInfo(item: DoctorVisitDto) {
    KronaCard {
        Text(item.namaDokter, style = MaterialTheme.typography.titleLarge)
        HorizontalDivider()
        DetailRow("Tanggal kontrol", formatDate(parseDate(item.tanggal)))
        DetailRow("Target sistolik", formatTarget(item.targetSistolik))
        DetailRow("Target diastolik", formatTarget(item.targetDiastolik))
        DetailRow("Catatan", if (item.catatan.isNullOrBlank()) "Tidak ada catatan" else item.catatan)
    }
}

@Composable
private fun MedicineInfo(medicines: List<MedicineDto>) {
    KronaCard {
        Text("Obat dari kontrol ini", style = MaterialTheme.typography.titleMedium)
        if (medicines.isEmpty()) {
            Text("Belum ada data obat", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        medicines.forEach { medicine ->
            DetailRow(
                label = medicine.namaObat,
                value = "${medicine.dosis}, ${medicine.frekuensi} (${medicine.status.label})",
            )
        }
    }
}

private fun formatTarget(target: Int?): String =
    if (target == null) "Tidak diisi" else "$target mmHg"