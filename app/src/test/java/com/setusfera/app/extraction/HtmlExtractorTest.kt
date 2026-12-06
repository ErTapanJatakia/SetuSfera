package com.setusfera.app.extraction

import org.junit.Assert.assertEquals
import org.junit.Test

class HtmlExtractorTest {
    private val html = """
        <html><head><title>Example Page</title></head>
        <body><main><h1>Welcome</h1><p class="item">First result</p>
        <p class="item">Second result</p></main></body></html>
    """.trimIndent()

    @Test fun extractsMultipleCssMatchesInDocumentOrder() {
        assertEquals(listOf("First result", "Second result"), HtmlExtractor.extractText(html, "p.item"))
    }

    @Test fun readsPageTitle() {
        assertEquals("Example Page", HtmlExtractor.pageTitle(html))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsBlankSelector() {
        HtmlExtractor.extractText(html, " ")
    }
}
