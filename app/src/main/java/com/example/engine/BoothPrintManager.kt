package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import com.example.domain.model.PrintJobConfig
import com.example.domain.model.PrintPaperSize
import java.io.FileOutputStream
import kotlin.math.min
import kotlin.math.roundToInt

object BoothPrintManager {

    fun printCompositeBitmap(
        context: Context,
        jobName: String,
        bitmap: Bitmap,
        config: PrintJobConfig
    ): Result<Unit> {
        return try {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                ?: return Result.failure(IllegalStateException("PrintManager unavailable on this device."))

            val widthMm = if (config.paperSize == PrintPaperSize.CUSTOM) {
                config.customWidthMm.coerceIn(30f, 400f)
            } else {
                config.paperSize.widthMm
            }
            val heightMm = if (config.paperSize == PrintPaperSize.CUSTOM) {
                config.customHeightMm.coerceIn(30f, 600f)
            } else {
                config.paperSize.heightMm
            }

            // Convert mm to mils (1 inch = 25.4 mm = 1000 mils)
            val widthMils = ((widthMm / 25.4f) * 1000f).roundToInt()
            val heightMils = ((heightMm / 25.4f) * 1000f).roundToInt()

            val mediaSize = PrintAttributes.MediaSize(
                "PHOTOBOOTH_${config.paperSize.name}",
                config.paperSize.label,
                widthMils,
                heightMils
            )

            val attributes = PrintAttributes.Builder()
                .setMediaSize(mediaSize)
                .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                .setResolution(
                    PrintAttributes.Resolution(
                        "photobooth_${config.dpi}",
                        "${config.dpi} DPI",
                        config.dpi,
                        config.dpi
                    )
                )
                .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                .build()

            val adapter = BoothPrintDocumentAdapter(
                jobName = jobName,
                bitmap = bitmap,
                widthMm = widthMm,
                heightMm = heightMm,
                config = config
            )
            printManager.print(jobName, adapter, attributes)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private class BoothPrintDocumentAdapter(
        private val jobName: String,
        private val bitmap: Bitmap,
        private val widthMm: Float,
        private val heightMm: Float,
        private val config: PrintJobConfig
    ) : PrintDocumentAdapter() {

        // PDF points are 72 per inch (1 inch = 25.4 mm)
        private val pageWidthPts: Int = ((widthMm / 25.4f) * 72f).roundToInt().coerceAtLeast(100)
        private val pageHeightPts: Int = ((heightMm / 25.4f) * 72f).roundToInt().coerceAtLeast(100)

        override fun onLayout(
            oldAttributes: PrintAttributes?,
            newAttributes: PrintAttributes?,
            cancellationSignal: CancellationSignal?,
            callback: LayoutResultCallback,
            extras: Bundle?
        ) {
            if (cancellationSignal?.isCanceled == true) {
                callback.onLayoutCancelled()
                return
            }
            val info = PrintDocumentInfo.Builder("$jobName.pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_PHOTO)
                .setPageCount(config.copies.coerceIn(1, 20))
                .build()
            callback.onLayoutFinished(info, true)
        }

        override fun onWrite(
            pages: Array<out PageRange>,
            destination: ParcelFileDescriptor,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback
        ) {
            val pdfDoc = PdfDocument()
            try {
                val totalCopies = config.copies.coerceIn(1, 20)
                val marginPts = (config.marginMm.coerceIn(0f, 30f) / 25.4f) * 72f
                val availW = (pageWidthPts - marginPts * 2f).coerceAtLeast(36f)
                val availH = (pageHeightPts - marginPts * 2f).coerceAtLeast(36f)
                val scale = min(availW / bitmap.width.toFloat(), availH / bitmap.height.toFloat())
                val drawW = bitmap.width * scale
                val drawH = bitmap.height * scale
                val left = marginPts + (availW - drawW) / 2f
                val top = marginPts + (availH - drawH) / 2f
                val destRect = RectF(left, top, left + drawW, top + drawH)
                val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                val markPaint = Paint().apply {
                    color = Color.LTGRAY
                    strokeWidth = 0.75f
                }

                for (copyIdx in 0 until totalCopies) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onWriteCancelled()
                        return
                    }
                    val pageInfo = PdfDocument.PageInfo.Builder(pageWidthPts, pageHeightPts, copyIdx + 1).create()
                    val page = pdfDoc.startPage(pageInfo)
                    val canvas: Canvas = page.canvas
                    canvas.drawColor(Color.WHITE)
                    canvas.drawBitmap(bitmap, null, destRect, imgPaint)
                    if (config.autoCutMark && marginPts >= 4f) {
                        val m = 8f
                        canvas.drawLine(destRect.left, destRect.top - m, destRect.left, destRect.top - 1f, markPaint)
                        canvas.drawLine(destRect.left - m, destRect.top, destRect.left - 1f, destRect.top, markPaint)
                        canvas.drawLine(destRect.right, destRect.top - m, destRect.right, destRect.top - 1f, markPaint)
                        canvas.drawLine(destRect.right + 1f, destRect.top, destRect.right + m, destRect.top, markPaint)
                    }
                    pdfDoc.finishPage(page)
                }

                FileOutputStream(destination.fileDescriptor).use { out ->
                    pdfDoc.writeTo(out)
                }
                callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (e: Exception) {
                callback.onWriteFailed(e.message)
            } finally {
                pdfDoc.close()
            }
        }
    }
}
