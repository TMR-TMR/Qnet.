package io.github.tmrtmr.qnet.core

import java.util.Locale

object HuggingFaceModelSupport {
    const val MAX_DOWNLOAD_BYTES = 20L * 1024L * 1024L * 1024L
    private val quantizationPattern = Regex("(?i)(IQ[1-8]_[A-Z0-9_]+|Q[1-8]_(?:K(?:_[A-Z0-9]+)?|[0-9]+)(?:_[A-Z]+)?)")
    private val splitGgufPattern = Regex("(?i)-\\d{5}-of-\\d{5}\\.gguf$")

    fun quantization(fileName: String): String? = quantizationPattern.find(fileName)?.value?.uppercase(Locale.ROOT)

    /** A single shard is not a usable model by itself, so only offer complete GGUF files. */
    fun isStandaloneGguf(path: String): Boolean {
        val filename = path.substringAfterLast('/')
        return filename.endsWith(".gguf", ignoreCase = true) && !splitGgufPattern.containsMatchIn(filename)
    }

    fun compatibilityHint(cpuOnlyRuntime: Boolean): String = if (cpuOnlyRuntime) {
        "Совместимость: GGUF/llama.cpp · Snapdragon ARM64, CPU-only, без NPU; запуск зависит от доступной ОЗУ."
    } else {
        "Совместимость: GGUF/llama.cpp · Snapdragon ARM64 с требуемыми CPU extensions; NPU доступен только на поддерживаемых моделях."
    }

    fun isDownloadSizeSupported(bytes: Long): Boolean = bytes in 1L..MAX_DOWNLOAD_BYTES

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
