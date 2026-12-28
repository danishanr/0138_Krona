package com.example.a0138_krona.ui.lifestyle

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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0138_krona.R
import com.example.a0138_krona.data.remote.dto.LifestyleDto
import com.example.a0138_krona.ui.AppViewModelProvider
import com.example.a0138_krona.ui.components.EmptyContent
import com.example.a0138_krona.ui.components.ErrorContent
import com.example.a0138_krona.ui.components.HistoryCard
import com.example.a0138_krona.ui.components.KronaButton
import com.example.a0138_krona.ui.components.KronaList
import com.example.a0138_krona.ui.components.KronaTextField
import com.example.a0138_krona.ui.components.KronaTopBar
import com.example.a0138_krona.ui.components.LoadingContent
import com.example.a0138_krona.ui.components.SearchButton
import com.example.a0138_krona.util.formatDateTime

@Composable
fun LifestyleListScreen(
    onBackClick: () -> Unit,
    onAddClick: () -> Unit,
    onItemClick: (Int) -> Unit,
    successMessage: String?,
    onSuccessMessageShown: () -> Unit,
    viewModel: LifestyleListViewModel = viewModel(factory = AppViewModelProvider.Factory),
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
                title = "Gaya Hidup",
                onBackClick = onBackClick,
                image = R.drawable.img_shoe,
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
            item { LifestyleSearch(uiState = uiState, viewModel = viewModel) }
            when {
                uiState.items.isNotEmpty() -> history(
                    uiState = uiState,
                    onItemClick = onItemClick,
                    onLoadMore = viewModel::loadNextPage,
                )
                uiState.isLoading -> item { LoadingContent(Modifier.padding(24.dp)) }
                error != null -> item { ErrorContent(error, onRetry = viewModel::loadFirstPage) }
                uiState.activeFilter != null -> item { EmptyContent("Data tidak ditemukan") }
                else -> item { EmptyContent("Belum ada data gaya hidup.") }
            }
        }
    }
}

@Composable
private fun LifestyleSearch(uiState: LifestyleListUiState, viewModel: LifestyleListViewModel) {
    val focusManager = LocalFocusManager.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Cari berdasarkan nama atau kategori", style = MaterialTheme.typography.titleMedium)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            KronaTextField(
                value = uiState.input.name,
                onValueChange = viewModel::onNameChange,
                label = "Nama aktivitas",
                error = null,
                enabled = true,
                modifier = Modifier.weight(1f),
            )
            SearchButton(
                onClick = {
                    focusManager.clearFocus() // menutup keyboard agar hasil terlihat
                    viewModel.search()
                },
            )
        }
        if (uiState.inputError != null) {
            Text(uiState.inputError, color = MaterialTheme.colorScheme.error)
        }
        CategoryChips(selected = uiState.input.category, onClick = viewModel::onCategoryClick)
        if (uiState.activeFilter != null) {
            TextButton(onClick = viewModel::clearSearch, modifier = Modifier.fillMaxWidth()) {
                Text("Tampilkan semua data")
            }
        }
    }
}

// Bagian LazyColumn yang berisi riwayat, pesan gagal, dan tombol halaman berikutnya.
private fun LazyListScope.history(
    uiState: LifestyleListUiState,
    onItemClick: (Int) -> Unit,
    onLoadMore: () -> Unit,
) {
    item {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = if (uiState.activeFilter == null) "Riwayat gaya hidup" else "Hasil pencarian",
                style = MaterialTheme.typography.titleMedium,
            )
            Text("${uiState.total} data", style = MaterialTheme.typography.bodyMedium)
        }
    }
    items(uiState.items, key = { it.idGayaHidup }) { item ->
        LifestyleItem(item = item, onClick = { onItemClick(item.idGayaHidup) })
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
private fun LifestyleItem(item: LifestyleDto, onClick: () -> Unit) {
    HistoryCard(onClick = onClick) {
        Text(item.judul, style = MaterialTheme.typography.titleMedium)
        Text(
            text = item.kategori.label,
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = "Target: ${item.target ?: "-"}, progres: ${item.nilai ?: "-"}",
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = formatDateTime(item.waktu),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}