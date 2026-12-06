package com.setusfera.app.extraction

import org.jsoup.Jsoup

object HtmlExtractor {
    fun extractText(html: String, cssSelector: String): List<String> {
        require(cssSelector.isNotBlank()) { "Enter a CSS selector." }
        return Jsoup.parse(html).select(cssSelector).map { it.text().trim() }.filter { it.isNotEmpty() }
    }

    fun extractValues(
        html: String,
        cssSelector: String,
        mode: String = "text",
        attributeName: String = "href",
        regexPattern: String = "",
        replacement: String = ""
    ): List<String> {
        require(cssSelector.isNotBlank()) { "Enter a CSS selector." }
        require(mode == "text" || mode == "attribute") { "Unsupported extraction mode." }
        if (mode == "attribute") require(attributeName.isNotBlank()) { "Enter an attribute name." }
        val regex = if (regexPattern.isBlank()) null else Regex(regexPattern)
        return Jsoup.parse(html).select(cssSelector).map { element ->
            val raw = if (mode == "attribute") element.attr(attributeName).trim() else element.text().trim()
            if (regex == null) raw else regex.replace(raw, replacement)
        }.filter { it.isNotEmpty() }
    }

    fun pageTitle(html: String): String = Jsoup.parse(html).title().trim()
}