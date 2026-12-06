package com.setusfera.app.extraction

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class StructuredHtmlExtractorTest {
    private val html = """
        <html><body>
          <h1>Example</h1>
          <article><a href="/one">First</a><a href="/two">Second</a></article>
          <span class="price">₹10</span><span class="price">₹20</span>
        </body></html>
    """.trimIndent()

    @Test fun parsesTextAndAttributeDefinitions() {
        val fields = StructuredHtmlExtractor.parseDefinitions(
            "# product fields\ntitle | h1\nlinks | article a | text\nurls | article a | attribute | href"
        )
        assertEquals(3, fields.size)
        assertEquals("href", fields.last().attributeName)
    }

    @Test fun extractsMultipleNamedFieldsInDefinitionOrder() {
        val result = StructuredHtmlExtractor.extractFromDefinitions(
            html, "title | h1\nprices | .price\nlinks | a | attribute | href"
        )
        assertEquals(listOf("Example"), result["title"])
        assertEquals(listOf("₹10", "₹20"), result["prices"])
        assertEquals(listOf("/one", "/two"), result["links"])
        assertEquals(listOf("title", "prices", "links"), result.keys.toList())
    }

    @Test fun ignoresBlankLinesAndComments() {
        val fields = StructuredHtmlExtractor.parseDefinitions("\n# heading\ntitle | h1\n  ")
        assertEquals(1, fields.size)
    }

    @Test fun rejectsDuplicateNames() {
        assertThrows(IllegalArgumentException::class.java) {
            StructuredHtmlExtractor.parseDefinitions("title | h1\ntitle | h2")
        }
    }

    @Test fun rejectsInvalidModeAndMissingAttribute() {
        assertThrows(IllegalArgumentException::class.java) {
            StructuredHtmlExtractor.parseDefinitions("title | h1 | xpath")
        }
        assertThrows(IllegalArgumentException::class.java) {
            StructuredHtmlExtractor.parseDefinitions("link | a | attribute")
        }
    }

    @Test fun rejectsEmptyDefinitions() {
        assertThrows(IllegalArgumentException::class.java) {
            StructuredHtmlExtractor.parseDefinitions("# no fields yet")
        }
    }
}
