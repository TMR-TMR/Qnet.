package io.github.tmrtmr.qnet.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RuntimeErrorFormatterTest {
    @Test
    fun `adds actionable llama cpp build guidance while retaining native cause`() {
        val message = RuntimeErrorFormatter.format(
            backendId = "llama_cpp",
            modelPath = "/models/Qwen3-0.6B.gguf",
            causeMessage = "Could not load llama.cpp plugin",
        )
        assertTrue(message.contains("Qwen3-0.6B.gguf"))
        assertTrue(message.contains("Could not load llama.cpp plugin"))
        assertTrue(message.contains("GenieX"))
        assertTrue(message.contains("CPU-only"))
    }

    @Test
    fun `preserves the original error for other backends`() {
        assertEquals(
            "QNN initialization failed",
            RuntimeErrorFormatter.format("qairt", "/models/aihub", "QNN initialization failed"),
        )
    }
}
