package com.example.a0138_krona.ui.bloodpressure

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
import androidx.compose.ui.text.input.KeyboardType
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
import com.example.a0138_krona.ui.components.NoteField
import com.example.a0138_krona.ui.components.TimeField

@Composable
fun BloodPressureFormScreen(
    id: Int?,
    onBackClick: () -> Unit,
    onSaved: () -> Unit,
    viewModel: BloodPressureFormViewModel = viewModel(factory = AppViewModelProvider.Factory),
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
                title = if (id == null) "Tambah Tekanan Darah" else "Ubah Tekanan Darah",
                onBackClick = onBackClick,
                image = R.drawable.img_heart,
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
private fun FormFields(uiState: BloodPressureFormUiState, viewModel: BloodPressureFormViewModel) {
    val enabled = !uiState.isLoading
    val errors = uiState.errors

    Text("Hasil pengukuran (mmHg)", style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        KronaTextField(
            value = uiState.sistolik,
            onValueChange = viewModel::onSistolikChange,
            label = "Sistolik",
            error = errors["sistolik"],
            enabled = enabled,
            modifier = Modifier.weight(1f),
            keyboardType = KeyboardType.Number,
        )
        KronaTextField(
            value = uiState.diastolik,
            onValueChange = viewModel::onDiastolikChange,
            label = "Diastolik",
            error = errors["diastolik"],
            enabled = enabled,
            modifier = Modifier.weight(1f),
            keyboardType = KeyboardType.Number,
        )
    }

    uiState.readingReminder?.let {
        Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
    }

    Text("Waktu pengukuran", style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        DateField("Tanggal", uiState.tanggal, viewModel::onTanggalChange, Modifier.weight(1f), enabled)
        TimeField("Jam", uiState.jam, viewModel::onJamChange, Modifier.weight(1f), enabled)
    }
    errors["waktu"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }

    NoteField(
        value = uiState.catatan,
        onValueChange = viewModel::onCatatanChange,
        error = errors["catatan"],
        enabled = enabled,
    )
}
