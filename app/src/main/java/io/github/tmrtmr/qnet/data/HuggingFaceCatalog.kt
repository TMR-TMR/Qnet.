package io.github.tmrtmr.qnet.data

import io.github.tmrtmr.qnet.core.HuggingFaceModelSupport
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.jsoup.Jsoup

data class HuggingFaceModelFile(
    val path: String,
    val quantization: String,
    val sizeBytes: Long,
)

data class HuggingFaceModelCard(
    val repository: String,
    val downloads: Long,
    val files: List<HuggingFaceModelFile>,
)

/** Public GGUF model search and exact file-size lookup through Hugging Face's JSON API. */
object HuggingFaceCatalog {
    suspend fun search(query: String, limit: Int = 8): List<HuggingFaceModelCard> = coroutineScope {
        val encodedQuery = URLEncoder.encode(query.trim(), Charsets.UTF_8.name())
        val searchUrl = "https://huggingface.co/api/models?filter=gguf&sort=downloads&direction=-1&limit=$limit&search=$encodedQuery"
        val modelRows = withContext(Dispatchers.IO) {
            JSONArray(fetchText(searchUrl)).let { rows ->
                (0 until rows.length()).mapNotNull { index ->
                    rows.optJSONObject(index)?.let { row -> row.optString("id").takeIf(String::isNotBlank)?.let { it to row.optLong("downloads") } }
                }
            }
        }
        modelRows.map { (repository, downloads) ->
            async(Dispatchers.IO) {
                runCatching { repository to filesFor(repository) }
                    .getOrNull()
                    ?.let { (id, files) -> HuggingFaceModelCard(id, downloads, files) }
            }
        }.awaitAll().filterNotNull().filter { it.files.isNotEmpty() }
    }

    private fun filesFor(repository: String): List<HuggingFaceModelFile> {
        val encodedRepo = repository.split('/').joinToString("/") { URLEncoder.encode(it, Charsets.UTF_8.name()) }
        val url = "https://huggingface.co/api/models/$encodedRepo/tree/main?recursive=true&expand=true"
        val rows = JSONArray(fetchText(url))
        val files = (0 until rows.length()).mapNotNull { index ->
            val row = rows.optJSONObject(index) ?: return@mapNotNull null
            val path = row.optString("path")
            if (!HuggingFaceModelSupport.isStandaloneGguf(path)) return@mapNotNull null
            val quantization = HuggingFaceModelSupport.quantization(path) ?: return@mapNotNull null
            HuggingFaceModelFile(path, quantization, row.optLong("size"))
        }
        val preferred = listOf("Q4_K_M", "Q4_0", "Q5_K_M", "Q5_0", "Q6_K", "Q8_0")
        return files.sortedWith(compareBy<HuggingFaceModelFile> { preferred.indexOf(it.quantization).let { rank -> if (rank < 0) Int.MAX_VALUE else rank } }.thenBy { it.sizeBytes })
    }

    private fun fetchText(url: String): String = Jsoup.connect(url)
        .ignoreContentType(true)
        .header("Accept", "application/json")
        .userAgent("Qnet-Android/0.1 (public model catalog)")
        .timeout(25_000)
        .execute()
        .body()
}
