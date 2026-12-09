package io.github.tmrtmr.qnet.data

import android.content.Context
import io.github.tmrtmr.qnet.core.ChatEntry
import io.github.tmrtmr.qnet.core.MessageRole
import io.github.tmrtmr.qnet.core.SourceLink
import org.json.JSONArray
import org.json.JSONObject

/** Local-only persistence. No chat history or document text is sent to a server. */
class LocalStateStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("qnet_state", Context.MODE_PRIVATE)

    fun loadMessages(): List<ChatEntry> = runCatching {
        val rows = JSONArray(preferences.getString(KEY_MESSAGES, "[]") ?: "[]")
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
                        add(
                            SourceLink(
                                title = source.optString("title"),
                                snippet = source.optString("snippet"),
                                url = source.optString("url"),
                            ),
                        )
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

    fun saveMessages(messages: List<ChatEntry>) {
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
        preferences.edit().putString(KEY_MESSAGES, rows.toString()).apply()
    }

    fun selectedModel(): String? = preferences.getString(KEY_MODEL, null)
    fun setSelectedModel(name: String?) = preferences.edit().putString(KEY_MODEL, name).apply()

    fun internetEnabled(): Boolean = preferences.getBoolean(KEY_INTERNET, false)
    fun setInternetEnabled(enabled: Boolean) = preferences.edit().putBoolean(KEY_INTERNET, enabled).apply()

    fun computeUnit(): String = preferences.getString(KEY_COMPUTE_UNIT, "auto") ?: "auto"
    fun setComputeUnit(value: String) = preferences.edit().putString(KEY_COMPUTE_UNIT, value).apply()

    fun chipset(): String = preferences.getString(KEY_CHIPSET, "") ?: ""
    fun setChipset(value: String) = preferences.edit().putString(KEY_CHIPSET, value).apply()

    private companion object {
        const val KEY_MESSAGES = "messages"
        const val KEY_MODEL = "selected_model"
        const val KEY_INTERNET = "internet_enabled"
        const val KEY_COMPUTE_UNIT = "compute_unit"
        const val KEY_CHIPSET = "chipset"
        const val MAX_STORED_MESSAGES = 80
    }
}
