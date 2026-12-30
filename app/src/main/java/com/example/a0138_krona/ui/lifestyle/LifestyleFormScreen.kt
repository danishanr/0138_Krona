package com.example.a0138_krona.ui.lifestyle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0138_krona.R
import com.example.a0138_krona.ui.AppViewModelProvider
import com.example.a0138_krona.ui.components.DateField
import com.example.a0138_krona.ui.components.ErrorContent
import com.example.a0138_krona.ui.components.KronaButton
import com.example.a0138_krona.ui.components.KronaCard
import com.example.a0138_krona.ui.components.KronaTextField
import com.example.a0138_krona.ui.components.KronaTopBar
import com.example.a0138_krona.ui.components.LoadingContent
import com.example.a0138_krona.ui.components.TimeField

@Composable
fun LifestyleFormScreen(
    id: Int?,
    onBackClick: () -> Unit,
    onSaved: () -> Unit,
    viewModel: LifestyleFormViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val loadError = uiState.loadError
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(id) {
        if (id != null) viewModel.load(id)
    }
    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onSaved()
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
                title = if (id == null) "Tambah Gaya Hidup" else "Ubah Gaya Hidup",
                onBackClick = onBackClick,
                image = R.drawable.img_shoe,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState, Modifier.imePadding()) },
    ) { innerPadding ->
        val modifier = Modifier
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)
        when {
            id == null || uiState.isDataLoaded -> Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            ) {
                KronaCard {
                    FormFields(uiState = uiState, viewModel = viewModel)
                }
                KronaButton(
                    text = "Simpan",
                    onClick = { viewModel.save(id) },
                    isLoading = uiState.isLoading,
                )
                TextButton(
                    onClick = onBackClick,
                    enabled = !uiState.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Batal")
                }
            }
            loadError != null -> ErrorContent(
                message = loadError,
                onRetry = { viewModel.load(id) },
                modifier = modifier,
            )
            else -> LoadingContent(modifier)
        }
    }
}

@Composable
private fun FormFields(uiState: LifestyleFormUiState, viewModel: LifestyleFormViewModel) {
    val enabled = !uiState.isLoading
    val errors = uiState.errors

    KronaTextField(
        value = uiState.judul,
        onValueChange = viewModel::onJudulChange,
        label = "Nama aktivitas",
        error = errors["judul"],
        enabled = enabled,
    )

    Text("Kategori", style = MaterialTheme.typography.titleMedium)
    CategoryChips(
        selected = uiState.kategori,
        onClick = viewModel::onKategoriChange,
        enabled = enabled,
    )
    errors["kategori"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }

    Text("Target dan progres (opsional)", style = MaterialTheme.typography.titleMedium)
    KronaTextField(
        value = uiState.target,
        onValueChange = viewModel::onTargetChange,
        label = "Target, contoh: 30 menit",
        error = errors["target"],
        enabled = enabled,
    )
    KronaTextField(
        value = uiState.nilai,
        onValueChange = viewModel::onNilaiChange,
        label = "Progres, contoh: 35 menit",
        error = errors["nilai"],
        enabled = enabled,
    )

    Text("Waktu pelaksanaan", style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        DateField(
            label = "Tanggal",
            value = uiState.tanggal,
            onValueChange = viewModel::onTanggalChange,
            modifier = Modifier.weight(1f),
            enabled = enabled,
            allowFuture = true, // aktivitas boleh berupa rencana
        )
        TimeField("Jam", uiState.jam, viewModel::onJamChange, Modifier.weight(1f), enabled)
    }
    errors["waktu"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
}
