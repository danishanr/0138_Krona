package com.example.a0138_krona.ui.report

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0138_krona.ui.AppViewModelProvider
import com.example.a0138_krona.ui.components.DateField
import com.example.a0138_krona.ui.components.EmptyContent
import com.example.a0138_krona.ui.components.ErrorContent
import com.example.a0138_krona.ui.components.KronaButton
import com.example.a0138_krona.ui.components.KronaTopBar
import com.example.a0138_krona.ui.components.LoadingContent
import com.example.a0138_krona.util.formatDateTime
import kotlinx.coroutines.launch
import java.io.File
import java.time.Instant

@Composable
fun PdfReportScreen(
    onBackClick: () -> Unit,
    viewModel: PdfReportViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val loadError = uiState.loadError
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.message) {
        uiState.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.onMessageShown()
        }
    }

    Scaffold(
        topBar = { KronaTopBar(title = "Laporan PDF", onBackClick = onBackClick) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        when {
            loadError != null ->
                ErrorContent(loadError, viewModel::load, Modifier.padding(innerPadding))
            uiState.user == null -> LoadingContent(Modifier.padding(innerPadding))
            else -> LazyColumn(
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                item { ExportForm(uiState = uiState, viewModel = viewModel) }
                item { Text("PDF tersimpan", style = MaterialTheme.typography.titleMedium) }
                if (uiState.files.isEmpty()) {
                    item { EmptyContent("Belum ada file PDF.") }
                }
                items(uiState.files, key = { it.name }) { file ->
                    PdfItem(
                        file = file,
                        onClick = {
                            if (!openPdf(context, file)) {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        "PDF tidak dapat dibuka. Pasang aplikasi pembaca PDF.",
                                    )
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ExportForm(uiState: PdfReportUiState, viewModel: PdfReportViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Riwayat tekanan darah", style = MaterialTheme.typography.titleMedium)
        Text(
            text = "Kosongkan tanggal untuk memakai semua data.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DateField("Dari", uiState.startDate, viewModel::onStartDateChange, Modifier.weight(1f))
            DateField("Sampai", uiState.endDate, viewModel::onEndDateChange, Modifier.weight(1f))
        }
        if (uiState.dateError != null) {
            Text(uiState.dateError, color = MaterialTheme.colorScheme.error)
        }
        KronaButton("Buat PDF", onClick = viewModel::export, isLoading = uiState.isExporting)
        if (uiState.startDate != null || uiState.endDate != null) {
            TextButton(onClick = viewModel::clearDates, modifier = Modifier.fillMaxWidth()) {
                Text("Kosongkan tanggal")
            }
        }
    }
}

@Composable
private fun PdfItem(file: File, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.PictureAsPdf,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Dibuat ${formatDateTime(Instant.ofEpochMilli(file.lastModified()).toString())}",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = file.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

// Membuka PDF dengan aplikasi pembaca di perangkat. Hasilnya false jika tidak ada.
private fun openPdf(context: Context, file: File): Boolean {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_VIEW)
        .setDataAndType(uri, "application/pdf")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    return try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}