package com.example.a0138_krona.ui.lifestyle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.a0138_krona.data.remote.dto.LifestyleCategory

// Dipakai di pencarian dan formulir. FlowRow memindahkan chip ke baris baru saat penuh.
@Composable
fun CategoryChips(
    selected: LifestyleCategory?,
    onClick: (LifestyleCategory) -> Unit,
    enabled: Boolean = true,
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LifestyleCategory.entries.forEach { category ->
            FilterChip(
                selected = category == selected,
                onClick = { onClick(category) },
                label = { Text(category.label) },
                enabled = enabled,
            )
        }
    }
}