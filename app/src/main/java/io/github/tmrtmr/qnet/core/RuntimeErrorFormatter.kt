package io.github.tmrtmr.qnet.core

/** Adds app-specific recovery guidance without discarding the native backend error. */
object RuntimeErrorFormatter {
    fun format(backendId: String, modelPath: String, causeMessage: String?): String {
        val cause = causeMessage?.takeIf(String::isNotBlank) ?: "неизвестная ошибка runtime"
        if (!backendId.equals("llama_cpp", ignoreCase = true)) return cause
        val modelName = modelPath.replace('\\', '/').substringAfterLast('/').ifBlank { "GGUF" }
        return "Не удалось запустить llama.cpp для модели $modelName. Причина: $cause. " +
            "Проверьте, что установлена сборка Qnet с GenieX llama.cpp runtime (Snapdragon или CPU-only), " +
            "а GGUF-модель совместима с устройством."
    }
}
