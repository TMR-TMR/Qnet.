package io.github.tmrtmr.qnet.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ChatIntentRouterTest {
    @Test
    fun `online lookup is added only when the user enabled internet and asks for current information`() {
        val enabled = ChatIntentRouter.route(
            RouteContext(userText = "Какие последние новости о запуске?", internetEnabled = true),
        )
        val disabled = ChatIntentRouter.route(
            RouteContext(userText = "Какие последние новости о запуске?", internetEnabled = false),
        )

        assertTrue(ChatCapability.WEB_SEARCH in enabled.capabilities)
        assertEquals("Какие последние новости о запуске?", enabled.webQuery)
        assertFalse(ChatCapability.WEB_SEARCH in disabled.capabilities)
    }

    @Test
    fun `active document is routed into the same chat request`() {
        val plan = ChatIntentRouter.route(
            RouteContext(userText = "Сделай краткое резюме", hasActiveDocument = true),
        )

        assertTrue(ChatCapability.DOCUMENT_CONTEXT in plan.capabilities)
        assertEquals(null, plan.webQuery)
    }

    @Test
    fun `image attachment selects visual understanding without changing chat surface`() {
        val plan = ChatIntentRouter.route(
            RouteContext(userText = "Что изображено?", hasImage = true),
        )

        assertTrue(ChatCapability.IMAGE_UNDERSTANDING in plan.capabilities)
        assertTrue(ChatCapability.LOCAL_TEXT in plan.capabilities)
    }

    @Test
    fun `media generation requests are identified rather than silently answered as text`() {
        val image = ChatIntentRouter.route(RouteContext(userText = "Нарисуй лунный город"))
        val music = ChatIntentRouter.route(RouteContext(userText = "Сгенерируй музыку для заставки"))
        val video = ChatIntentRouter.route(RouteContext(userText = "Create a video of a sunrise"))

        assertTrue(ChatCapability.IMAGE_GENERATION in image.capabilities)
        assertTrue(ChatCapability.AUDIO_GENERATION in music.capabilities)
        assertTrue(ChatCapability.VIDEO_GENERATION in video.capabilities)
    }

    @Test
    fun `ordinary discussion of music stays in local chat`() {
        val plan = ChatIntentRouter.route(RouteContext(userText = "Объясни развитие музыки в двадцатом веке"))

        assertTrue(ChatCapability.LOCAL_TEXT in plan.capabilities)
        assertFalse(ChatCapability.AUDIO_GENERATION in plan.capabilities)
    }

    @Test
    fun `document searches do not leave the device without explicit web intent`() {
        val plan = ChatIntentRouter.route(
            RouteContext(
                userText = "Найди TODO в этом документе",
                hasActiveDocument = true,
                internetEnabled = true,
            ),
        )

        assertTrue(ChatCapability.DOCUMENT_CONTEXT in plan.capabilities)
        assertFalse(ChatCapability.WEB_SEARCH in plan.capabilities)
        assertEquals(null, plan.webQuery)
    }
}
