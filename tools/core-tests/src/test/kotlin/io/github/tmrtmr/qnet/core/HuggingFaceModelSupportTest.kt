package io.github.tmrtmr.qnet.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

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

    @Test
    fun `accepts complete GGUF files but excludes individual split shards`() {
        assertTrue(HuggingFaceModelSupport.isStandaloneGguf("Qwen3-Q4_K_M.gguf"))
        assertFalse(HuggingFaceModelSupport.isStandaloneGguf("BF16/Qwen3-BF16-00001-of-00002.gguf"))
    }

    @Test
    fun `explains build-specific GGUF compatibility honestly`() {
        assertEquals(
            "Совместимость: GGUF/llama.cpp · Snapdragon ARM64, CPU-only, без NPU; запуск зависит от доступной ОЗУ.",
            HuggingFaceModelSupport.compatibilityHint(cpuOnlyRuntime = true),
        )
        assertEquals(
            "Совместимость: GGUF/llama.cpp · Snapdragon ARM64 с требуемыми CPU extensions; NPU доступен только на поддерживаемых моделях.",
            HuggingFaceModelSupport.compatibilityHint(cpuOnlyRuntime = false),
        )
    }

    @Test
    fun `rejects invalid and over-limit download sizes but accepts the limit`() {
        val limit = HuggingFaceModelSupport.MAX_DOWNLOAD_BYTES
        assertFalse(HuggingFaceModelSupport.isDownloadSizeSupported(0L))
        assertTrue(HuggingFaceModelSupport.isDownloadSizeSupported(limit))
        assertFalse(HuggingFaceModelSupport.isDownloadSizeSupported(limit + 1L))
    }
}
