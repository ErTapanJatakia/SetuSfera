package com.setusfera.app.crawl

import com.setusfera.app.extraction.UrlPolicy
import org.jsoup.Jsoup
import org.jsoup.parser.Parser
import java.net.URI
import java.util.Locale

data class SitemapDocument(
    val pageUrls: List<String>,
    val childSitemapUrls: List<String>
)

/**
 * Bounded, same-host sitemap XML parser. It accepts both urlset and sitemapindex
 * documents and deliberately ignores off-host or unsafe locations.
 */
object SitemapParser {
    private const val MAX_DOCUMENT_CHARS = 2 * 1024 * 1024

    fun parse(
        xml: String,
        baseUrl: String,
        allowedHost: String,
        maxEntries: Int = 500
    ): SitemapDocument {
        require(xml.length <= MAX_DOCUMENT_CHARS) { "The sitemap exceeds the 2 MiB document limit." }
        require(maxEntries in 1..500) { "Sitemap entry limit must be between 1 and 500." }
        val base = URI(UrlPolicy.normalizeAndValidate(baseUrl).getOrThrow())
        val host = canonicalHost(allowedHost)
        val document = Jsoup.parse(xml, base.toString(), Parser.xmlParser())
        val pageUrls = linkedSetOf<String>()
        val childSitemaps = linkedSetOf<String>()

        fun safeLocation(raw: String): String? = runCatching {
            val resolved = base.resolve(raw.trim()).normalize().toString()
            val normalized = UrlPolicy.normalizeAndValidate(resolved).getOrThrow()
            val uri = URI(normalized)
            if (canonicalHost(uri.host.orEmpty()) != host) return@runCatching null
            URI(uri.scheme, uri.rawAuthority, uri.rawPath.ifBlank { "/" }, uri.rawQuery, null)
                .normalize().toASCIIString()
        }.getOrNull()

        document.select("urlset > url > loc, sitemapindex > sitemap > loc").take(maxEntries)
            .forEach { element ->
                val location = safeLocation(element.text())
                if (location != null) {
                    if (element.parents().any { it.normalName() == "sitemap" }) {
                        childSitemaps += location
                    } else {
                        pageUrls += location
                    }
                }
            }
        return SitemapDocument(pageUrls.toList(), childSitemaps.toList())
    }

    private fun canonicalHost(value: String): String =
        value.trim().removePrefix("[").removeSuffix("]").trimEnd('.').lowercase(Locale.ROOT)
}
