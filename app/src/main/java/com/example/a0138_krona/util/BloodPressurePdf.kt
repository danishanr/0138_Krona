package com.example.a0138_krona.util

import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.StaticLayout
import android.text.TextPaint
import com.example.a0138_krona.data.remote.dto.BloodPressureDto
import java.io.OutputStream

// Ukuran A4 dalam satuan point (1 point = 1/72 inci).
private const val PAGE_WIDTH = 595
private const val PAGE_HEIGHT = 842
private const val MARGIN = 40f
private const val BOTTOM_LIMIT = PAGE_HEIGHT - 50f

// Posisi kiri setiap kolom tabel.
private const val TIME_X = MARGIN
private const val VALUE_X = 160f
private const val NOTE_X = 260f

class BloodPressurePdf(
    private val userName: String,
    private val period: String,
    private val items: List<BloodPressureDto>,
) {
    private val document = PdfDocument()
    private lateinit var page: PdfDocument.Page
    private var pageNumber = 0
    private var y = 0f // posisi tulis berikutnya, dihitung dari atas halaman

    private val titlePaint = TextPaint().apply { textSize = 18f; typeface = Typeface.DEFAULT_BOLD }
    private val boldPaint = TextPaint().apply { textSize = 10f; typeface = Typeface.DEFAULT_BOLD }
    private val textPaint = TextPaint().apply { textSize = 10f }
    private val linePaint = Paint().apply { strokeWidth = 0.5f }

    fun writeTo(output: OutputStream) {
        try {
            startPage()
            drawReportHeader()
            drawTableHeader()
            items.forEach { drawRow(it) }
            finishPage()
            document.writeTo(output)
        } finally {
            document.close()
        }
    }

    private fun startPage() {
        pageNumber++
        page = document.startPage(
            PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create(),
        )
        y = MARGIN
    }

    private fun finishPage() {
        page.canvas.drawText("Halaman $pageNumber", MARGIN, PAGE_HEIGHT - 25f, textPaint)
        document.finishPage(page)
    }

    private fun drawReportHeader() {
        drawText("Riwayat Tekanan Darah", MARGIN, titlePaint)
        y += 30f
        listOf("Nama: $userName", "Periode: $period", "Jumlah: ${items.size} pengukuran")
            .forEach { line -> y += drawText(line, MARGIN, textPaint) + 4f }
        y += 12f
    }

    private fun drawTableHeader() {
        drawText("Waktu", TIME_X, boldPaint)
        drawText("Hasil (mmHg)", VALUE_X, boldPaint)
        y += drawText("Catatan", NOTE_X, boldPaint) + 6f
        drawLine()
    }

    private fun drawRow(item: BloodPressureDto) {
        // Baris baru di dalam catatan diganti spasi agar tabel tetap ringkas.
        val note = item.catatan?.replace(Regex("\\s+"), " ") ?: "-"
        val rowHeight = createLayout(note, NOTE_X, textPaint).height + 12f

        // Pindah halaman jika baris ini tidak muat di sisa halaman.
        if (y + rowHeight > BOTTOM_LIMIT) {
            finishPage()
            startPage()
            drawTableHeader()
        }
        drawText(formatDateTime(item.waktu), TIME_X, textPaint)
        drawText("${item.sistolik}/${item.diastolik}", VALUE_X, textPaint)
        y += drawText(note, NOTE_X, textPaint) + 6f
        drawLine()
    }

    private fun drawLine() {
        page.canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
        y += 6f
    }

    // Menggambar teks di posisi y lalu mengembalikan tingginya.
    private fun drawText(text: String, x: Float, paint: TextPaint): Int {
        val layout = createLayout(text, x, paint)
        page.canvas.save()
        page.canvas.translate(x, y)
        layout.draw(page.canvas)
        page.canvas.restore()
        return layout.height
    }

    // StaticLayout memecah teks panjang menjadi beberapa baris sampai margin kanan.
    private fun createLayout(text: String, x: Float, paint: TextPaint): StaticLayout {
        val width = (PAGE_WIDTH - MARGIN - x).toInt()
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width).build()
    }
}