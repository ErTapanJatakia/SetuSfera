package com.setusfera.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "crawl_jobs",
    indices = [Index(value = ["status"]), Index(value = ["createdAt"])]
)
data class CrawlJobEntity(
    @PrimaryKey val jobId: String,
    val startUrl: String,
    val allowedHost: String,
    val maxDepth: Int,
    val maxPages: Int,
    val requestDelayMs: Long,
    val status: String = CrawlJobStatus.QUEUED,
    val pagesVisited: Int = 0,
    val pagesFailed: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

object CrawlJobStatus {
    const val QUEUED = "QUEUED"
    const val RUNNING = "RUNNING"
    const val PAUSED = "PAUSED"
    const val COMPLETED = "COMPLETED"
    const val FAILED = "FAILED"
    const val CANCELLED = "CANCELLED"
}

object CrawlQueueStatus {
    const val PENDING = "PENDING"
    const val IN_PROGRESS = "IN_PROGRESS"
    const val DONE = "DONE"
    const val FAILED = "FAILED"
    const val BLOCKED = "BLOCKED"
}
