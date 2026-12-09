package io.github.tmrtmr.qnet.models

import com.geniex.sdk.bean.HubSource

/** Models are fetched only after the user starts a download in Settings. */
data class ModelPreset(
    val repository: String,
    val precision: String?,
    val hub: HubSource,
    val title: String,
    val detail: String,
    val chipsetRequired: Boolean = false,
    val displayName: String? = null,
)

val recommendedModels = listOf(
    ModelPreset(
        repository = "unsloth/Qwen3-0.6B-GGUF",
        precision = "Q4_0",
        hub = HubSource.HUGGINGFACE,
        title = "Qwen3 · 0.6B",
        detail = "Компактная модель для текста и кода · GGUF",
    ),
    ModelPreset(
        repository = "unsloth/Qwen3-VL-2B-Instruct-GGUF",
        precision = "Q4_0",
        hub = HubSource.HUGGINGFACE,
        title = "Qwen3-VL · 2B",
        detail = "Чат и понимание изображений · GGUF",
    ),
    ModelPreset(
        repository = "ai-hub-models/Qwen3-4B-Instruct-2507",
        precision = null,
        hub = HubSource.AUTO,
        title = "Qwen3 · 4B · AI Hub",
        detail = "Предкомпилированная сборка для Hexagon NPU; нужна совместимая модель чипа",
        chipsetRequired = true,
        displayName = "Qwen3-4B-Instruct-2507",
    ),
)
