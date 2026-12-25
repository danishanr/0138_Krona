package com.example.a0138_krona.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.a0138_krona.ui.theme.ModuleColor

data class ModuleMenu(
    val title: String,
    val icon: ImageVector,
    val color: ModuleColor,
    val onClick: () -> Unit,
)

@Composable
fun ModuleCard(menu: ModuleMenu, modifier: Modifier = Modifier) {
    Card(
        onClick = menu.onClick,
        colors = CardDefaults.cardColors(
            containerColor = menu.color.container,
            contentColor = menu.color.content,
        ),
        modifier = modifier,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            Icon(menu.icon, contentDescription = null, modifier = Modifier.size(32.dp))
            Text(menu.title, style = MaterialTheme.typography.titleMedium)
        }
    }
}