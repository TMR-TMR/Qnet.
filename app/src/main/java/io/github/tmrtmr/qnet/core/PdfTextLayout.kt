package io.github.tmrtmr.qnet.core

/** Wraps PDF text by measured width, splitting long unbroken words on code-point boundaries. */
object PdfTextLayout {
    fun wrap(text: String, maxWidth: Float, measure: (String) -> Float): List<String> {
        require(maxWidth > 0f)
        if (text.isEmpty()) return listOf("")

        val result = mutableListOf<String>()
        var line = ""
        val words = text.replace('\t', ' ').split(Regex("\\s+")).filter(String::isNotEmpty)
        for (word in words) {
            var remaining = word
            if (line.isNotEmpty()) {
                val candidate = "$line $remaining"
                if (measure(candidate) <= maxWidth) {
                    line = candidate
                    continue
                }
                result += line
                line = ""
            }
            while (remaining.isNotEmpty()) {
                if (measure(remaining) <= maxWidth) {
                    line = remaining
                    break
                }
                val splitAt = largestFittingPrefix(remaining, maxWidth, measure)
                result += remaining.substring(0, splitAt)
                remaining = remaining.substring(splitAt)
            }
        }
        if (line.isNotEmpty()) result += line
        return result.ifEmpty { listOf("") }
    }

    private fun largestFittingPrefix(text: String, maxWidth: Float, measure: (String) -> Float): Int {
        val codePoints = text.codePointCount(0, text.length)
        var low = 1
        var high = codePoints
        var best = 0
        while (low <= high) {
            val middle = (low + high) ushr 1
            val end = text.offsetByCodePoints(0, middle)
            if (measure(text.substring(0, end)) <= maxWidth) {
                best = end
                low = middle + 1
            } else {
                high = middle - 1
            }
        }
        return if (best > 0) best else text.offsetByCodePoints(0, 1)
    }
}
