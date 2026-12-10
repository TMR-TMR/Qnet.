package io.github.tmrtmr.qnet.core

import java.util.Locale

enum class MascotMood { WAITING, THINKING, SPEAKING, SEARCHING, IMAGE, MUSIC, VIDEO, ERROR, AGREE, DISAGREE }

object MascotMoodResolver {
    private val agreePrefix = Regex("^(?:да\\b|согласен(?:на)?\\b|верно\\b|конечно\\b|точно\\b)", RegexOption.IGNORE_CASE)
    private val disagreePrefix = Regex("^(?:нет\\b|не\\s+согласен(?:на)?\\b|не\\s+совсем\\b|это\\s+не\\s+так\\b)", RegexOption.IGNORE_CASE)

    fun resolve(
        runtimeReady: Boolean,
        chatBusy: Boolean,
        modelBusy: Boolean,
        activityStatus: String?,
        latestAssistantText: String?,
    ): MascotMood {
        val status = activityStatus.orEmpty().lowercase(Locale.ROOT)
        if (!runtimeReady && !chatBusy && !modelBusy) {
            return if ("загруж" in status || "провер" in status) MascotMood.THINKING else MascotMood.ERROR
        }
        when {
            "изображ" in status || "фото" in status || "рису" in status -> return MascotMood.IMAGE
            "музык" in status || "аудио" in status || "песн" in status -> return MascotMood.MUSIC
            "видео" in status || "ролик" in status -> return MascotMood.VIDEO
            "ищу" in status || "поиск" in status -> return MascotMood.SEARCHING
            "генерир" in status || "пишу ответ" in status -> return MascotMood.SPEAKING
        }
        if (chatBusy || modelBusy) return MascotMood.THINKING

        val reply = latestAssistantText.orEmpty().trimStart()
        return when {
            agreePrefix.containsMatchIn(reply) -> MascotMood.AGREE
            disagreePrefix.containsMatchIn(reply) -> MascotMood.DISAGREE
            else -> MascotMood.WAITING
        }
    }

    fun cue(mood: MascotMood): String = when (mood) {
        MascotMood.WAITING -> "·"
        MascotMood.THINKING -> "…"
        MascotMood.SPEAKING -> "≋"
        MascotMood.SEARCHING -> "⌕"
        MascotMood.IMAGE -> "✎"
        MascotMood.MUSIC -> "♫"
        MascotMood.VIDEO -> "●"
        MascotMood.ERROR -> "!"
        MascotMood.AGREE -> "✓"
        MascotMood.DISAGREE -> "×"
    }
}
