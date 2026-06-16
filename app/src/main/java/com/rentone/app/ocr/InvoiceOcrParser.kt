package com.rentone.app.ocr

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await

data class OcrResult(val rawText: String, val amount: Double?, val description: String?)

object InvoiceOcrParser {

    private val amountRegex = Regex("""(\d{1,6}[.,]\d{2})""")

    suspend fun parse(context: Context, uri: Uri): OcrResult {
        val image = InputImage.fromFilePath(context, uri)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val result = recognizer.process(image).await()
        val text = result.text
        val amount = amountRegex.findAll(text)
            .map { it.groupValues[1].replace(',', '.').toDoubleOrNull() }
            .filterNotNull()
            .maxOrNull()
        val description = text.lines()
            .map { it.trim() }
            .firstOrNull { it.length in 4..80 && !amountRegex.containsMatchIn(it) }
        return OcrResult(rawText = text, amount = amount, description = description)
    }
}
