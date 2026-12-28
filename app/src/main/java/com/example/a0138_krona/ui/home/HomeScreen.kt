package com.example.a0138_krona.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0138_krona.R
import com.example.a0138_krona.ui.AppViewModelProvider
import com.example.a0138_krona.util.formatFullDate
import java.time.LocalDate

@Composable
fun HomeScreen(
    onBloodPressureClick: () -> Unit,
    onSymptomClick: () -> Unit,
    onDoctorVisitClick: () -> Unit,
    onMedicineClick: () -> Unit,
    onLifestyleClick: () -> Unit,
    onPdfReportClick: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val menus = listOf(
        ModuleMenu("Tekanan Darah", "Hasil ukur", R.drawable.img_heart, onBloodPressureClick),
        ModuleMenu("Gejala", "Keluhan harian", R.drawable.img_thermometer, onSymptomClick),
        ModuleMenu("Kontrol Dokter", "Riwayat kunjungan", R.drawable.img_stethoscope, onDoctorVisitClick),
        ModuleMenu("Obat", "Resep dokter", R.drawable.img_pill, onMedicineClick),
        ModuleMenu("Gaya Hidup", "Kebiasaan sehat", R.drawable.img_shoe, onLifestyleClick),
        ModuleMenu("Laporan PDF", "Rekap catatan", R.drawable.img_clipboard, onPdfReportClick),
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .systemBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
    ) {
        HomeHeader(
            nama = uiState.nama,
            isLoggingOut = uiState.isLoggingOut,
            onLogoutClick = viewModel::logout,
        )
        TodayDate()
        Text("Catatan kesehatan", style = MaterialTheme.typography.titleMedium)
        // Dua kartu per baris.
        menus.chunked(2).forEach { rowMenus ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                rowMenus.forEach { menu ->
                    ModuleCard(menu = menu, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(nama: String?, isLoggingOut: Boolean, onLogoutClick: () -> Unit) {
    // Sapaan hanya memakai kata pertama dari nama lengkap.
    val namaDepan = nama?.substringBefore(" ")

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (namaDepan == null) "Hai!" else "Hai, $namaDepan!",
                style = MaterialTheme.typography.headlineMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Yuk, catat kesehatanmu hari ini",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White)
        IconButton(
            onClick = onLogoutClick,
            enabled = !isLoggingOut,
            modifier = Modifier
                .size(48.dp)
                .background(Color.White.copy(alpha = 0.7f), CircleShape),
        ) {
            Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = "Keluar")
        }
    }
}

@Composable
private fun TodayDate() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.7f), CircleShape)
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Icon(Icons.Outlined.CalendarMonth, contentDescription = null)
        Text(formatFullDate(LocalDate.now()), style = MaterialTheme.typography.bodyMedium)
    }
}