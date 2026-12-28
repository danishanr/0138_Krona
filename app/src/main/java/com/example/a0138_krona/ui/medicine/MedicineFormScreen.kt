package com.example.a0138_krona.ui.medicine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.example.a0138_krona.ui.components.DetailRow
import com.example.a0138_krona.ui.components.KronaButton
import com.example.a0138_krona.ui.components.KronaCard
import com.example.a0138_krona.ui.components.KronaTopBar

@Composable
fun MedicineFormScreen(
    idKontrol: Int,
    kontrolDokter: String,
    onBackClick: () -> Unit,
    onCreated: () -> Unit,
    viewModel: MedicineFormViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.isCreated) {
        if (uiState.isCreated) onCreated()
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
                title = "Tambah Obat",
                onBackClick = onBackClick,
                image = R.drawable.img_pill,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState, Modifier.imePadding()) },
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
        ) {
            KronaCard {
                DetailRow("Kontrol dokter", kontrolDokter)
                MedicineFormFields(uiState = uiState, viewModel = viewModel)
            }
            KronaButton(
                text = "Simpan",
                onClick = { viewModel.create(idKontrol) },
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
    }
}