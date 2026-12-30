package com.example.a0138_krona.ui.medicine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a0138_krona.data.remote.dto.MedicineStatus
import com.example.a0138_krona.ui.components.DateField
import com.example.a0138_krona.ui.components.KronaChip
import com.example.a0138_krona.ui.components.KronaTextField

// Isian yang sama untuk halaman tambah obat dan halaman detail obat.
@Composable
fun MedicineFormFields(uiState: MedicineFormUiState, viewModel: MedicineFormViewModel) {
    val enabled = !uiState.isLoading
    val errors = uiState.errors

    KronaTextField(
        value = uiState.namaObat,
        onValueChange = viewModel::onNamaObatChange,
        label = "Nama obat",
        error = errors["nama_obat"],
        enabled = enabled,
    )
    KronaTextField(
        value = uiState.dosis,
        onValueChange = viewModel::onDosisChange,
        label = "Dosis, contoh: 5 mg",
        error = errors["dosis"],
        enabled = enabled,
    )
    KronaTextField(
        value = uiState.frekuensi,
        onValueChange = viewModel::onFrekuensiChange,
        label = "Frekuensi, contoh: 1x sehari",
        error = errors["frekuensi"],
        enabled = enabled,
    )
    KronaTextField(
        value = uiState.aturanPenggunaan,
        onValueChange = viewModel::onAturanPenggunaanChange,
        label = "Aturan penggunaan",
        error = errors["aturan_penggunaan"],
        enabled = enabled,
    )

    Text("Masa penggunaan (akhir opsional)", style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        DateField(
            label = "Mulai",
            value = uiState.tanggalMulai,
            onValueChange = viewModel::onTanggalMulaiChange,
            modifier = Modifier.weight(1f),
            enabled = enabled,
            allowFuture = true,
        )
        DateField(
            label = "Akhir",
            value = uiState.tanggalAkhir,
            onValueChange = viewModel::onTanggalAkhirChange,
            modifier = Modifier.weight(1f),
            enabled = enabled,
            allowFuture = true,
        )
    }
    errors["tanggal_mulai"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    errors["tanggal_akhir"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    if (uiState.tanggalAkhir != null) {
        TextButton(
            onClick = { viewModel.onTanggalAkhirChange(null) },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Kosongkan tanggal akhir")
        }
    }

    Text("Status", style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MedicineStatus.entries.forEach { status ->
            KronaChip(
                text = status.label,
                selected = status == uiState.status,
                onClick = { viewModel.onStatusChange(status) },
                enabled = enabled,
            )
        }
    }
    errors["status"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
}
