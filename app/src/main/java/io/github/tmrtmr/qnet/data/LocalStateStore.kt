package io.github.tmrtmr.qnet.data

import android.content.Context
import io.github.tmrtmr.qnet.core.ChatEntry
import io.github.tmrtmr.qnet.core.MessageRole
import io.github.tmrtmr.qnet.core.SourceLink
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class ChatSessionSummary(val id: String, val title: String, val updatedAt: Long)

/** Local-only persistence. No chat history or document text is sent to a server. */
class LocalStateStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("qnet_state", Context.MODE_PRIVATE)

    fun currentChatId(): String = preferences.getString(KEY_CURRENT_CHAT, LEGACY_CHAT_ID)?.takeIf(String::isNotBlank) ?: LEGACY_CHAT_ID

    fun newChatId(): String = UUID.randomUUID().toString().also { setCurrentChatId(it) }

    fun setCurrentChatId(id: String) {
        preferences.edit().putString(KEY_CURRENT_CHAT, id).apply()
    }

    fun loadHistory(): List<ChatSessionSummary> = runCatching {
        val rows = JSONArray(preferences.getString(KEY_CHAT_INDEX, "[]") ?: "[]")
        buildList {
            for (index in 0 until rows.length()) {
                val row = rows.optJSONObject(index) ?: continue
                val id = row.optString("id").takeIf(String::isNotBlank) ?: continue
                add(ChatSessionSummary(id, row.optString("title", "Новый чат"), row.optLong("updatedAt")))
            }
        }.sortedByDescending(ChatSessionSummary::updatedAt)
    }.getOrDefault(emptyList())

    fun loadMessages(): List<ChatEntry> = loadMessages(currentChatId())

    fun loadMessages(chatId: String): List<ChatEntry> = runCatching {
        val raw = preferences.getString(messageKey(chatId), null)
            ?: if (chatId == LEGACY_CHAT_ID) preferences.getString(KEY_MESSAGES, "[]") else "[]"
        val rows = JSONArray(raw ?: "[]")
        buildList {
            for (index in 0 until rows.length()) {
                val row = rows.optJSONObject(index) ?: continue
                val role = when (row.optString("role")) {
                    MessageRole.USER.name -> MessageRole.USER
                    MessageRole.ASSISTANT.name -> MessageRole.ASSISTANT
                    else -> continue
                }
                val sourceRows = row.optJSONArray("sources") ?: JSONArray()
                val sources = buildList {
                    for (sourceIndex in 0 until sourceRows.length()) {
                        val source = sourceRows.optJSONObject(sourceIndex) ?: continue
                        add(SourceLink(source.optString("title"), source.optString("snippet"), source.optString("url")))
                    }
                }
                add(
                    ChatEntry(
                        id = row.optString("id"),
                        role = role,
                        content = row.optString("content"),
                        createdAt = row.optLong("createdAt"),
                        attachmentLabel = row.optString("attachmentLabel").takeIf(String::isNotBlank),
                        sources = sources,
                    ),
                )
            }
        }
    }.getOrDefault(emptyList())

    fun saveMessages(messages: List<ChatEntry>) = saveConversation(currentChatId(), messages)

    fun saveConversation(chatId: String, messages: List<ChatEntry>) {
        if (messages.isEmpty()) return
        val rows = JSONArray()
        messages.takeLast(MAX_STORED_MESSAGES).forEach { entry ->
            val sources = JSONArray()
            entry.sources.forEach { source ->
                sources.put(
                    JSONObject()
                        .put("title", source.title)
                        .put("snippet", source.snippet)
                        .put("url", source.url),
                )
            }
            rows.put(
                JSONObject()
                    .put("id", entry.id)
                    .put("role", entry.role.name)
                    .put("content", entry.content)
                    .put("createdAt", entry.createdAt)
                    .put("attachmentLabel", entry.attachmentLabel)
                    .put("sources", sources),
            )
        }
        val title = messages.firstOrNull { it.role == MessageRole.USER }?.content
            ?.replace(Regex("\\s+"), " ")?.take(64)?.ifBlank { "Новый чат" } ?: "Новый чат"
        val summaries = loadHistory().filterNot { it.id == chatId }.toMutableList()
        summaries.add(0, ChatSessionSummary(chatId, title, System.currentTimeMillis()))
        val index = JSONArray().apply {
            summaries.forEach { summary ->
                put(JSONObject().put("id", summary.id).put("title", summary.title).put("updatedAt", summary.updatedAt))
            }
        }
        preferences.edit()
            .putString(messageKey(chatId), rows.toString())
            .putString(KEY_CHAT_INDEX, index.toString())
            .apply()
    }

    private fun messageKey(chatId: String) = "messages_$chatId"

    fun selectedModel(): String? = preferences.getString(KEY_MODEL, null)
    fun setSelectedModel(name: String?) = preferences.edit().putString(KEY_MODEL, name).apply()

    fun internetEnabled(): Boolean = preferences.getBoolean(KEY_INTERNET, false)
    fun setInternetEnabled(enabled: Boolean) = preferences.edit().putBoolean(KEY_INTERNET, enabled).apply()

    fun computeUnit(): String = preferences.getString(KEY_COMPUTE_UNIT, "auto") ?: "auto"
    fun setComputeUnit(value: String) = preferences.edit().putString(KEY_COMPUTE_UNIT, value).apply()

    fun chipset(): String = preferences.getString(KEY_CHIPSET, "") ?: ""
    fun setChipset(value: String) = preferences.edit().putString(KEY_CHIPSET, value).apply()

    fun themeId(): String = preferences.getString(KEY_THEME, "glass")?.takeIf { it in THEME_IDS } ?: "glass"
    fun setThemeId(value: String) {
        if (value in THEME_IDS) preferences.edit().putString(KEY_THEME, value).apply()
    }

    private companion object {
        val THEME_IDS = setOf("glass", "warm", "midnight")
        const val KEY_CHAT_INDEX = "chat_index"
        const val KEY_CURRENT_CHAT = "current_chat"
        const val LEGACY_CHAT_ID = "legacy-chat"
        const val KEY_MESSAGES = "messages"
        const val KEY_MODEL = "selected_model"
        const val KEY_INTERNET = "internet_enabled"
        const val KEY_COMPUTE_UNIT = "compute_unit"
        const val KEY_CHIPSET = "chipset"
        const val KEY_THEME = "theme"
        const val MAX_STORED_MESSAGES = 80
    }
}
