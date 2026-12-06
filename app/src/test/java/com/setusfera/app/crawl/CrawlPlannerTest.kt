package com.setusfera.app.crawl

import org.junit.Assert.assertEquals
import org.junit.Test

class CrawlPlannerTest {
    @Test fun plansOnlyUniqueSameHostPublicLinksWithinBounds() {
        val result = CrawlPlanner.plan(
            baseUrl = "https://example.org/catalog/",
            discoveredLinks = listOf("/one", "/two#top", "https://example.org/one", "https://other.org/x", "/one#again"),
            currentDepth = 0,
            maxDepth = 2,
            maxPages = 10
        )
        assertEquals(listOf("https://example.org/one", "https://example.org/two"), result.map { it.url })
        assertEquals(listOf(1, 1), result.map { it.depth })
    }

    @Test fun respectsDepthAndPageCaps() {
        assertEquals(emptyList<CrawlCandidate>(), CrawlPlanner.plan(
            "https://example.org/", listOf("/next"), currentDepth = 2, maxDepth = 2, maxPages = 5
        ))
        val limited = CrawlPlanner.plan(
            "https://example.org/", listOf("/a", "/b", "/c"), 0, 1, 2
        )
        assertEquals(2, limited.size)
    }
}
