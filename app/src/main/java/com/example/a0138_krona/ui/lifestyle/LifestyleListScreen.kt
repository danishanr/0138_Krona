package com.example.a0138_krona.ui.lifestyle

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0138_krona.data.remote.dto.LifestyleDto
import com.example.a0138_krona.ui.AppViewModelProvider
import com.example.a0138_krona.ui.components.EmptyContent
import com.example.a0138_krona.ui.components.ErrorContent
import com.example.a0138_krona.ui.components.KronaButton
import com.example.a0138_krona.ui.components.KronaTextField
import com.example.a0138_krona.ui.components.KronaTopBar
import com.example.a0138_krona.ui.components.LoadingContent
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
        topBar = { KronaTopBar(title = "Gaya Hidup", onBackClick = onBackClick) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Outlined.Add, contentDescription = "Tambah gaya hidup")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        LazyColumn(
            // Ruang bawah ditambah agar data terakhir tidak tertutup tombol Tambah.
            contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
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
        KronaTextField(
            value = uiState.input.name,
            onValueChange = viewModel::onNameChange,
            label = "Nama aktivitas",
            error = uiState.inputError,
            enabled = true,
        )
        CategoryChips(selected = uiState.input.category, onClick = viewModel::onCategoryClick)
        KronaButton(
            text = "Cari",
            onClick = {
                focusManager.clearFocus() // menutup keyboard agar hasil terlihat
                viewModel.search()
            },
            isLoading = false,
        )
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
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(16.dp),
        ) {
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
}