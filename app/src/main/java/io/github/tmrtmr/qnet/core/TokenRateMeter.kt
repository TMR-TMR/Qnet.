package io.github.tmrtmr.qnet.core

/** Measures token callbacks per second, excluding model-load and first-token latency. */
class TokenRateMeter(private val clockNanos: () -> Long = System::nanoTime) {
    private var firstTokenAtNanos: Long? = null
    private var tokenCount = 0L

    fun start() {
        tokenCount = 0L
        firstTokenAtNanos = null
    }

    fun recordToken(): Double? {
        val now = clockNanos()
        tokenCount += 1
        val firstTokenAt = firstTokenAtNanos
        if (firstTokenAt == null) {
            firstTokenAtNanos = now
            return null
        }
        val elapsed = now - firstTokenAt
        if (elapsed <= 0L) return null
        return (tokenCount - 1) * 1_000_000_000.0 / elapsed
    }
}
