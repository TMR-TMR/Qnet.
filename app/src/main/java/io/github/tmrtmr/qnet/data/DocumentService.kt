package io.github.tmrtmr.qnet.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets

class ImportedDocument(
    val name: String,
    val text: String,
    val wasPdf: Boolean,
)

object DocumentService {
    private const val MAX_FILE_BYTES = 40L * 1024L * 1024L
    private const val MAX_TEXT_CHARS = 400_000

    suspend fun read(context: Context, uri: Uri): ImportedDocument = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val name = displayName(context, uri)
        val lowerName = name.lowercase()
        require(lowerName.endsWith(".txt") || lowerName.endsWith(".md") || lowerName.endsWith(".markdown") ||
            lowerName.endsWith(".csv") || lowerName.endsWith(".json") || lowerName.endsWith(".xml") ||
            lowerName.endsWith(".pdf")
        ) { "Поддерживаются PDF, TXT, Markdown, CSV, JSON и XML." }

        val input = resolver.openInputStream(uri) ?: error("Не удалось открыть файл")
        if (lowerName.endsWith(".pdf")) {
            PDFBoxResourceLoader.init(context.applicationContext)
            val bytes = readBounded(input, MAX_FILE_BYTES)
            val text = PDDocument.load(bytes.inputStream()).use { PDFTextStripper().getText(it) }
            require(text.isNotBlank()) { "В PDF нет извлекаемого текста. Сканированные страницы пока не распознаются." }
            ImportedDocument(name = name, text = text.take(MAX_TEXT_CHARS), wasPdf = true)
        } else {
            val bytes = readBounded(input, MAX_FILE_BYTES)
            val text = bytes.toString(StandardCharsets.UTF_8)
            ImportedDocument(name = name, text = text.take(MAX_TEXT_CHARS), wasPdf = false)
        }
    }

    suspend fun write(context: Context, uri: Uri, text: String) = withContext(Dispatchers.IO) {
        val output = context.contentResolver.openOutputStream(uri)
            ?: error("Не удалось открыть место для сохранения")
        OutputStreamWriter(output, StandardCharsets.UTF_8).use { writer -> writer.write(text) }
    }

    fun displayName(context: Context, uri: Uri): String {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) cursor.getString(index)?.let { return it }
                }
            }
        return uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { null } ?: "document.md"
    }

    private fun readBounded(input: java.io.InputStream, limit: Long): ByteArray {
        BufferedInputStream(input).use { source ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            var total = 0L
            while (true) {
                val count = source.read(buffer)
                if (count < 0) break
                total += count
                require(total <= limit) { "Файл превышает лимит 40 МБ." }
                output.write(buffer, 0, count)
            }
            return output.toByteArray()
        }
    }
}
