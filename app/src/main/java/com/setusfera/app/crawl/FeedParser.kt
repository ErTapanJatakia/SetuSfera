package com.setusfera.app.crawl

import com.setusfera.app.extraction.UrlPolicy
import org.jsoup.Jsoup
import org.jsoup.parser.Parser
import java.net.URI
import java.util.Locale

/**
 * Bounded RSS 2.x and Atom URL discovery. Feed content is treated only as
 * untrusted URL metadata; all entries are revalidated and constrained to
 * the crawl's original host before they can enter the queue.
 */
object FeedParser {
    private const val MAX_DOCUMENT_CHARS = 2 * 1024 * 1024

    fun discoverFeedUrls(html: String, pageUrl: String, allowedHost: String, maxFeeds: Int = 3): List<String> {
        require(maxFeeds in 1..10)
        val base = URI(UrlPolicy.normalizeAndValidate(pageUrl).getOrThrow())
        return Jsoup.parse(html, base.toString()).select("link[rel~=(?i)alternate][href]")
            .filter { link ->
                val type = link.attr("type").substringBefore(';').trim().lowercase(Locale.ROOT)
                type == "application/rss+xml" || type == "application/atom+xml"
            }
            .mapNotNull { link -> safeSameHost(link.attr("abs:href"), allowedHost) }
            .distinct()
            .take(maxFeeds)
    }

    fun parse(xml: String, feedUrl: String, allowedHost: String, maxEntries: Int = 500): List<String> {
        require(xml.length <= MAX_DOCUMENT_CHARS) { "The feed exceeds the 2 MiB document limit." }
        require(maxEntries in 1..500) { "Feed entry limit must be between 1 and 500." }
        val base = URI(UrlPolicy.normalizeAndValidate(feedUrl).getOrThrow())
        val document = Jsoup.parse(xml, base.toString(), Parser.xmlParser())
        val candidates = linkedSetOf<String>()

        document.select("item > link, entry > link[href], entry > link:not([href])")
            .asSequence()
            .filter { element ->
                // Atom links without rel are alternate links; ignore self, enclosure,
                // related and other link relations rather than crawling feed metadata.
                !element.hasAttr("href") ||
                    element.attr("rel").isBlank() ||
                    element.attr("rel").equals("alternate", ignoreCase = true)
            }
            .take(maxEntries)
            .forEach { element ->
                val raw = if (element.hasAttr("href")) element.attr("href") else element.text()
                safeSameHost(base.resolve(raw.trim()).toString(), allowedHost)?.let(candidates::add)
            }
        return candidates.toList()
    }

    private fun safeSameHost(raw: String, allowedHost: String): String? = runCatching {
        val normalized = UrlPolicy.normalizeAndValidate(raw).getOrThrow()
        val uri = URI(normalized)
        val expected = canonicalHost(allowedHost)
        require(canonicalHost(uri.host.orEmpty()) == expected)
        URI(uri.scheme, uri.rawAuthority, uri.rawPath.ifBlank { "/" }, uri.rawQuery, null)
            .normalize().toASCIIString()
    }.getOrNull()

    private fun canonicalHost(host: String): String =
        host.trim().removePrefix("[").removeSuffix("]").trimEnd('.').lowercase(Locale.ROOT)
}
