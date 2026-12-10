package io.github.tmrtmr.qnet.core

/** Resolves the GenieX backend for model files whose manifest omits it. */
object RuntimeBackendSelector {
    private val supportedRuntimeIds = setOf("llama_cpp", "qairt")

    fun resolve(modelPath: String, declaredRuntimeId: String?): String? {
        val declared = declaredRuntimeId?.trim()?.lowercase()?.takeIf { it in supportedRuntimeIds }
        if (declared != null) return declared
        if (modelPath.substringAfterLast('/').endsWith(".gguf", ignoreCase = true)) return "llama_cpp"
        return null
    }
}
