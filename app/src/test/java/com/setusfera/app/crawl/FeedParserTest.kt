package com.setusfera.app.crawl

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedParserTest {
    @Test fun discoversOnlyDeclaredSameHostRssAndAtomFeeds() {
        val html = """
            <html><head>
              <link rel="alternate" type="application/rss+xml" href="/feed.xml">
              <link rel="alternate" type="application/atom+xml" href="https://example.org/atom.xml">
              <link rel="alternate" type="application/rss+xml" href="https://other.example/feed.xml">
              <link rel="alternate" type="application/feed+json" href="/feed.json">
              <link rel="stylesheet" href="/style.css">
            </head></html>
        """.trimIndent()
        assertEquals(
            listOf("https://example.org/feed.xml", "https://example.org/atom.xml"),
            FeedParser.discoverFeedUrls(html, "https://example.org/", "example.org")
        )
    }

    @Test fun parsesRssAndAtomEntriesAndRejectsOffHostUrls() {
        val rss = """
            <rss version="2.0"><channel>
              <item><link>https://example.org/story/1</link></item>
              <item><link>https://attacker.example/story/2</link></item>
            </channel></rss>
        """.trimIndent()
        assertEquals(
            listOf("https://example.org/story/1"),
            FeedParser.parse(rss, "https://example.org/feed.xml", "example.org")
        )
        val atom = """
            <feed xmlns="http://www.w3.org/2005/Atom">
              <entry><link href="/story/3" rel="alternate"/></entry>
              <entry><link href="https://other.example/story/4"/></entry>
              <entry><link href="/feed.xml" rel="self"/></entry>
            </feed>
        """.trimIndent()
        assertEquals(
            listOf("https://example.org/story/3"),
            FeedParser.parse(atom, "https://example.org/atom.xml", "example.org")
        )
    }

    @Test fun enforcesFeedSizeAndEntryBounds() {
        assertTrue(runCatching {
            FeedParser.parse(" ".repeat(2 * 1024 * 1024 + 1), "https://example.org/feed.xml", "example.org")
        }.exceptionOrNull() is IllegalArgumentException)
        assertTrue(runCatching {
            FeedParser.parse("<rss/>", "https://example.org/feed.xml", "example.org", 0)
        }.exceptionOrNull() is IllegalArgumentException)
    }
}
