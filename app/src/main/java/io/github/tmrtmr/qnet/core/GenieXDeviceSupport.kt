package io.github.tmrtmr.qnet.core

/** Device gates for the two official GenieX Android runtime variants. */
object GenieXDeviceSupport {
    const val ARM64_MESSAGE = "Для локального GenieX runtime нужен Android ARM64."
    const val NON_SNAPDRAGON_MESSAGE = "GenieX поддерживает только совместимые Android-устройства Qualcomm Snapdragon."
    const val CPU_FALLBACK_MESSAGE = "Оптимизированный runtime требует CPU extensions FP16, dotprod и i8mm. Установите CPU-only APK из релиза."

    fun unsupportedReason(
        supportedAbis: List<String>,
        socManufacturer: String,
        hardware: String,
        cpuFeatures: Set<String>,
        cpuOnly: Boolean,
    ): String? {
        if (supportedAbis.none { it.equals("arm64-v8a", ignoreCase = true) }) return ARM64_MESSAGE
        val isSnapdragon = socManufacturer.contains("qualcomm", ignoreCase = true) ||
            hardware.contains("qcom", ignoreCase = true)
        if (!isSnapdragon) return NON_SNAPDRAGON_MESSAGE
        if (cpuOnly) return null

        val features = cpuFeatures.map(String::lowercase).toSet()
        val hasFp16 = features.any { it in setOf("fp16", "fphp", "asimdhp") }
        val hasDotprod = features.any { it in setOf("dotprod", "asimddp") }
        if (!hasFp16 || !hasDotprod || "i8mm" !in features) return CPU_FALLBACK_MESSAGE
        return null
    }
}
