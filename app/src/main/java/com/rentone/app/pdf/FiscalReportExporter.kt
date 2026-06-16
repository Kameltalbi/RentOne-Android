package com.rentone.app.pdf

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.rentone.app.domain.model.Expense
import com.rentone.app.domain.model.Payment
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class FiscalExportResult(val csvFile: File, val pdfFile: File)

class FiscalReportExporter(private val context: Context) {

    fun export(
        payments: List<Payment>,
        expenses: List<Expense>,
        currency: String,
        year: Int
    ): FiscalExportResult {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val csv = File(dir, "rapport_fiscal_$year.csv")
        val pdf = File(dir, "rapport_fiscal_$year.pdf")

        val yearPayments = payments.filter {
            java.util.Calendar.getInstance().apply { timeInMillis = it.dueDate }.get(java.util.Calendar.YEAR) == year
        }
        val yearExpenses = expenses.filter {
            java.util.Calendar.getInstance().apply { timeInMillis = it.date }.get(java.util.Calendar.YEAR) == year
        }
        val totalRevenue = yearPayments.filter { it.status.name == "PAID" }.sumOf { it.amount }
        val totalExpenses = yearExpenses.sumOf { it.amount }

        csv.writeText(buildString {
            appendLine("Type,Description,Montant,Devise,Date")
            yearPayments.forEach { p ->
                val date = formatDate(p.dueDate)
                appendLine("Revenu,${p.description ?: "Loyer"},${p.amount},$currency,$date")
            }
            yearExpenses.forEach { e ->
                val date = formatDate(e.date)
                appendLine("Dépense,${e.description},-${e.amount},$currency,$date")
            }
            appendLine(",Total revenus,$totalRevenue,$currency,")
            appendLine(",Total dépenses,$totalExpenses,$currency,")
            appendLine(",Résultat net,${totalRevenue - totalExpenses},$currency,")
        })

        val document = PdfDocument()
        val page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
        val title = Paint().apply { textSize = 20f; isFakeBoldText = true }
        val body = Paint().apply { textSize = 14f }
        var y = 60f
        page.canvas.drawText("Rapport fiscal $year — OneRent", 50f, y, title)
        y += 36f
        page.canvas.drawText("Total revenus : $totalRevenue $currency", 50f, y, body)
        y += 24f
        page.canvas.drawText("Total dépenses : $totalExpenses $currency", 50f, y, body)
        y += 24f
        page.canvas.drawText("Résultat net : ${totalRevenue - totalExpenses} $currency", 50f, y, body)
        y += 36f
        page.canvas.drawText("Détail : voir fichier CSV joint", 50f, y, body)
        document.finishPage(page)
        FileOutputStream(pdf).use { document.writeTo(it) }
        document.close()

        return FiscalExportResult(csv, pdf)
    }

    private fun formatDate(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE).format(Date(millis))
}
