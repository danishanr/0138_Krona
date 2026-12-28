package com.example.a0138_krona.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Daftar yang bisa digulir, lengkap dengan garis penanda posisi di sisi kanan.
@Composable
fun KronaList(innerPadding: PaddingValues, content: LazyListScope.() -> Unit) {
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        // Ruang bawah ditambah agar data terakhir tidak tertutup tombol Tambah.
        contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .scrollbar(listState, MaterialTheme.colorScheme.outline),
        content = content,
    )
}

private fun Modifier.scrollbar(state: LazyListState, color: Color) = drawWithContent {
    drawContent()

    // Jika semua data sudah terlihat, garis tidak perlu ditampilkan.
    val canScroll = state.canScrollForward || state.canScrollBackward
    val totalItems = state.layoutInfo.totalItemsCount
    if (canScroll && totalItems > 0) {
        val barWidth = 4.dp.toPx()
        val barHeight = size.height * state.layoutInfo.visibleItemsInfo.size / totalItems
        val barTop = size.height * state.firstVisibleItemIndex / totalItems

        drawRoundRect(
            color = color,
            topLeft = Offset(size.width - barWidth - 4.dp.toPx(), barTop),
            size = Size(barWidth, barHeight),
            cornerRadius = CornerRadius(barWidth / 2),
        )
    }
}