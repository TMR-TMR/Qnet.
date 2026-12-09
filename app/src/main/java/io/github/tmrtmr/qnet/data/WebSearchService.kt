package io.github.tmrtmr.qnet.data

import io.github.tmrtmr.qnet.core.SourceLink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import java.net.URI

/** Internet lookup is called only after the user enables it and the router selects WEB_SEARCH. */
object WebSearchService {
    suspend fun search(query: String): List<SourceLink> = withContext(Dispatchers.IO) {
        require(query.isNotBlank()) { "Пустой поисковый запрос" }
        val document = Jsoup.connect("https://html.duckduckgo.com/html/")
            .data("q", query.take(240))
            .userAgent("Mozilla/5.0 (Linux; Android 14; Qnet/0.1) AppleWebKit/537.36 Chrome/125 Mobile Safari/537.36")
            .timeout(12_000)
            .get()

        document.select(".result")
            .asSequence()
            .take(5)
            .mapNotNull { result ->
                val anchor = result.selectFirst("a.result__a") ?: return@mapNotNull null
                val url = anchor.absUrl("href").takeIf(::isHttpUrl) ?: return@mapNotNull null
                val title = anchor.text().trim().ifBlank { return@mapNotNull null }
                val snippet = result.selectFirst(".result__snippet")?.text()?.trim().orEmpty()
                SourceLink(title = title, snippet = snippet, url = url)
            }
            .toList()
    }

    private fun isHttpUrl(value: String): Boolean = runCatching {
        val scheme = URI(value).scheme?.lowercase()
        scheme == "https" || scheme == "http"
    }.getOrDefault(false)
}
