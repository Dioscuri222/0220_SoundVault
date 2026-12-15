package com.example.proj_soundvault.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.Environment
import android.os.ParcelFileDescriptor
import com.example.proj_soundvault.data.model.TransactionOffer
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ReceiptFile(
    val file: File,
    val fileName: String,
    val sizeBytes: Long,
    val lastModified: Long
)

class ReceiptFileManager(private val context: Context) {

    private fun receiptsDir(): File {
        val baseDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
        return File(baseDir, "SoundVaultReceipts").apply { if (!exists()) mkdirs() }
    }

    fun exportReceipt(offer: TransactionOffer): Result<ReceiptFile> {
        return try {
            val fileName = "SoundVault_Kwitansi_${offer.idOffer}.pdf"
            val outputFile = File(receiptsDir(), fileName)

            val pageWidth = 360
            val pageHeight = 520
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = document.startPage(pageInfo)

            drawReceiptContent(page.canvas, pageWidth.toFloat(), offer)
            document.finishPage(page)

            FileOutputStream(outputFile).use { out ->
                document.writeTo(out)
            }
            document.close()

            Result.success(
                ReceiptFile(
                    file = outputFile,
                    fileName = outputFile.name,
                    sizeBytes = outputFile.length(),
                    lastModified = outputFile.lastModified()
                )
            )
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menyimpan kwitansi PDF: ${e.localizedMessage ?: "error"}"))
        }
    }

    fun listReceipts(): List<ReceiptFile> {
        val files = receiptsDir().listFiles { f -> f.isFile && f.extension.equals("pdf", ignoreCase = true) }
            ?: return emptyList()
        return files
            .sortedByDescending { it.lastModified() }
            .map { f ->
                ReceiptFile(
                    file = f,
                    fileName = f.name,
                    sizeBytes = f.length(),
                    lastModified = f.lastModified()
                )
            }
    }

    fun renderPdfPreview(file: File): Bitmap? {
        if (!file.exists()) return null
        return try {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    if (renderer.pageCount <= 0) return null
                    renderer.openPage(0).use { page ->
                        val scale = 2
                        val bitmap = Bitmap.createBitmap(
                            page.width * scale,
                            page.height * scale,
                            Bitmap.Config.ARGB_8888
                        )
                        val canvas = Canvas(bitmap)
                        canvas.drawColor(Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmap
                    }
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun deleteReceipt(file: File): Boolean = file.exists() && file.delete()

    private fun drawReceiptContent(canvas: Canvas, width: Float, offer: TransactionOffer) {
        canvas.drawColor(Color.WHITE)

        val margin = 24f
        val rightEdge = width - margin
        var y = 38f

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F4C81")
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subCenterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 10f
            textAlign = Paint.Align.CENTER
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 10.5f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F4C81")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val totalLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val totalValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F4C81")
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1.2f
            style = Paint.Style.STROKE
            pathEffect = DashPathEffect(floatArrayOf(5f, 4f), 0f)
        }

        fun drawDivider() {
            y += 10f
            canvas.drawLine(margin, y, rightEdge, y, dashPaint)
            y += 18f
        }

        fun drawRow(label: String, value: String) {
            val safeValue = if (value.length > 28) value.take(27) + "…" else value
            canvas.drawText(label, margin, y, labelPaint)
            canvas.drawText(safeValue, rightEdge, y, valuePaint)
            y += 18f
        }

        val printedAt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

        // Header
        canvas.drawText("SoundVault", width / 2f, y, brandPaint)
        y += 16f
        canvas.drawText("Bursa Personal Audio & IEM", width / 2f, y, subCenterPaint)
        y += 14f
        canvas.drawText("Kwitansi Transaksi Digital", width / 2f, y, subCenterPaint)
        drawDivider()

        // Info Transaksi
        drawRow("No. Transaksi", "#SV-${offer.idOffer}")
        drawRow("Tanggal Cetak", printedAt)
        drawRow("Tipe Penawaran", offer.formattedOfferType())
        drawRow("Status", "COMPLETED")
        drawDivider()

        // Detail Produk
        canvas.drawText("DETAIL PRODUK", margin, y, sectionPaint)
        y += 18f
        drawRow("Produk", offer.itemName ?: "Produk #${offer.itemId}")
        drawRow("Merek", offer.brandName ?: "-")
        drawRow("Kategori", offer.category ?: "-")
        drawRow("Kondisi", offer.itemCondition?.uppercase() ?: "-")
        drawRow("Harga Listing", offer.formattedListingPrice())
        drawDivider()

        // Total Deal
        canvas.drawText("TOTAL DEAL", margin, y, totalLabelPaint)
        canvas.drawText(offer.formattedOfferedPrice(), rightEdge, y, totalValuePaint)
        y += 10f
        drawDivider()

        // Pihak Transaksi
        canvas.drawText("PIHAK TRANSAKSI", margin, y, sectionPaint)
        y += 18f
        drawRow("Penjual", offer.sellerName ?: "-")
        if (!offer.sellerPhone.isNullOrBlank()) {
            drawRow("Telp. Penjual", offer.sellerPhone)
        }
        drawRow("Pembeli", offer.buyerName ?: "-")
        if (!offer.buyerPhone.isNullOrBlank()) {
            drawRow("Telp. Pembeli", offer.buyerPhone)
        }
        drawDivider()

        // Footer
        y += 6f
        canvas.drawText("TERIMA KASIH TELAH BERTRANSAKSI", width / 2f, y, sectionPaint.apply {
            textAlign = Paint.Align.CENTER
        })
        y += 16f
        canvas.drawText("Kode Verifikasi: SV-${offer.idOffer}-${offer.itemId}", width / 2f, y, subCenterPaint)
    }
}
