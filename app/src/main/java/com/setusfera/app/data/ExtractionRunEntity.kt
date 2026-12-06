package com.setusfera.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "extraction_runs",
    indices = [Index(value = ["createdAt"]), Index(value = ["sourceUrl", "selector"])]
)
data class ExtractionRunEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceUrl: String,
    val pageTitle: String,
    val selector: String,
    val httpStatus: Int,
    val resultsJson: String,
    val structuredResultsJson: String? = null,
    val extractionType: String = "simple",
    val createdAt: Long = System.currentTimeMillis()
)
