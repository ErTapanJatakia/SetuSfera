package com.setusfera.app.crawl

import com.setusfera.app.extraction.UrlPolicy
import java.net.URI
import java.util.Locale

data class CrawlCandidate(val url: String, val depth: Int)

/**
 * Pure URL planner for a bounded, same-host crawl. Network fetching and persistence
 * are deliberately kept outside this class so policy can be unit-tested.
 */
object CrawlPlanner {
    fun plan(
        baseUrl: String,
        discoveredLinks: List<String>,
        currentDepth: Int,
        maxDepth: Int,
        maxPages: Int,
        alreadyQueued: Set<String> = emptySet()
    ): List<CrawlCandidate> {
        require(maxDepth >= 0) { "Maximum depth cannot be negative." }
        require(maxPages in 1..10000) { "Maximum pages must be between 1 and 10000." }
        if (currentDepth >= maxDepth) return emptyList()
        val normalizedBase = UrlPolicy.normalizeAndValidate(baseUrl).getOrThrow()
        val base = URI(normalizedBase)
        val allowedHost = base.host.lowercase(Locale.ROOT)
        val known = alreadyQueued.mapNotNull { canonicalize(it) }.toMutableSet()
        known += canonicalize(normalizedBase) ?: normalizedBase
        val result = LinkedHashMap<String, CrawlCandidate>()
        discoveredLinks.forEach { link ->
            if (result.size >= maxPages) return@forEach
            val candidate = runCatching { base.resolve(link.trim()).normalize().toString() }.getOrNull() ?: return@forEach
            val canonical = canonicalize(candidate) ?: return@forEach
            val uri = runCatching { URI(canonical) }.getOrNull() ?: return@forEach
            if (!uri.host.equals(allowedHost, ignoreCase = true)) return@forEach
            if (canonical !in known && canonical !in result) {
                result[canonical] = CrawlCandidate(canonical, currentDepth + 1)
            }
        }
        return result.values.toList()
    }

    private fun canonicalize(raw: String): String? = runCatching {
        val normalized = UrlPolicy.normalizeAndValidate(raw).getOrThrow()
        val uri = URI(normalized)
        URI(uri.scheme, uri.rawAuthority, uri.rawPath.ifBlank { "/" }, uri.rawQuery, null)
            .normalize().toASCIIString().trimEnd('/').ifBlank { "/" }
    }.getOrNull()
}
