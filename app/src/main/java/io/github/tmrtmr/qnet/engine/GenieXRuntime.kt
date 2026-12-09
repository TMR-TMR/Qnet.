package io.github.tmrtmr.qnet.engine

import android.content.Context
import android.os.Build
import com.geniex.sdk.GenieXSdk
import com.geniex.sdk.LlmWrapper
import com.geniex.sdk.ModelManagerWrapper
import com.geniex.sdk.VlmWrapper
import com.geniex.sdk.bean.ChatMessage as RuntimeMessage
import com.geniex.sdk.bean.GenerationConfig
import com.geniex.sdk.bean.HubSource
import com.geniex.sdk.bean.LlmCreateInput
import com.geniex.sdk.bean.LlmStreamResult
import com.geniex.sdk.bean.ModelConfig
import com.geniex.sdk.bean.ModelPaths
import com.geniex.sdk.bean.ModelPullInput
import com.geniex.sdk.bean.VlmChatMessage
import com.geniex.sdk.bean.VlmContent
import com.geniex.sdk.bean.VlmCreateInput
import io.github.tmrtmr.qnet.core.ChatEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Thin adapter around Qualcomm GenieX; inference remains on-device. */
class GenieXRuntime(context: Context) {
    private val appContext = context.applicationContext
    private val modelMutex = Mutex()
    private var activeModel: String? = null
    private var activeComputeUnit: String? = null
    private var activePaths: ModelPaths? = null
    private var llm: LlmWrapper? = null
    private var vlm: VlmWrapper? = null

    fun supportsNativeRuntime(): Boolean = Build.SUPPORTED_ABIS.any { it == "arm64-v8a" }

    suspend fun initialize(): Result<Unit> = withContext(Dispatchers.IO) {
        if (!supportsNativeRuntime()) {
            return@withContext Result.failure(IllegalStateException("Для локального runtime нужен Android ARM64."))
        }
        runCatching<Unit> {
            var errorMessage: String? = null
            GenieXSdk.getInstance().init(appContext, object : GenieXSdk.InitCallback {
                override fun onSuccess() = Unit
                override fun onFailure(reason: String) {
                    errorMessage = reason
                }
            })
            errorMessage?.let { throw IllegalStateException(it) }
        }
    }

    suspend fun installedModels(): List<String> = ModelManagerWrapper.list()

    suspend fun pull(input: ModelPullInput, onProgress: () -> Unit) {
        ModelManagerWrapper.pullFlow(input).collect { event ->
            when (event) {
                is ModelManagerWrapper.PullEvent.Progress -> onProgress()
                is ModelManagerWrapper.PullEvent.Completed -> Unit
                is ModelManagerWrapper.PullEvent.Error -> error(event.message)
            }
        }
    }

    suspend fun generateText(
        modelName: String,
        computeUnit: String,
        systemPrompt: String,
        history: List<ChatEntry>,
        onToken: (String) -> Unit,
    ) {
        val wrapper = llmFor(modelName, computeUnit)
        val messages = buildList {
            add(RuntimeMessage("system", systemPrompt))
            history.forEach { entry ->
                if (entry.content.isNotBlank()) add(RuntimeMessage(entry.role.runtimeRole, entry.content))
            }
        }
        val templated = wrapper.applyChatTemplate(messages.toTypedArray(), null, false).getOrThrow()
        wrapper.generateStreamFlow(
            prompt = templated.formattedText,
            config = GenerationConfig(maxTokens = 1_024),
        ).collect { result ->
            when (result) {
                is LlmStreamResult.Token -> onToken(result.text)
                is LlmStreamResult.Completed -> Unit
                is LlmStreamResult.Error -> throw result.throwable
            }
        }
    }

    suspend fun generateVision(
        modelName: String,
        computeUnit: String,
        systemPrompt: String,
        history: List<ChatEntry>,
        imagePath: String,
        currentUserEntryId: String,
        onToken: (String) -> Unit,
    ) {
        val wrapper = vlmFor(modelName, computeUnit)
        val messages = buildList {
            add(VlmChatMessage("system", listOf(VlmContent("text", systemPrompt))))
            history.forEach { entry ->
                if (entry.content.isBlank()) return@forEach
                val contents = if (entry.id == currentUserEntryId) {
                    listOf(VlmContent("image", imagePath), VlmContent("text", entry.content))
                } else {
                    listOf(VlmContent("text", entry.content))
                }
                add(VlmChatMessage(entry.role.runtimeRole, contents))
            }
        }
        val templated = wrapper.applyChatTemplate(messages.toTypedArray(), null, false).getOrThrow()
        val config = wrapper.injectMediaPathsToConfig(
            messages.toTypedArray(),
            GenerationConfig(maxTokens = 1_024),
        )
        wrapper.generateStreamFlow(templated.formattedText, config).collect { result ->
            when (result) {
                is LlmStreamResult.Token -> onToken(result.text)
                is LlmStreamResult.Completed -> Unit
                is LlmStreamResult.Error -> throw result.throwable
            }
        }
    }

    suspend fun paths(modelName: String): ModelPaths? = ModelManagerWrapper.getPaths(modelName)

    suspend fun forgetModel(modelName: String): Int = ModelManagerWrapper.remove(modelName)

    fun close() {
        llm?.close()
        vlm?.close()
        llm = null
        vlm = null
        activeModel = null
        activeComputeUnit = null
        activePaths = null
    }

    private suspend fun llmFor(modelName: String, computeUnit: String): LlmWrapper = modelMutex.withLock {
        if (llm != null && activeModel == modelName && activeComputeUnit == computeUnit) return@withLock llm!!
        clearLoadedModel()
        val paths = ModelManagerWrapper.getPaths(modelName) ?: error("Модель не найдена в локальном хранилище")
        val unit = computeUnitFor(paths, computeUnit)
        val created = LlmWrapper.builder()
            .llmCreateInput(
                LlmCreateInput(
                    model_path = paths.model_path,
                    tokenizer_path = paths.tokenizer_path,
                    config = ModelConfig(),
                    runtime_id = paths.runtime_id,
                    compute_unit = unit,
                ),
            )
            .build()
            .getOrThrow()
        llm = created
        activeModel = modelName
        activeComputeUnit = computeUnit
        activePaths = paths
        created
    }

    private suspend fun vlmFor(modelName: String, computeUnit: String): VlmWrapper = modelMutex.withLock {
        if (vlm != null && activeModel == modelName && activeComputeUnit == computeUnit) return@withLock vlm!!
        clearLoadedModel()
        val paths = ModelManagerWrapper.getPaths(modelName) ?: error("Модель не найдена в локальном хранилище")
        require(!paths.mmproj_path.isNullOrBlank()) { "Эта модель не содержит vision-проекцию. Выберите VLM из библиотеки моделей." }
        val created = VlmWrapper.builder()
            .vlmCreateInput(
                VlmCreateInput(
                    model_path = paths.model_path,
                    mmproj_path = paths.mmproj_path,
                    config = ModelConfig(),
                    runtime_id = paths.runtime_id,
                    compute_unit = computeUnitFor(paths, computeUnit),
                ),
            )
            .build()
            .getOrThrow()
        vlm = created
        activeModel = modelName
        activeComputeUnit = computeUnit
        activePaths = paths
        created
    }

    private fun computeUnitFor(paths: ModelPaths, requested: String): String? {
        if (paths.runtime_id == "qairt") return null
        return requested.takeUnless { it == "auto" }
    }

    private fun clearLoadedModel() {
        llm?.close()
        vlm?.close()
        llm = null
        vlm = null
        activeModel = null
        activeComputeUnit = null
        activePaths = null
    }
}
