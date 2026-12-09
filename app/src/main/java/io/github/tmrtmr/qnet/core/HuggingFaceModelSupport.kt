package io.github.tmrtmr.qnet.core

import java.util.Locale

object HuggingFaceModelSupport {
    private val quantizationPattern = Regex("(?i)(IQ[1-8]_[A-Z0-9_]+|Q[1-8]_(?:K(?:_[A-Z0-9]+)?|[0-9]+)(?:_[A-Z]+)?)")

    fun quantization(fileName: String): String? = quantizationPattern.find(fileName)?.value?.uppercase(Locale.ROOT)

    fun formatBytes(bytes: Long): String {
        if (bytes < 1_000_000_000L) return String.format(Locale.ROOT, "%.0f MB", bytes / 1_000_000.0)
        return String.format(Locale.ROOT, "%.2f GB", bytes / 1_000_000_000.0)
    }

    /** A coarse file-size heuristic, never a measured tokens/sec claim. */
    fun speedHint(bytes: Long): String = when {
        bytes < 700_000_000L -> "Небольшой файл · обычно быстрее"
        bytes < 3_000_000_000L -> "Средний файл · скорость зависит от устройства"
        else -> "Крупный файл · обычно медленнее"
    }
}
