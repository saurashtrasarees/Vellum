package com.saurashtrasarees.vellum.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.saurashtrasarees.vellum.model.CartItem
import com.saurashtrasarees.vellum.model.CustomerProfile
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfOrderGenerator {

    fun generateAndSharePdf(
        context: Context,
        orderId: String,
        items: List<CartItem>,
        customer: CustomerProfile
    ) {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val bgPaint = Paint().apply { color = Color.parseColor("#FFFDF9") }
        canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

        // Header Maroon Banner
        val headerPaint = Paint().apply { color = Color.parseColor("#8B1D40") }
        canvas.drawRect(0f, 0f, 595f, 96f, headerPaint)

        val goldStripe = Paint().apply { color = Color.parseColor("#D4AF37") }
        canvas.drawRect(0f, 96f, 595f, 102f, goldStripe)

        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 22f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText("SAURASHTRA SAREES", 32f, 44f, titlePaint)

        val subPaint = Paint().apply {
            color = Color.parseColor("#FDE68A")
            textSize = 11f
            isAntiAlias = true
        }
        canvas.drawText("Surat Direct Mill Order Slip • Pure Rate (0% GST)", 32f, 66f, subPaint)

        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        canvas.drawText("Order: $orderId   |   $dateStr", 32f, 84f, subPaint)

        // Customer Block
        val boxPaint = Paint().apply { color = Color.parseColor("#FBF0F3") }
        canvas.drawRoundRect(32f, 118f, 563f, 186f, 12f, 12f, boxPaint)

        val labelPaint = Paint().apply {
            color = Color.parseColor("#8B1D40")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#1C1917")
            textSize = 11.5f
            isAntiAlias = true
        }

        val custName = customer.name.ifBlank { "Valued Buyer" }
        val custPhone = customer.phone.ifBlank { "Not Provided" }
        val custCity = customer.city.ifBlank { "Surat" }
        canvas.drawText("BUYER DETAILS", 46f, 138f, labelPaint)
        canvas.drawText("Name: $custName    •    Phone: $custPhone", 46f, 156f, bodyPaint)
        canvas.drawText("City / Address: $custCity ${customer.address}", 46f, 174f, bodyPaint)

        // Table Header
        var y = 212f
        val tblHdrPaint = Paint().apply { color = Color.parseColor("#1C1917") }
        canvas.drawRect(32f, y - 16f, 563f, y + 8f, tblHdrPaint)

        val thText = Paint().apply {
            color = Color.WHITE
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText("#", 40f, y, thText)
        canvas.drawText("SAREE & SKU", 65f, y, thText)
        canvas.drawText("COLOR", 280f, y, thText)
        canvas.drawText("QTY", 390f, y, thText)
        canvas.drawText("RATE", 440f, y, thText)
        canvas.drawText("TOTAL", 505f, y, thText)

        y += 24f
        var grandQty = 0
        var grandTotal = 0
        val linePaint = Paint().apply { color = Color.parseColor("#E7E5E4"); strokeWidth = 1f }

        items.take(20).forEachIndexed { idx, item ->
            val sub = item.rate * item.qty
            grandQty += item.qty
            grandTotal += sub

            canvas.drawText("${idx + 1}", 40f, y, bodyPaint)
            canvas.drawText("${item.catalogName.take(24)} (${item.designCode})", 65f, y, bodyPaint)
            canvas.drawText(item.color.take(15), 280f, y, bodyPaint)
            canvas.drawText("${item.qty}", 394f, y, bodyPaint)
            canvas.drawText("₹${item.rate}", 440f, y, bodyPaint)
            canvas.drawText("₹$sub", 505f, y, labelPaint)
            canvas.drawLine(32f, y + 8f, 563f, y + 8f, linePaint)
            y += 24f
        }

        // Totals Bar
        y += 12f
        val totalBoxPaint = Paint().apply { color = Color.parseColor("#FFFBEB") }
        canvas.drawRoundRect(32f, y, 563f, y + 52f, 12f, 12f, totalBoxPaint)

        val grandPaint = Paint().apply {
            color = Color.parseColor("#8B1D40")
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText("Total Sarees: $grandQty", 48f, y + 32f, bodyPaint)
        canvas.drawText("Grand Total (0% GST): ₹$grandTotal", 300f, y + 32f, grandPaint)

        // Footer
        val footPaint = Paint().apply {
            color = Color.parseColor("#78716C")
            textSize = 10f
            isAntiAlias = true
        }
        canvas.drawText("Saurashtra Sarees • A-1001, Rajhans Fabrizo, Magob, Surat • +91 98794 71039", 32f, 805f, footPaint)
        canvas.drawText("Architecture by Shakti Develops", 410f, 805f, footPaint)

        pdf.finishPage(page)

        val file = File(context.cacheDir, "Saurashtra_Sarees_${orderId}.pdf")
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Order $orderId • $grandQty Sarees • Total ₹$grandTotal")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Send Order PDF via WhatsApp"))
    }
}
