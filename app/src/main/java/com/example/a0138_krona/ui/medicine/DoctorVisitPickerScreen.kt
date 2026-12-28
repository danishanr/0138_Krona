package com.example.a0138_krona.ui.medicine

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0138_krona.R
import com.example.a0138_krona.data.remote.dto.DoctorVisitDto
import com.example.a0138_krona.ui.AppViewModelProvider
import com.example.a0138_krona.ui.components.EmptyContent
import com.example.a0138_krona.ui.components.ErrorContent
import com.example.a0138_krona.ui.components.KronaButton
import com.example.a0138_krona.ui.components.KronaTopBar
import com.example.a0138_krona.ui.components.LoadingContent
import com.example.a0138_krona.ui.components.PageNavigation
import com.example.a0138_krona.ui.doctorvisit.DoctorVisitListViewModel
import com.example.a0138_krona.util.formatDate
import com.example.a0138_krona.util.parseDate
import kotlinx.coroutines.launch

// Langkah pertama menambah obat: memilih catatan kontrol dokter yang terkait.
@Composable
fun DoctorVisitPickerScreen(
    onBackClick: () -> Unit,
    onAddMedicineClick: (DoctorVisitDto) -> Unit,
    onAddVisitClick: () -> Unit,
    successMessage: String?,
    onSuccessMessageShown: () -> Unit,
    viewModel: DoctorVisitListViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val error = uiState.error
    val isEmpty = !uiState.isLoading && error == null && uiState.items.isEmpty()
    var selectedId by rememberSaveable { mutableStateOf<Int?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LifecycleResumeEffect(Unit) {
        viewModel.loadFirstPage()
        onPauseOrDispose { }
    }
    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            snackbarHostState.showSnackbar(successMessage)
            onSuccessMessageShown()
        }
    }

    Scaffold(
        topBar = {
            KronaTopBar(
                title = "Pilih Kontrol Dokter",
                onBackClick = onBackClick,
                image = R.drawable.img_stethoscope,
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(20.dp),
            ) {
                if (isEmpty) {
                    KronaButton("Tambah Kontrol Dokter", onAddVisitClick, isLoading = false)
                } else {
                    KronaButton(
                        text = "Tambah Obat",
                        onClick = {
                            val visit = uiState.items.find { it.idKontrol == selectedId }
                            if (visit != null) {
                                onAddMedicineClick(visit)
                            } else {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        "Pilih catatan kontrol dokter terlebih dahulu.",
                                    )
                                }
                            }
                        },
                        isLoading = false,
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (isEmpty) {
                item {
                    EmptyContent(
                        "Belum ada catatan kontrol dokter. " +
                                "Tambahkan catatan kontrol dokter terlebih dahulu.",
                    )
                }
            }
            items(uiState.items, key = { it.idKontrol }) { visit ->
                DoctorVisitOption(
                    visit = visit,
                    isSelected = visit.idKontrol == selectedId,
                    onClick = { selectedId = visit.idKontrol },
                )
            }
            when {
                uiState.items.isEmpty() && uiState.isLoading -> item { LoadingContent() }
                error != null -> item {
                    ErrorContent(error, onRetry = viewModel::loadFirstPage)
                }
                uiState.totalPages > 1 -> item {
                    PageNavigation(uiState.page, uiState.totalPages, viewModel::changePage)
                }
            }
        }
    }
}

@Composable
private fun DoctorVisitOption(visit: DoctorVisitDto, isSelected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme

    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, if (isSelected) colors.primary else colors.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(8.dp),
        ) {
            RadioButton(selected = isSelected, onClick = onClick)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(visit.namaDokter, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = formatDate(parseDate(visit.tanggal)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}