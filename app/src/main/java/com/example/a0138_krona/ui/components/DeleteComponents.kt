package com.example.a0138_krona.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a0138_krona.ui.theme.ButtonShape

// Tombol Hapus yang selalu meminta konfirmasi sebelum menjalankan onDelete.
@Composable
fun DeleteButton(onDelete: () -> Unit, isLoading: Boolean) {
    var isDialogOpen by rememberSaveable { mutableStateOf(false) }

    OutlinedButton(
        onClick = { isDialogOpen = true },
        enabled = !isLoading,
        shape = ButtonShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.error,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
    ) {
        if (isLoading) {
            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
        } else {
            Text("Hapus")
        }
    }

    if (isDialogOpen) {
        DeleteDialog(
            onConfirm = {
                isDialogOpen = false
                onDelete()
            },
            onDismiss = { isDialogOpen = false },
        )
    }
}

@Composable
fun DeleteDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hapus data?") },
        text = { Text("Data yang dihapus tidak dapat dikembalikan.") },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
            ) {
                Text("Ya")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Tidak") }
        },
    )
}