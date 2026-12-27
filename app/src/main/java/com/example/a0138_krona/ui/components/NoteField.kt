package com.example.a0138_krona.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

const val NOTE_MAX_LENGTH = 2000

@Composable
fun NoteField(
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    enabled: Boolean,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text("Catatan (opsional)") },
        isError = error != null,
        supportingText = { Text(error ?: "${value.length}/$NOTE_MAX_LENGTH") },
        enabled = enabled,
        minLines = 3,
        maxLines = 6,
        modifier = Modifier.fillMaxWidth(),
    )
}