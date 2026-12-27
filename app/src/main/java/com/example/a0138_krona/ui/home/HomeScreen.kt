package com.example.a0138_krona.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0138_krona.ui.AppViewModelProvider
import com.example.a0138_krona.ui.theme.BloodPressureColor
import com.example.a0138_krona.ui.theme.HeaderShape
import androidx.compose.material.icons.outlined.PictureAsPdf
import com.example.a0138_krona.ui.theme.ReportColor
import androidx.compose.material.icons.outlined.Sick
import com.example.a0138_krona.ui.theme.SymptomColor
import androidx.compose.material.icons.outlined.MedicalServices
import com.example.a0138_krona.ui.theme.DoctorVisitColor
import androidx.compose.material.icons.outlined.Medication
import com.example.a0138_krona.ui.theme.MedicineColor
import androidx.compose.material.icons.outlined.SelfImprovement
import com.example.a0138_krona.ui.theme.LifestyleColor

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
        ModuleMenu(
            title = "Tekanan Darah",
            icon = Icons.Outlined.MonitorHeart,
            color = BloodPressureColor,
            onClick = onBloodPressureClick,
        ),
        ModuleMenu(
            title = "Gejala",
            icon = Icons.Outlined.Sick,
            color = SymptomColor,
            onClick = onSymptomClick,
        ),
        ModuleMenu(
            title = "Kontrol Dokter",
            icon = Icons.Outlined.MedicalServices,
            color = DoctorVisitColor,
            onClick = onDoctorVisitClick,
        ),
        ModuleMenu(
            title = "Obat",
            icon = Icons.Outlined.Medication,
            color = MedicineColor,
            onClick = onMedicineClick,
        ),
        ModuleMenu(
            title = "Gaya Hidup",
            icon = Icons.Outlined.SelfImprovement,
            color = LifestyleColor,
            onClick = onLifestyleClick,
        ),
        ModuleMenu(
            title = "Laporan PDF",
            icon = Icons.Outlined.PictureAsPdf,
            color = ReportColor,
            onClick = onPdfReportClick,
        ),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding(),
    ) {
        HomeHeader(
            nama = uiState.nama,
            isLoggingOut = uiState.isLoggingOut,
            onLogoutClick = viewModel::logout,
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(20.dp),
        ) {
            Text("Catatan kesehatan", style = MaterialTheme.typography.titleMedium)
            // Dua kartu per baris. Kartu yang tersisa sendiri memakai lebar penuh.
            menus.chunked(2).forEach { rowMenus ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    rowMenus.forEach { menu ->
                        ModuleCard(menu = menu, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(nama: String?, isLoggingOut: Boolean, onLogoutClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary, HeaderShape)
            .statusBarsPadding()
            .padding(start = 20.dp, end = 8.dp, top = 24.dp, bottom = 24.dp),
    ) {
        Text(
            text = if (nama == null) "Halo" else "Halo, $nama",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onLogoutClick, enabled = !isLoggingOut) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Logout,
                contentDescription = "Keluar",
                tint = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}