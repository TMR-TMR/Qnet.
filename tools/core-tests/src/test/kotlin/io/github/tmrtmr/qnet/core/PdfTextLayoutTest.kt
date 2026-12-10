package io.github.tmrtmr.qnet.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PdfTextLayoutTest {
    @Test
    fun `wraps words and splits an unbroken token that exceeds page width`() {
        val lines = PdfTextLayout.wrap("one two ABCDEFGHIJ", maxWidth = 6f) { it.length.toFloat() }

        assertEquals(listOf("one", "two", "ABCDEF", "GHIJ"), lines)
        assertTrue(lines.all { it.length <= 6 })
    }

    @Test
    fun `does not split supplementary unicode characters`() {
        val lines = PdfTextLayout.wrap("A😀B", maxWidth = 1f) { text ->
            text.codePointCount(0, text.length).toFloat()
        }

        assertEquals(listOf("A", "😀", "B"), lines)
    }

    @Test
    fun `returns a line for empty paragraphs`() {
        assertEquals(listOf(""), PdfTextLayout.wrap("", maxWidth = 10f) { it.length.toFloat() })
    }
}
