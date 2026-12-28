package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.SurahInfo
import com.example.data.WordCategory
import java.io.FileOutputStream

object SurahPdfPrinter {
    private const val PAGE_WIDTH_PT = 595 // A4 width in PostScript points (72 dpi)
    private const val PAGE_HEIGHT_PT = 842 // A4 height in PostScript points
    private const val MARGIN_PT = 36f

    fun printSurah(context: Context, surah: SurahInfo): Boolean {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return false
        val jobName = context.getString(R.string.pdf_job_name, surah.number, surah.name)
        val arabicTypeface = ResourcesCompat.getFont(context, R.font.amiri) ?: Typeface.SERIF
        val latinTypeface = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) ?: Typeface.SANS_SERIF

        val adapter = object : PrintDocumentAdapter() {
            private var pdfBytes: ByteArray? = null

            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?,
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val doc = buildPdf(context, surah, arabicTypeface, latinTypeface)
                val out = java.io.ByteArrayOutputStream()
                doc.writeTo(out)
                val pageCount = doc.pages.size
                doc.close()
                pdfBytes = out.toByteArray()

                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(pageCount)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback,
            ) {
                val bytes = pdfBytes
                if (bytes == null || cancellationSignal?.isCanceled == true) {
                    callback.onWriteCancelled()
                    return
                }
                try {
                    FileOutputStream(destination.fileDescriptor).use { it.write(bytes) }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                }
            }
        }

        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
            .build()
        printManager.print(jobName, adapter, attrs)
        return true
    }

    private fun buildPdf(
        context: Context,
        surah: SurahInfo,
        arabicTypeface: Typeface,
        latinTypeface: Typeface,
    ): PdfDocument {
        val doc = PdfDocument()
        val contentWidth = PAGE_WIDTH_PT - MARGIN_PT * 2

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(latinTypeface, Typeface.BOLD)
            textSize = 18f
            color = Color.rgb(15, 92, 83)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = latinTypeface
            textSize = 10f
            color = Color.rgb(82, 96, 94)
        }
        val arabicHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = arabicTypeface
            textSize = 22f
            color = Color.rgb(15, 92, 83)
            textAlign = Paint.Align.RIGHT
        }
        val arabicWordPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = arabicTypeface
            textSize = 17f
            color = Color.rgb(16, 25, 24)
            textAlign = Paint.Align.CENTER
        }
        val pillTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(latinTypeface, Typeface.BOLD)
            textSize = 8.5f
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = latinTypeface
            textSize = 7f
            color = Color.rgb(82, 96, 94)
            textAlign = Paint.Align.CENTER
        }
        val mealTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = latinTypeface
            textSize = 9.5f
            color = Color.rgb(16, 25, 24)
        }
        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
            color = Color.rgb(224, 221, 210)
        }
        val boxBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.rgb(250, 249, 246)
        }
        val pillFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH_PT, PAGE_HEIGHT_PT, pageNum).create())
        var canvas = page.canvas
        var y = MARGIN_PT

        fun drawHeader(c: Canvas) {
            c.drawText("${surah.number}. ${surah.name} Suresi", MARGIN_PT, y + 18f, titlePaint)
            c.drawText(surah.arabicName, PAGE_WIDTH_PT - MARGIN_PT, y + 20f, arabicHeaderPaint)
            c.drawText(
                context.getString(R.string.juz_ayah_meta, surah.juz, surah.totalAyahs, surah.revelationPlace),
                MARGIN_PT,
                y + 33f,
                subtitlePaint,
            )
            y += 46f
        }

        drawHeader(canvas)

        val gap = 6f
        val boxW = 98f
        val boxH = 62f
        val perRow = (contentWidth / (boxW + gap)).toInt().coerceAtLeast(1)

        surah.ayahs.forEach { ayah ->
            val rows = (ayah.words.size + perRow - 1) / perRow
            val mealLayout = StaticLayout.Builder
                .obtain("Meal: ${ayah.translation}", 0, "Meal: ${ayah.translation}".length, mealTextPaint, (contentWidth - 20f).toInt())
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .build()
            val cardHeight = 24f + rows * (boxH + gap) + mealLayout.height + 16f

            if (y + cardHeight > PAGE_HEIGHT_PT - MARGIN_PT) {
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH_PT, PAGE_HEIGHT_PT, pageNum).create())
                canvas = page.canvas
                y = MARGIN_PT
                drawHeader(canvas)
            }

            val cardRect = RectF(MARGIN_PT, y, PAGE_WIDTH_PT - MARGIN_PT, y + cardHeight)
            canvas.drawRoundRect(cardRect, 10f, 10f, cardBorderPaint)
            canvas.drawText(
                "Ayet ${surah.number}:${ayah.number}  (${ayah.words.size} kelime)",
                MARGIN_PT + 10f,
                y + 15f,
                subtitlePaint,
            )

            var curY = y + 24f
            ayah.words.chunked(perRow).forEach { rowWords ->
                // Right-to-left Arabic reading order on A4 sheet
                var xRight = PAGE_WIDTH_PT - MARGIN_PT - 10f
                rowWords.forEach { word ->
                    val left = xRight - boxW
                    val rect = RectF(left, curY, xRight, curY + boxH)
                    canvas.drawRoundRect(rect, 6f, 6f, boxBgPaint)
                    canvas.drawRoundRect(rect, 6f, 6f, cardBorderPaint)
                    canvas.drawText(word.arabic, left + boxW / 2f, curY + 23f, arabicWordPaint)

                    pillFillPaint.color = categoryColorInt(word.category)
                    val pillRect = RectF(left + 6f, curY + 29f, xRight - 6f, curY + 44f)
                    canvas.drawRoundRect(pillRect, 4f, 4f, pillFillPaint)
                    val truncatedTr = if (word.turkish.length > 18) word.turkish.take(16) + "…" else word.turkish
                    canvas.drawText(truncatedTr, left + boxW / 2f, curY + 39.5f, pillTextPaint)

                    val meta = "Kök: ${word.root}"
                    canvas.drawText(meta, left + boxW / 2f, curY + 56f, metaPaint)
                    xRight -= (boxW + gap)
                }
                curY += boxH + gap
            }

            canvas.save()
            canvas.translate(MARGIN_PT + 10f, curY + 4f)
            mealLayout.draw(canvas)
            canvas.restore()

            y += cardHeight + 10f
        }

        doc.finishPage(page)
        return doc
    }

    private fun categoryColorInt(cat: WordCategory): Int = when (cat) {
        WordCategory.ISIM -> Color.rgb(5, 150, 105)
        WordCategory.FIIL -> Color.rgb(217, 119, 6)
        WordCategory.SIFAT -> Color.rgb(124, 58, 237)
        WordCategory.EDAT -> Color.rgb(8, 145, 178)
    }
}
