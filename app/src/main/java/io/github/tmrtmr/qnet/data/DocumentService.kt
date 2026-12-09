package io.github.tmrtmr.qnet.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.font.PDType0Font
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

    suspend fun writePdf(context: Context, uri: Uri, title: String, text: String) = withContext(Dispatchers.IO) {
        PDFBoxResourceLoader.init(context.applicationContext)
        val output = context.contentResolver.openOutputStream(uri) ?: error("Не удалось открыть место для сохранения PDF")
        val fontFile = java.io.File("/system/fonts/Roboto-Regular.ttf")
        require(fontFile.isFile) { "В системе не найден шрифт Roboto для создания PDF." }
        PDDocument().use { document ->
            val font = java.io.FileInputStream(fontFile).use { fontInput -> PDType0Font.load(document, fontInput) }
            val pageWidth = 612f
            val margin = 52f
            val fontSize = 11f
            val lineHeight = 15f
            val maxWidth = pageWidth - margin * 2
            val lines = buildList {
                addAll(wrapPdfLine(title.ifBlank { "Документ" }, font, fontSize, maxWidth))
                add("")
                text.replace("\r", "").split("\n").forEach { paragraph ->
                    addAll(wrapPdfLine(paragraph, font, fontSize, maxWidth))
                }
            }
            var page = PDPage()
            document.addPage(page)
            var stream = PDPageContentStream(document, page)
            var y = page.mediaBox.height - margin
            try {
                for (line in lines) {
                    if (y < margin + lineHeight) {
                        stream.close()
                        page = PDPage()
                        document.addPage(page)
                        stream = PDPageContentStream(document, page)
                        y = page.mediaBox.height - margin
                    }
                    stream.beginText()
                    stream.setFont(font, fontSize)
                    stream.newLineAtOffset(margin, y)
                    stream.showText(line)
                    stream.endText()
                    y -= lineHeight
                }
            } finally {
                stream.close()
            }
            output.use(document::save)
        }
    }

    private fun wrapPdfLine(text: String, font: PDType0Font, fontSize: Float, maxWidth: Float): List<String> {
        if (text.isEmpty()) return listOf("")
        val lines = mutableListOf<String>()
        var line = ""
        text.replace('\t', ' ').split(Regex("\\s+")).forEach { word ->
            val candidate = if (line.isEmpty()) word else "$line $word"
            val width = runCatching { font.getStringWidth(candidate) * fontSize / 1000f }.getOrDefault(maxWidth + 1f)
            if (line.isNotEmpty() && width > maxWidth) {
                lines += line
                line = word
            } else {
                line = candidate
            }
        }
        if (line.isNotEmpty()) lines += line
        return lines.ifEmpty { listOf("") }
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
