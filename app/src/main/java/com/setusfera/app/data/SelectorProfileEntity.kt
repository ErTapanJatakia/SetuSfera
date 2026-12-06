package com.setusfera.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "selector_profiles", indices = [Index(value = ["name"], unique = true)])
data class SelectorProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val selector: String,
    val structuredDefinitions: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
