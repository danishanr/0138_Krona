package com.example.a0138_krona.ui.doctorvisit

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

@Composable
fun DoctorVisitFormScreen(
    id: Int?,
    onBackClick: () -> Unit,
    onSaved: () -> Unit,
    viewModel: DoctorVisitFormViewModel = viewModel(factory = AppViewModelProvider.Factory),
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
                title = if (id == null) "Tambah Kontrol Dokter" else "Ubah Kontrol Dokter",
                onBackClick = onBackClick,
                image = R.drawable.img_stethoscope,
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
private fun FormFields(uiState: DoctorVisitFormUiState, viewModel: DoctorVisitFormViewModel) {
    val enabled = !uiState.isLoading
    val errors = uiState.errors

    KronaTextField(
        value = uiState.namaDokter,
        onValueChange = viewModel::onNamaDokterChange,
        label = "Nama dokter",
        error = errors["nama_dokter"],
        enabled = enabled,
    )
    DateField(
        label = "Tanggal kontrol",
        value = uiState.tanggal,
        onValueChange = viewModel::onTanggalChange,
        enabled = enabled,
    )
    errors["tanggal"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }

    Text("Target tekanan darah (mmHg, opsional)", style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        KronaTextField(
            value = uiState.targetSistolik,
            onValueChange = viewModel::onTargetSistolikChange,
            label = "Sistolik",
            error = errors["target_sistolik"],
            enabled = enabled,
            modifier = Modifier.weight(1f),
            keyboardType = KeyboardType.Number,
        )
        KronaTextField(
            value = uiState.targetDiastolik,
            onValueChange = viewModel::onTargetDiastolikChange,
            label = "Diastolik",
            error = errors["target_diastolik"],
            enabled = enabled,
            modifier = Modifier.weight(1f),
            keyboardType = KeyboardType.Number,
        )
    }

    NoteField(
        value = uiState.catatan,
        onValueChange = viewModel::onCatatanChange,
        error = errors["catatan"],
        enabled = enabled,
    )
}