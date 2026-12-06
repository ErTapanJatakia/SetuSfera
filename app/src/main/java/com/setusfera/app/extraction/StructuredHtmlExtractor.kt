package com.setusfera.app.extraction

/**
 * A reusable, deterministic field-mapping layer over the existing CSS extraction engine.
 *
 * Definition syntax (one field per line):
 *   field_name | CSS selector
 *   field_name | CSS selector | text
 *   field_name | CSS selector | attribute | attribute_name
 *
 * Blank lines and lines beginning with # are ignored.
 */
data class ExtractionField(
    val name: String,
    val selector: String,
    val mode: String = "text",
    val attributeName: String = ""
)

object StructuredHtmlExtractor {
    fun parseDefinitions(source: String): List<ExtractionField> {
        val fields = source.lineSequence().mapIndexedNotNull { index, raw ->
            val line = raw.trim()
            if (line.isEmpty() || line.startsWith("#")) return@mapIndexedNotNull null
            val parts = line.split("|").map(String::trim)
            require(parts.size in 2..4) {
                "Line ${index + 1}: use name | selector [| text] or name | selector | attribute | attribute_name."
            }
            val name = parts[0]
            val selector = parts[1]
            require(name.matches(Regex("[A-Za-z][A-Za-z0-9_-]{0,63}"))) {
                "Line ${index + 1}: field names must start with a letter and contain only letters, digits, _ or -."
            }
            require(selector.isNotBlank()) { "Line ${index + 1}: CSS selector cannot be blank." }
            val mode = if (parts.size >= 3) parts[2].lowercase() else "text"
            require(mode == "text" || mode == "attribute") {
                "Line ${index + 1}: mode must be text or attribute."
            }
            val attribute = if (parts.size == 4) parts[3] else ""
            require(mode != "attribute" || attribute.isNotBlank()) {
                "Line ${index + 1}: attribute mode requires an attribute name."
            }
            require(mode != "text" || parts.size < 4) {
                "Line ${index + 1}: text mode does not accept an attribute name."
            }
            ExtractionField(name, selector, mode, attribute)
        }.toList()

        require(fields.isNotEmpty()) { "Add at least one field definition." }
        val duplicate = fields.groupBy { it.name }.entries.firstOrNull { it.value.size > 1 }?.key
        require(duplicate == null) { "Duplicate field name: $duplicate." }
        return fields
    }

    fun extract(html: String, fields: List<ExtractionField>): Map<String, List<String>> {
        require(fields.isNotEmpty()) { "Add at least one field definition." }
        val duplicate = fields.groupBy { it.name }.entries.firstOrNull { it.value.size > 1 }?.key
        require(duplicate == null) { "Duplicate field name: $duplicate." }
        return fields.associateTo(LinkedHashMap()) { field ->
            require(field.name.isNotBlank()) { "Field name cannot be blank." }
            val values = HtmlExtractor.extractValues(
                html = html,
                cssSelector = field.selector,
                mode = field.mode,
                attributeName = field.attributeName
            )
            field.name to values
        }
    }

    fun extractFromDefinitions(html: String, source: String): Map<String, List<String>> =
        extract(html, parseDefinitions(source))
}
