package io.github.tmrtmr.qnet.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ModelTierRouterTest {
    private val compact = "unsloth/Qwen3-0.6B-GGUF"
    private val large = "ai-hub-models/Qwen3-4B-Instruct-2507"

    @Test
    fun `simple prompt stays on the user's selected model`() {
        val choice = ModelTierRouter.choose("What is 2 + 2?", compact, listOf(compact, large))
        assertEquals(compact, choice.modelName)
        assertFalse(choice.upgraded)
    }

    @Test
    fun `complex prompt upgrades to the largest installed parameterized model`() {
        val choice = ModelTierRouter.choose("Compare both approaches step by step and analyze the tradeoffs", compact, listOf(compact, large))
        assertEquals(large, choice.modelName)
        assertTrue(choice.upgraded)
    }

    @Test
    fun `complex prompt stays on selected model when no larger model exists`() {
        val choice = ModelTierRouter.choose("Prove this theorem step by step", compact, listOf(compact))
        assertEquals(compact, choice.modelName)
        assertTrue(choice.complex)
        assertFalse(choice.upgraded)
    }
}
