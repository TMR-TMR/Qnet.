package io.github.tmrtmr.qnet.core

import java.util.UUID

enum class MessageRole(val runtimeRole: String) {
    USER("user"),
    ASSISTANT("assistant"),
}

data class SourceLink(
    val title: String,
    val snippet: String,
    val url: String,
)

data class ChatEntry(
    val id: String = UUID.randomUUID().toString(),
    val role: MessageRole,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val attachmentLabel: String? = null,
    val sources: List<SourceLink> = emptyList(),
)
