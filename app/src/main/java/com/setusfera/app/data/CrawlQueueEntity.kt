package com.setusfera.app.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "crawl_queue",
    foreignKeys = [
        ForeignKey(
            entity = CrawlJobEntity::class,
            parentColumns = ["jobId"],
            childColumns = ["jobId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["jobId", "url"], unique = true),
        Index(value = ["jobId", "status", "depth", "id"])
    ]
)
data class CrawlQueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jobId: String,
    val url: String,
    val depth: Int,
    val status: String = CrawlQueueStatus.PENDING,
    val httpStatus: Int? = null,
    val pageTitle: String? = null,
    val linksDiscovered: Int = 0,
    val errorMessage: String? = null,
    @ColumnInfo(defaultValue = "'[]'") val extractedLinksJson: String = "[]",
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)
