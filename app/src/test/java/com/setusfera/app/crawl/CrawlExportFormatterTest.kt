package com.setusfera.app.crawl

import com.setusfera.app.data.CrawlQueueEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CrawlExportFormatterTest {
    private fun sample() = CrawlQueueEntity(
        id = 7, jobId = "job-1", url = "https://example.org/a?x=1",
        depth = 1, status = "DONE", httpStatus = 200,
        pageTitle = "A, \"quoted\" title", linksDiscovered = 2,
        errorMessage = null, extractedLinksJson = """["https://example.org/b","https://example.org/c"]""",
        createdAt = 1000L, completedAt = 2000L
    )

    @Test fun jsonIncludesPageMetadataAndDiscoveredLinks() {
        val json = CrawlExportFormatter.json(listOf(sample()))
        assertTrue(json.contains("\"pageTitle\": \"A, \\\"quoted\\\" title\""))
        assertTrue(json.contains("\"discoveredLinks\""))
        assertTrue(json.contains("https://example.org/b"))
    }

    @Test fun csvQuotesAndEscapesFields() {
        val csv = CrawlExportFormatter.csv(listOf(sample()))
        assertTrue(csv.startsWith("id,job_id,url,depth,status"))
        assertTrue(csv.contains("\"A, \"\"quoted\"\" title\""))
    }

    @Test fun emptyExportsRemainValid() {
        assertEquals("[]", CrawlExportFormatter.json(emptyList()))
        assertTrue(CrawlExportFormatter.csv(emptyList()).endsWith("\n"))
    }
}
