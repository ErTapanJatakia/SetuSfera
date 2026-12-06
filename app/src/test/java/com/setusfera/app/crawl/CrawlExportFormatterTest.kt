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

    @Test fun jsonEscapesAllJsonControlCharacters() {
        val item = sample().copy(pageTitle = "quote\" slash\\ backspace\b formfeed\u000C newline\n return\r tab\t control\u0001")
        val json = CrawlExportFormatter.json(listOf(item))
        assertTrue(json.contains("\\\""))
        assertTrue(json.contains("\\\\"))
        assertTrue(json.contains("\\b"))
        assertTrue(json.contains("\\f"))
        assertTrue(json.contains("\\n"))
        assertTrue(json.contains("\\r"))
        assertTrue(json.contains("\\t"))
        assertTrue(json.contains("\\u0001"))
    }

    @Test fun csvQuotesAndEscapesFields() {
        val csv = CrawlExportFormatter.csv(listOf(sample()))
        assertTrue(csv.startsWith("id,job_id,url,depth,status"))
        assertTrue(csv.contains("\"A, \"\"quoted\"\" title\""))
    }

    @Test fun csvNeutralizesSpreadsheetFormulaPrefixes() {
        val formulaValues = listOf("=1+1", " +SUM(A1:A2)", "-2+3", "@SUM(1,2)")
        formulaValues.forEach { value ->
            val csv = CrawlExportFormatter.csv(listOf(sample().copy(pageTitle = value)))
            assertTrue("Formula prefix was not neutralized: $value", csv.contains("\"'$value\""))
        }
    }

    @Test fun emptyExportsRemainValid() {
        assertEquals("[]", CrawlExportFormatter.json(emptyList()))
        assertTrue(CrawlExportFormatter.csv(emptyList()).endsWith("\n"))
    }
}
