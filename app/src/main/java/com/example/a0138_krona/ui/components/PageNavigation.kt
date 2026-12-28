package com.example.a0138_krona.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

// Tombol pindah halaman. Sesuai SRS 5.1, satu halaman berisi maksimal 20 data.
@Composable
fun PageNavigation(page: Int, totalPages: Int, onPageChange: (Int) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        TextButton(onClick = { onPageChange(page - 1) }, enabled = page > 1) {
            Text("Sebelumnya")
        }
        Text("$page dari $totalPages", style = MaterialTheme.typography.bodyMedium)
        TextButton(onClick = { onPageChange(page + 1) }, enabled = page < totalPages) {
            Text("Berikutnya")
        }
    }
}