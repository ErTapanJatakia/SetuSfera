package com.setusfera.app.extraction

import org.junit.Assert.assertEquals
import org.junit.Test

class HtmlExtractorTest {
    private val html = """
        <html><head><title>Example Page</title></head>
        <body><main><h1>Welcome</h1><p class="item" data-id="A1">First result</p>
        <p class="item" data-id="B2">Second result</p></main></body></html>
    """.trimIndent()

    @Test fun extractsMultipleCssMatchesInDocumentOrder() {
        assertEquals(listOf("First result", "Second result"), HtmlExtractor.extractText(html, "p.item"))
    }
    @Test fun readsPageTitle() { assertEquals("Example Page", HtmlExtractor.pageTitle(html)) }
    @Test fun extractsAttributes() {
        assertEquals(listOf("A1", "B2"), HtmlExtractor.extractValues(html, "p.item", "attribute", "data-id"))
    }
    @Test fun appliesRegexReplacement() {
        assertEquals(listOf("First", "Second"), HtmlExtractor.extractValues(html, "p.item", regexPattern = " result", replacement = ""))
    }
    @Test(expected = IllegalArgumentException::class)
    fun rejectsBlankSelector() { HtmlExtractor.extractText(html, " ") }
    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnsupportedMode() { HtmlExtractor.extractValues(html, "p", mode = "xpath") }
}