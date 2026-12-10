package io.github.tmrtmr.qnet.core

import java.util.Locale

data class ModelTierChoice(
    val modelName: String?,
    val complex: Boolean,
    val upgraded: Boolean,
    val availableLargerModel: String?,
)

/** Heuristic router: use the selected small model for simple prompts, and an installed larger model for multi-step work. */
object ModelTierRouter {
    private val complexSignals = listOf(
        "step by step", "compare", "analyze", "analyse", "prove", "derive", "debug", "implement", "architecture",
        "пошаг", "сравни", "проанализ", "докажи", "выведи формулу", "отладь", "реализуй", "архитектур",
    )
    private val parameterCount = Regex("(\\d+(?:\\.\\d+)?)\\s*B\\b", RegexOption.IGNORE_CASE)

    fun choose(prompt: String, selectedModel: String?, installedModels: List<String>): ModelTierChoice {
        val normalized = prompt.lowercase(Locale.ROOT)
        val complex = prompt.length >= 700 || complexSignals.any { signal -> normalized.contains(signal) }
        val selected = selectedModel?.takeIf(installedModels::contains)
        val selectedSize = selected?.let(::parametersInBillions) ?: 0.0
        val largest = installedModels
            .mapNotNull { name -> parametersInBillions(name)?.let { it to name } }
            .maxByOrNull { it.first }
        val larger = largest?.takeIf { it.first > selectedSize && it.second != selected }?.second
        val chosen = if (complex && larger != null) larger else selected ?: largest?.second
        return ModelTierChoice(
            modelName = chosen,
            complex = complex,
            upgraded = complex && larger != null,
            availableLargerModel = larger,
        )
    }

    private fun parametersInBillions(modelName: String): Double? =
        parameterCount.find(modelName)?.groupValues?.getOrNull(1)?.toDoubleOrNull()
}
