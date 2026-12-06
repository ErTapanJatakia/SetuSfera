package com.setusfera.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ExtractionRunEntity::class, SelectorProfileEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SetuSferaDatabase : RoomDatabase() {
    abstract fun extractionRunDao(): ExtractionRunDao
    abstract fun selectorProfileDao(): SelectorProfileDao

    companion object {
        @Volatile private var instance: SetuSferaDatabase? = null

        fun get(context: Context): SetuSferaDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SetuSferaDatabase::class.java,
                    "setusfera-local.db"
                ).build().also { instance = it }
            }
    }
}
