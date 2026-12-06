package com.setusfera.app.extraction

import com.setusfera.app.data.ExtractionRunEntity
import org.junit.Assert.assertTrue
import org.junit.Test

class HistoryExportFormatterTest {
    private val records = listOf(
        ExtractionRunEntity(1, "https://example.org/a?x=1&y=2", "A \"title\"", "h1", 200,
            "[\"one\",\"two\"]", 1000L)
    )

    @Test fun jsonIncludesRecordMetadataAndResults() {
        val output = HistoryExportFormatter.json(records)
        assertTrue(output.contains("\"sourceUrl\":\"https://example.org/a?x=1&y=2\""))
        assertTrue(output.contains("\"results\":[\"one\",\"two\"]"))
        assertTrue(output.contains("A \\\"title\\\""))
    }

    @Test fun csvEscapesQuotesAndIncludesAllFields() {
        val output = HistoryExportFormatter.csv(records)
        assertTrue(output.contains("\"A \"\"title\"\"\""))
        assertTrue(output.contains("https://example.org/a?x=1&y=2"))
    }

    @Test fun xmlEscapesMarkupCharacters() {
        val output = HistoryExportFormatter.xml(records)
        assertTrue(output.contains("x=1&amp;y=2"))
        assertTrue(output.contains("A &quot;title&quot;"))
    }

    @Test fun emptyHistoryProducesValidEmptyContainers() {
        assertTrue(HistoryExportFormatter.json(emptyList()).trim() == "[]")
        assertTrue(HistoryExportFormatter.xml(emptyList()).contains("<extractions>"))
    }

    @Test fun structuredResultsAndExtractionTypeAreExported() {
        val structured = records.single().copy(
            extractionType = "structured",
            structuredResultsJson = """{"title":["Example"]}"""
        )
        val json = HistoryExportFormatter.json(listOf(structured))
        assertTrue(json.contains(""""extractionType":"structured""""))
        assertTrue(json.contains(""""structuredResults":{"title":["Example"]}"""))
        val csv = HistoryExportFormatter.csv(listOf(structured))
        assertTrue(csv.contains("structured"))
        assertTrue(csv.contains("title"))
        val xml = HistoryExportFormatter.xml(listOf(structured))
        assertTrue(xml.contains("<structuredResultsJson>"))
    }


    @Test fun dynamicRenderExportsUnknownHttpStatusWithoutInventingAResponseCode() {
        val dynamic = records.single().copy(httpStatus = 0)
        val json = HistoryExportFormatter.json(listOf(dynamic))
        assertTrue(json.contains(""""httpStatus":null"""))
        val csv = HistoryExportFormatter.csv(listOf(dynamic))
        val row = csv.split("\r\n").drop(1).first()
        assertTrue(row.split(",")[4] == "\"\"")
        val xml = HistoryExportFormatter.xml(listOf(dynamic))
        assertTrue(xml.contains("<httpStatus></httpStatus>"))
    }

    @Test fun blankResultsAreExportedAsAnEmptyArray() {
        val record = records.single().copy(resultsJson = " ")
        assertTrue(HistoryExportFormatter.json(listOf(record)).contains("\"results\":[]"))
    }
}
