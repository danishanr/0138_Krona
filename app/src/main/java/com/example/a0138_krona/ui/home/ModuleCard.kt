package com.example.a0138_krona.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

data class ModuleMenu(
    val title: String,
    val description: String,
    @param:DrawableRes val image: Int,
    val onClick: () -> Unit,
)

// Box menumpuk gambar di atas kartu. Kartu diberi jarak atas 24 dp,
// jadi gambarnya terlihat keluar dari tepi kartu.
@Composable
fun ModuleCard(menu: ModuleMenu, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Card(
            onClick = menu.onClick,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
        ) {
            Column(modifier = Modifier.padding(start = 16.dp, top = 64.dp, end = 4.dp, bottom = 16.dp)) {
                Text(menu.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = menu.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Image(
            painter = painterResource(menu.image),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 12.dp)
                .size(84.dp),
        )
    }
}