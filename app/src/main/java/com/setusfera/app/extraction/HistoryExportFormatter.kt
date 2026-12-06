package com.setusfera.app.extraction

import com.setusfera.app.data.ExtractionRunEntity

object HistoryExportFormatter {
    fun json(runs: List<ExtractionRunEntity>): String {
        if (runs.isEmpty()) return "[]"
        return runs.joinToString(prefix = "[\\n", postfix = "\\n]\\n", separator = ",\\n") { recordJson(it) }
    }

    fun jsonl(runs: List<ExtractionRunEntity>): String =
        runs.joinToString(separator = "\\n", postfix = if (runs.isEmpty()) "" else "\\n") { recordJson(it) }

    fun csv(runs: List<ExtractionRunEntity>): String = buildString {
        append("id,source_url,page_title,selector,http_status,created_at,extraction_type,results_json,structured_results_json\\r\\n")
        runs.forEach { run ->
            val fields = listOf(
                run.id.toString(), run.sourceUrl, run.pageTitle, run.selector,
                run.httpStatus.takeIf { it > 0 }?.toString().orEmpty(),
                run.createdAt.toString(), run.extractionType, run.resultsJson,
                run.structuredResultsJson.orEmpty()
            )
            append(fields.joinToString(",") { csvCell(it) }).append("\\r\\n")
        }
    }

    fun xml(runs: List<ExtractionRunEntity>): String = buildString {
        append("<?xml version=\\\"1.0\\\" encoding=\\\"UTF-8\\\"?>\\n<extractions>\\n")
        runs.forEach { run ->
            append("  <extraction id=\\\"").append(run.id).append("\\">\\n")
            append("    <sourceUrl>").append(xmlEscape(run.sourceUrl)).append("</sourceUrl>\\n")
            append("    <pageTitle>").append(xmlEscape(run.pageTitle)).append("</pageTitle>\\n")
            append("    <selector>").append(xmlEscape(run.selector)).append("</selector>\\n")
            append("    <httpStatus>").append(run.httpStatus.takeIf { it > 0 } ?: "").append("</httpStatus>\\n")
            append("    <createdAt>").append(run.createdAt).append("</createdAt>\\n")
            append("    <extractionType>").append(xmlEscape(run.extractionType)).append("</extractionType>\\n")
            append("    <resultsJson>").append(xmlEscape(run.resultsJson)).append("</resultsJson>\\n")
            run.structuredResultsJson?.let { append("    <structuredResultsJson>").append(xmlEscape(it)).append("</structuredResultsJson>\\n") }
            append("  </extraction>\\n")
        }
        append("</extractions>\\n")
    }

    private fun recordJson(run: ExtractionRunEntity): String {
        val results = run.resultsJson.takeIf { it.isNotBlank() } ?: "[]"
        val status = run.httpStatus.takeIf { it > 0 }?.toString() ?: "null"
        return """{"id":${run.id},"sourceUrl":"${jsonEscape(run.sourceUrl)}","pageTitle":"${jsonEscape(run.pageTitle)}","selector":"${jsonEscape(run.selector)}","httpStatus":${status},"createdAt":${run.createdAt},"extractionType":"${jsonEscape(run.extractionType)}","results":${results},"structuredResults":${run.structuredResultsJson ?: "null"}}"""
    }

    private fun jsonEscape(value: String): String = buildString {
        value.forEach { char ->
            when (char) {
                '\\\\' -> append("\\\\\\\\")
                '"' -> append("\\\\\"")
                '\\n' -> append("\\\\n")
                '\\r' -> append("\\\\r")
                '\\t' -> append("\\\\t")
                else -> if (char.code < 0x20) append("\\\\u%04x".format(char.code)) else append(char)
            }
        }
    }

    private fun csvCell(value: String): String = "\\\"" + value.replace("\\\"", "\\\"\\\"") + "\\\""
    private fun xmlEscape(value: String): String = value.replace("&", "&amp;").replace("<", "&lt;")
        .replace(">", "&gt;").replace("\\\"", "&quot;").replace("'", "&apos;")
}
