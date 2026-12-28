package com.example.a0138_krona.ui.doctorvisit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.FabPosition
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0138_krona.R
import com.example.a0138_krona.data.remote.dto.DoctorVisitDto
import com.example.a0138_krona.ui.AppViewModelProvider
import com.example.a0138_krona.ui.components.DateField
import com.example.a0138_krona.ui.components.EmptyContent
import com.example.a0138_krona.ui.components.ErrorContent
import com.example.a0138_krona.ui.components.HistoryCard
import com.example.a0138_krona.ui.components.KronaButton
import com.example.a0138_krona.ui.components.KronaList
import com.example.a0138_krona.ui.components.KronaTopBar
import com.example.a0138_krona.ui.components.LoadingContent
import com.example.a0138_krona.ui.components.SearchButton
import com.example.a0138_krona.util.formatDate
import com.example.a0138_krona.util.parseDate
import java.time.LocalDate

@Composable
fun DoctorVisitListScreen(
    onBackClick: () -> Unit,
    onAddClick: () -> Unit,
    onItemClick: (Int) -> Unit,
    successMessage: String?,
    onSuccessMessageShown: () -> Unit,
    viewModel: DoctorVisitListViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val error = uiState.error
    val snackbarHostState = remember { SnackbarHostState() }

    // Muat ulang setiap kali layar tampil agar perubahan data langsung terlihat.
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
                title = "Kontrol Dokter",
                onBackClick = onBackClick,
                image = R.drawable.img_stethoscope,
            )
        },
        floatingActionButton = {
            KronaButton(
                text = "Tambah",
                onClick = onAddClick,
                isLoading = false,
                modifier = Modifier.padding(horizontal = 20.dp),
                icon = Icons.Outlined.Add,
            )
        },
        floatingActionButtonPosition = FabPosition.Center,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        KronaList(innerPadding) {
            item {
                DateSearch(
                    uiState = uiState,
                    onStartDateChange = viewModel::onStartDateChange,
                    onEndDateChange = viewModel::onEndDateChange,
                    onSearch = viewModel::search,
                    onClear = viewModel::clearSearch,
                )
            }
            when {
                uiState.items.isNotEmpty() -> history(
                    uiState = uiState,
                    onItemClick = onItemClick,
                    onLoadMore = viewModel::loadNextPage,
                )
                uiState.isLoading -> item { LoadingContent(Modifier.padding(24.dp)) }
                error != null -> item { ErrorContent(error, onRetry = viewModel::loadFirstPage) }
                uiState.activeFilter != null -> item { EmptyContent("Data tidak ditemukan") }
                else -> item { EmptyContent("Belum ada data kontrol dokter.") }
            }
        }
    }
}

@Composable
private fun DateSearch(
    uiState: DoctorVisitListUiState,
    onStartDateChange: (LocalDate) -> Unit,
    onEndDateChange: (LocalDate) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Cari berdasarkan tanggal", style = MaterialTheme.typography.titleMedium)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            DateField("Dari", uiState.input.startDate, onStartDateChange, Modifier.weight(1f))
            DateField("Sampai", uiState.input.endDate, onEndDateChange, Modifier.weight(1f))
            SearchButton(onClick = onSearch)
        }
        if (uiState.inputError != null) {
            Text(uiState.inputError, color = MaterialTheme.colorScheme.error)
        }
        if (uiState.activeFilter != null) {
            TextButton(onClick = onClear, modifier = Modifier.fillMaxWidth()) {
                Text("Tampilkan semua data")
            }
        }
    }
}

// Bagian LazyColumn yang berisi riwayat, pesan gagal, dan tombol halaman berikutnya.
private fun LazyListScope.history(
    uiState: DoctorVisitListUiState,
    onItemClick: (Int) -> Unit,
    onLoadMore: () -> Unit,
) {
    item {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = if (uiState.activeFilter == null) "Riwayat kontrol" else "Hasil pencarian",
                style = MaterialTheme.typography.titleMedium,
            )
            Text("${uiState.total} data", style = MaterialTheme.typography.bodyMedium)
        }
    }
    items(uiState.items, key = { it.idKontrol }) { item ->
        DoctorVisitItem(item = item, onClick = { onItemClick(item.idKontrol) })
    }
    if (uiState.error != null) {
        item { Text(uiState.error, color = MaterialTheme.colorScheme.error) }
    }
    if (uiState.hasNextPage) {
        item {
            KronaButton("Muat lagi", onClick = onLoadMore, isLoading = uiState.isLoading)
        }
    }
}

@Composable
private fun DoctorVisitItem(item: DoctorVisitDto, onClick: () -> Unit) {
    HistoryCard(onClick = onClick) {
        Text(item.namaDokter, style = MaterialTheme.typography.titleMedium)
        Text(
            text = formatDate(parseDate(item.tanggal)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (!item.catatan.isNullOrBlank()) {
            Text(
                text = item.catatan,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}