package io.github.tmrtmr.qnet.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RuntimeBackendSelectorTest {
    @Test
    fun `explicit runtime from GenieX always takes precedence`() {
        assertEquals("qairt", RuntimeBackendSelector.resolve("model.bin", "qairt"))
    }

    @Test
    fun `local GGUF without runtime metadata selects llama cpp`() {
        assertEquals("llama_cpp", RuntimeBackendSelector.resolve("/models/qnet/model.Q5_K_M.GGUF", null))
    }

    @Test
    fun `explicit supported runtime overrides GGUF extension`() {
        assertEquals("qairt", RuntimeBackendSelector.resolve("/models/qnet/model.gguf", "qairt"))
    }

    @Test
    fun `GGUF format overrides an invalid runtime label`() {
        assertEquals("llama_cpp", RuntimeBackendSelector.resolve("/models/qnet/model.gguf", "localfs"))
    }

    @Test
    fun `Windows style GGUF model path selects llama cpp`() {
        assertEquals("llama_cpp", RuntimeBackendSelector.resolve("C:\\models\\qnet\\model.Q5_K_M.GGUF", null))
    }

    @Test
    fun `unknown model format is not guessed as llama cpp`() {
        assertNull(RuntimeBackendSelector.resolve("/models/qnet/model.bin", null))
    }
}
