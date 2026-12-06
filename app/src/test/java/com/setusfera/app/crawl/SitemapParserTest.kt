package com.setusfera.app.crawl

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SitemapParserTest {
    @Test fun extractsSameHostUrlsFromUrlsetAndIgnoresUnsafeLocations() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
              <url><loc>https://example.org/catalog/</loc></url>
              <url><loc>https://other.example/private</loc></url>
              <url><loc>http://127.0.0.1/admin</loc></url>
              <url><loc>/relative/item</loc></url>
            </urlset>
        """.trimIndent()
        val result = SitemapParser.parse(xml, "https://example.org/", "example.org")
        assertEquals(listOf("https://example.org/catalog/", "https://example.org/relative/item"), result.pageUrls)
        assertTrue(result.childSitemapUrls.isEmpty())
    }

    @Test fun extractsNestedSitemapLocations() {
        val xml = """
            <sitemapindex xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
              <sitemap><loc>https://example.org/sitemap-products.xml</loc></sitemap>
              <sitemap><loc>https://attacker.example/sitemap.xml</loc></sitemap>
            </sitemapindex>
        """.trimIndent()
        val result = SitemapParser.parse(xml, "https://example.org/", "example.org")
        assertEquals(listOf("https://example.org/sitemap-products.xml"), result.childSitemapUrls)
        assertTrue(result.pageUrls.isEmpty())
    }

    @Test fun rejectsOversizedDocumentsAndInvalidEntryBounds() {
        val oversized = " ".repeat(2 * 1024 * 1024 + 1)
        val sizeFailure = runCatching {
            SitemapParser.parse(oversized, "https://example.org/", "example.org")
        }.exceptionOrNull()
        assertTrue(sizeFailure is IllegalArgumentException)
        val boundsFailure = runCatching {
            SitemapParser.parse("<urlset/>", "https://example.org/", "example.org", 0)
        }.exceptionOrNull()
        assertTrue(boundsFailure is IllegalArgumentException)
    }
}
