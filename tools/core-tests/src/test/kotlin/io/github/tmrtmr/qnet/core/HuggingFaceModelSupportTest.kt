package io.github.tmrtmr.qnet.core

import kotlin.test.Test
import kotlin.test.assertEquals

class HuggingFaceModelSupportTest {
    @Test
    fun `extracts GGUF quantization tags from file names`() {
        assertEquals("Q4_K_M", HuggingFaceModelSupport.quantization("Qwen3-0.6B-Q4_K_M.gguf"))
        assertEquals("IQ4_NL", HuggingFaceModelSupport.quantization("model-IQ4_NL.gguf"))
    }

    @Test
    fun `formats byte sizes for model download labels`() {
        assertEquals("1.20 GB", HuggingFaceModelSupport.formatBytes(1_200_000_000L))
    }

    @Test
    fun `speed guidance is explicitly size-based rather than a benchmark`() {
        assertEquals("Небольшой файл · обычно быстрее", HuggingFaceModelSupport.speedHint(400_000_000L))
        assertEquals("Крупный файл · обычно медленнее", HuggingFaceModelSupport.speedHint(5_000_000_000L))
    }
}
