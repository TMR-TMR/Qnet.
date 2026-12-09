package io.github.tmrtmr.qnet.core

/** Capabilities that Qnet may invoke from the single chat surface. */
enum class ChatCapability {
    LOCAL_TEXT,
    DOCUMENT_CONTEXT,
    WEB_SEARCH,
    IMAGE_UNDERSTANDING,
    IMAGE_GENERATION,
    AUDIO_GENERATION,
    VIDEO_GENERATION,
}

data class RouteContext(
    val userText: String,
    val hasImage: Boolean = false,
    val hasActiveDocument: Boolean = false,
    val internetEnabled: Boolean = false,
)

data class RoutePlan(
    val capabilities: Set<ChatCapability>,
    val webQuery: String? = null,
)

/**
 * Keeps routing in one conversation. Network use is only selected when the
 * user explicitly enabled web access and the message asks for fresh information.
 *
 * This is a conservative first-pass router; providers can still inspect the
 * complete message and attachments before acting.
 */
object ChatIntentRouter {
    private val webIntentSignals = listOf(
        "в интернете", "в сети", "поиск в интернете", "найди в интернете", "поищи в интернете",
        "проверь в сети", "веб-поиск", "последние новости", "свежие новости", "новости сегодня",
        "погода", "курс валют", "текущий курс", "последняя версия", "последние обновления",
        "search online", "search the web", "web search", "look up online", "on the internet",
        "latest news", "current news", "weather", "exchange rate", "latest version", "current version",
    )

    private val imageGenerationSignals = listOf(
        "нарисуй", "сгенерируй картин", "создай изображен", "сделай изображен",
        "создай иллюстрацию", "сгенерируй иллюстрацию", "generate an image", "generate image",
        "create an image", "make an image", "generate an illustration", "create an illustration", "draw ",
    )

    private val audioGenerationSignals = listOf(
        "сгенерируй музыку", "создай музыку", "сделай музыку", "создай трек",
        "напиши мелод", "сгенерируй аудио", "создай аудио", "audio generation", "generate audio",
        "generate music", "compose music", "make a song", "create a song",
    )

    private val videoGenerationSignals = listOf(
        "сгенерируй видео", "создай видео", "сделай видео", "создай видеоролик",
        "сгенерируй видеоролик", "generate video", "create a video", "make a video", "text to video",
    )

    fun route(context: RouteContext): RoutePlan {
        val text = context.userText.trim().lowercase()
        val capabilities = linkedSetOf(ChatCapability.LOCAL_TEXT)

        if (context.hasActiveDocument) capabilities += ChatCapability.DOCUMENT_CONTEXT
        if (context.hasImage) capabilities += ChatCapability.IMAGE_UNDERSTANDING

        val wantsImage = imageGenerationSignals.any(text::contains)
        val wantsAudio = audioGenerationSignals.any(text::contains)
        val wantsVideo = videoGenerationSignals.any(text::contains)
        when {
            wantsVideo -> capabilities += ChatCapability.VIDEO_GENERATION
            wantsAudio -> capabilities += ChatCapability.AUDIO_GENERATION
            wantsImage -> capabilities += ChatCapability.IMAGE_GENERATION
        }

        val wantsWeb = context.internetEnabled && webIntentSignals.any(text::contains)
        if (wantsWeb) capabilities += ChatCapability.WEB_SEARCH

        return RoutePlan(
            capabilities = capabilities,
            webQuery = context.userText.trim().takeIf { wantsWeb && it.isNotEmpty() },
        )
    }
}
