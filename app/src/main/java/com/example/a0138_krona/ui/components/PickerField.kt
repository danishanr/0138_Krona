package com.example.a0138_krona.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

// Field yang tidak bisa diketik. Menyentuhnya membuka dialog pilihan.
@Composable
fun PickerField(
    label: String,
    value: String,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium,
            colors = kronaFieldColors(),
            label = { Text(label) },
            // Ikon hanya tampil saat kosong, agar isi tidak terpotong di layar sempit.
            trailingIcon = if (value.isEmpty()) {
                { Icon(icon, contentDescription = null) }
            } else {
                null
            },
            modifier = Modifier.fillMaxWidth(),
        )
        // Lapisan transparan di atas field yang menerima sentuhan.
        Box(
            modifier = Modifier
                .matchParentSize()
                .semantics { contentDescription = "$label, buka pilihan" }
                .clickable(enabled = enabled, onClick = onClick),
        )
    }
}