package com.setusfera.app.extraction

import org.jsoup.Jsoup

object HtmlExtractor {
    fun extractText(html: String, cssSelector: String): List<String> {
        require(cssSelector.isNotBlank()) { "Enter a CSS selector." }
        val document = Jsoup.parse(html)
        return document.select(cssSelector).map { element ->
            element.text().trim()
        }.filter { it.isNotEmpty() }
    }

    fun pageTitle(html: String): String = Jsoup.parse(html).title().trim()
}
