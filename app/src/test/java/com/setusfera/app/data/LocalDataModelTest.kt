package com.setusfera.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalDataModelTest {
    @Test
    fun extractionRunPreservesSourceAndSelectorMetadata() {
        val run = ExtractionRunEntity(
            sourceUrl = "https://example.org/catalog",
            pageTitle = "Catalog",
            selector = "article h2",
            httpStatus = 200,
            resultsJson = "[\"Item A\",\"Item B\"]",
            createdAt = 1234L
        )
        assertEquals("https://example.org/catalog", run.sourceUrl)
        assertEquals("article h2", run.selector)
        assertEquals(200, run.httpStatus)
        assertEquals(1234L, run.createdAt)
    }

    @Test
    fun selectorProfilePreservesNameAndSelector() {
        val profile = SelectorProfileEntity(name = "Product headings", selector = "h1.product")
        assertEquals("Product headings", profile.name)
        assertEquals("h1.product", profile.selector)
        assertTrue(profile.createdAt > 0)
    }
}
