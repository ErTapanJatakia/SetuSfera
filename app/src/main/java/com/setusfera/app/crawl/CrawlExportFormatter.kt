package com.setusfera.app.crawl

import com.setusfera.app.data.CrawlQueueEntity

/** Stable, portable exports for the locally persisted crawl queue and page outcomes. */
object CrawlExportFormatter {
    fun json(items: List<CrawlQueueEntity>): String = items.joinToString(
        prefix = "[",
        postfix = "]",
        separator = ",\n"
    ) { item ->
        val links = normalizeJsonArray(item.extractedLinksJson)
        buildString {
            append("{\n")
            append("  \"id\": ").append(item.id).append(",\n")
            append("  \"jobId\": ").append(jsonString(item.jobId)).append(",\n")
            append("  \"url\": ").append(jsonString(item.url)).append(",\n")
            append("  \"depth\": ").append(item.depth).append(",\n")
            append("  \"status\": ").append(jsonString(item.status)).append(",\n")
            append("  \"httpStatus\": ").append(item.httpStatus?.toString() ?: "null").append(",\n")
            append("  \"pageTitle\": ").append(item.pageTitle?.let(::jsonString) ?: "null").append(",\n")
            append("  \"linksDiscovered\": ").append(item.linksDiscovered).append(",\n")
            append("  \"errorMessage\": ").append(item.errorMessage?.let(::jsonString) ?: "null").append(",\n")
            append("  \"discoveredLinks\": ").append(links).append(",\n")
            append("  \"createdAt\": ").append(item.createdAt).append(",\n")
            append("  \"completedAt\": ").append(item.completedAt?.toString() ?: "null").append("\n")
            append("}")
        }
    }

    fun csv(items: List<CrawlQueueEntity>): String = buildString {
        appendLine("id,job_id,url,depth,status,http_status,page_title,links_discovered,error_message,discovered_links_json,created_at,completed_at")
        items.forEach { item ->
            val fields = listOf(
                item.id.toString(), item.jobId, item.url, item.depth.toString(), item.status,
                item.httpStatus?.toString().orEmpty(), item.pageTitle.orEmpty(),
                item.linksDiscovered.toString(), item.errorMessage.orEmpty(),
                normalizeJsonArray(item.extractedLinksJson),
                item.createdAt.toString(), item.completedAt?.toString().orEmpty()
            )
            appendLine(fields.joinToString(",") { csvCell(it) })
        }
    }

    private fun normalizeJsonArray(value: String): String {
        val candidate = value.trim()
        return if (candidate.startsWith("[") && candidate.endsWith("]")) candidate else "[]"
    }

    private fun jsonString(value: String): String = buildString {
        append('"')
        value.forEach { character ->
            when (character) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\b' -> append("\\b")
                '\u000C' -> append("\\f")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> if (character.code < 0x20) {
                    append("\\u")
                    append(character.code.toString(16).padStart(4, '0'))
                } else append(character)
            }
        }
        append('"')
    }

    /**
     * Quote every cell and neutralize spreadsheet formula prefixes in untrusted text.
     * This keeps exported crawl content from executing as a formula when opened in a
     * spreadsheet application.
     */
    private fun csvCell(value: String): String {
        val firstMeaningful = value.firstOrNull { !it.isWhitespace() }
        val safeValue = if (firstMeaningful in setOf('=', '+', '-', '@')) "'$value" else value
        return "\"" + safeValue.replace("\"", "\"\"") + "\""
    }
}
