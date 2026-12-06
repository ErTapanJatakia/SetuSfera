package com.setusfera.app.crawl

import com.setusfera.app.data.CrawlQueueEntity
import org.json.JSONArray
import org.json.JSONObject

/** Stable, portable exports for the locally persisted crawl queue and page outcomes. */
object CrawlExportFormatter {
    fun json(items: List<CrawlQueueEntity>): String = JSONArray().apply {
        items.forEach { item ->
            put(JSONObject().apply {
                put("id", item.id)
                put("jobId", item.jobId)
                put("url", item.url)
                put("depth", item.depth)
                put("status", item.status)
                put("httpStatus", item.httpStatus ?: JSONObject.NULL)
                put("pageTitle", item.pageTitle ?: JSONObject.NULL)
                put("linksDiscovered", item.linksDiscovered)
                put("errorMessage", item.errorMessage ?: JSONObject.NULL)
                put("discoveredLinks", runCatching { JSONArray(item.extractedLinksJson) }.getOrElse { JSONArray() })
                put("createdAt", item.createdAt)
                put("completedAt", item.completedAt ?: JSONObject.NULL)
            })
        }
    }.toString(2)

    fun csv(items: List<CrawlQueueEntity>): String = buildString {
        appendLine("id,job_id,url,depth,status,http_status,page_title,links_discovered,error_message,discovered_links_json,created_at,completed_at")
        items.forEach { item ->
            val fields = listOf(
                item.id.toString(), item.jobId, item.url, item.depth.toString(), item.status,
                item.httpStatus?.toString().orEmpty(), item.pageTitle.orEmpty(),
                item.linksDiscovered.toString(), item.errorMessage.orEmpty(),
                runCatching { JSONArray(item.extractedLinksJson).toString() }.getOrDefault("[]"),
                item.createdAt.toString(), item.completedAt?.toString().orEmpty()
            )
            appendLine(fields.joinToString(",") { csvCell(it) })
        }
    }

    private fun csvCell(value: String): String =
        "\"" + value.replace("\"", "\"\"") + "\""
}
