package com.rentone.app.pdf

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.rentone.app.domain.model.Payment
import com.rentone.app.domain.model.Property
import com.rentone.app.domain.model.Tenant
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReceiptPdfGenerator(private val context: Context) {

    fun generate(
        payment: Payment,
        property: Property?,
        tenant: Tenant?,
        landlordName: String,
        bankDetails: String
    ): File {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        val titlePaint = Paint().apply {
            textSize = 22f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply { textSize = 14f }
        val smallPaint = Paint().apply { textSize = 12f }

        var y = 60f
        canvas.drawText("QUITTANCE DE LOYER — OneRent", 50f, y, titlePaint)
        y += 40f
        canvas.drawText("Propriétaire : $landlordName", 50f, y, bodyPaint)
        y += 24f
        canvas.drawText("Bien : ${property?.name ?: "—"}", 50f, y, bodyPaint)
        y += 24f
        tenant?.let {
            canvas.drawText("Locataire : ${it.firstName} ${it.lastName}", 50f, y, bodyPaint)
            y += 24f
        }
        y += 16f
        val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date(payment.paidDate ?: payment.dueDate))
        canvas.drawText("Date de paiement : $dateStr", 50f, y, bodyPaint)
        y += 24f
        canvas.drawText("Montant : ${payment.amount} ${payment.currency}", 50f, y, bodyPaint)
        y += 40f
        canvas.drawText("Je soussigné(e) certifie avoir reçu la somme ci-dessus.", 50f, y, smallPaint)
        y += 40f
        if (bankDetails.isNotBlank()) {
            canvas.drawText("Coordonnées bancaires : $bankDetails", 50f, y, smallPaint)
        }
        document.finishPage(page)

        val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val file = File(dir, "quittance_${payment.id}.pdf")
        FileOutputStream(file).use { document.writeTo(it) }
        document.close()
        return file
    }
}
