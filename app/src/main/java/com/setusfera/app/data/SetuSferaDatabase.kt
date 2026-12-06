package com.setusfera.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [ExtractionRunEntity::class, SelectorProfileEntity::class],
    version = 2,
    exportSchema = false
)
abstract class SetuSferaDatabase : RoomDatabase() {
    abstract fun extractionRunDao(): ExtractionRunDao
    abstract fun selectorProfileDao(): SelectorProfileDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE selector_profiles ADD COLUMN structuredDefinitions TEXT")
                db.execSQL("ALTER TABLE extraction_runs ADD COLUMN structuredResultsJson TEXT")
                db.execSQL("ALTER TABLE extraction_runs ADD COLUMN extractionType TEXT NOT NULL DEFAULT 'simple'")
            }
        }
        @Volatile private var instance: SetuSferaDatabase? = null

        fun get(context: Context): SetuSferaDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SetuSferaDatabase::class.java,
                    "setusfera-local.db"
                ).addMigrations(MIGRATION_1_2).build().also { instance = it }
            }
    }
}
