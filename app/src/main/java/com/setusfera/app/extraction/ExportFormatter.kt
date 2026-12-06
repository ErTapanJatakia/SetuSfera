package com.setusfera.app.extraction

import org.json.JSONArray
import org.json.JSONObject

object ExportFormatter {
    fun json(values: List<String>): String = JSONArray(values).toString(2)

    fun jsonl(values: List<String>): String = values.joinToString("\n", postfix = if (values.isEmpty()) "" else "\n") {
        JSONObject().put("value", it).toString()
    }

    fun csv(values: List<String>): String = buildString {
        append("value\r\n")
        values.forEach { value -> append('"').append(value.split('"').joinToString("\"\"")).append('"').append("\r\n") }
    }

    fun xml(values: List<String>): String = buildString {
        append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<items>\n")
        values.forEach { append("  <item>").append(escapeXml(it)).append("</item>\n") }
        append("</items>\n")
    }

    private fun escapeXml(value: String): String = value.replace("&", "&amp;")
        .replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&apos;")
}