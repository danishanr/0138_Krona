package com.example.a0138_krona.ui.medicine

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0138_krona.R
import com.example.a0138_krona.data.remote.dto.MedicineDto
import com.example.a0138_krona.ui.AppViewModelProvider
import com.example.a0138_krona.ui.components.DeleteDialog
import com.example.a0138_krona.ui.components.EmptyContent
import com.example.a0138_krona.ui.components.ErrorContent
import com.example.a0138_krona.ui.components.HistoryCard
import com.example.a0138_krona.ui.components.KronaButton
import com.example.a0138_krona.ui.components.KronaList
import com.example.a0138_krona.ui.components.KronaTextField
import com.example.a0138_krona.ui.components.KronaTopBar
import com.example.a0138_krona.ui.components.LoadingContent
import com.example.a0138_krona.ui.components.SearchButton
import com.example.a0138_krona.util.formatDate
import com.example.a0138_krona.util.parseDate

@Composable
fun MedicineListScreen(
    onBackClick: () -> Unit,
    onAddClick: () -> Unit,
    onItemClick: (Int) -> Unit,
    successMessage: String?,
    onSuccessMessageShown: () -> Unit,
    viewModel: MedicineListViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val error = uiState.error
    val snackbarHostState = remember { SnackbarHostState() }
    var idToDelete by rememberSaveable { mutableStateOf<Int?>(null) }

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
    LaunchedEffect(uiState.message) {
        uiState.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.onMessageShown()
        }
    }

    // Pop-up konfirmasi muncul langsung dari daftar, sesuai Activity Diagram.
    idToDelete?.let { id ->
        DeleteDialog(
            onConfirm = {
                idToDelete = null
                viewModel.delete(id)
            },
            onDismiss = { idToDelete = null },
        )
    }

    Scaffold(
        topBar = {
            KronaTopBar(
                title = "Obat",
                onBackClick = onBackClick,
                image = R.drawable.img_pill,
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
            item { NameSearch(uiState = uiState, viewModel = viewModel) }
            when {
                uiState.items.isNotEmpty() -> history(
                    uiState = uiState,
                    onItemClick = onItemClick,
                    onDeleteClick = { idToDelete = it },
                    onLoadMore = viewModel::loadNextPage,
                )
                uiState.isLoading -> item { LoadingContent(Modifier.padding(24.dp)) }
                error != null -> item { ErrorContent(error, onRetry = viewModel::loadFirstPage) }
                uiState.activeSearch != null -> item { EmptyContent("Data obat tidak ditemukan") }
                else -> item { EmptyContent("Belum ada data obat") }
            }
        }
    }
}

@Composable
private fun NameSearch(uiState: MedicineListUiState, viewModel: MedicineListViewModel) {
    val focusManager = LocalFocusManager.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Cari berdasarkan nama", style = MaterialTheme.typography.titleMedium)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            KronaTextField(
                value = uiState.input,
                onValueChange = viewModel::onInputChange,
                label = "Nama obat",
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
        if (uiState.activeSearch != null) {
            TextButton(onClick = viewModel::clearSearch, modifier = Modifier.fillMaxWidth()) {
                Text("Tampilkan semua data")
            }
        }
    }
}

// Bagian LazyColumn yang berisi riwayat, pesan gagal, dan tombol halaman berikutnya.
private fun LazyListScope.history(
    uiState: MedicineListUiState,
    onItemClick: (Int) -> Unit,
    onDeleteClick: (Int) -> Unit,
    onLoadMore: () -> Unit,
) {
    item {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = if (uiState.activeSearch == null) "Riwayat obat" else "Hasil pencarian",
                style = MaterialTheme.typography.titleMedium,
            )
            Text("${uiState.total} data", style = MaterialTheme.typography.bodyMedium)
        }
    }
    items(uiState.items, key = { it.idObat }) { item ->
        MedicineItem(
            item = item,
            isDeleting = uiState.isDeleting,
            onClick = { onItemClick(item.idObat) },
            onDeleteClick = { onDeleteClick(item.idObat) },
        )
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
private fun MedicineItem(
    item: MedicineDto,
    isDeleting: Boolean,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    HistoryCard(
        onClick = onClick,
        trailing = {
            IconButton(onClick = onDeleteClick, enabled = !isDeleting) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Hapus ${item.namaObat}",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        },
    ) {
        Text(item.namaObat, style = MaterialTheme.typography.titleMedium)
        StatusTag(item.status.label)
        Text(
            text = "${item.dosis}, ${item.frekuensi}",
            style = MaterialTheme.typography.bodyMedium,
        )
        item.kontrolDokter?.let { visit ->
            Text(
                text = "${visit.namaDokter}, ${formatDate(parseDate(visit.tanggal))}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StatusTag(status: String) {
    Text(
        text = status,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    )
}