package com.setusfera.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ExtractionRunEntity::class,
        SelectorProfileEntity::class,
        CrawlJobEntity::class,
        CrawlQueueEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class SetuSferaDatabase : RoomDatabase() {
    abstract fun extractionRunDao(): ExtractionRunDao
    abstract fun selectorProfileDao(): SelectorProfileDao
    abstract fun crawlJobDao(): CrawlJobDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE selector_profiles ADD COLUMN structuredDefinitions TEXT")
                db.execSQL("ALTER TABLE extraction_runs ADD COLUMN structuredResultsJson TEXT")
                db.execSQL("ALTER TABLE extraction_runs ADD COLUMN extractionType TEXT NOT NULL DEFAULT 'simple'")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS crawl_jobs (
                        jobId TEXT NOT NULL,
                        startUrl TEXT NOT NULL,
                        allowedHost TEXT NOT NULL,
                        maxDepth INTEGER NOT NULL,
                        maxPages INTEGER NOT NULL,
                        requestDelayMs INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        pagesVisited INTEGER NOT NULL,
                        pagesFailed INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        PRIMARY KEY(jobId)
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_crawl_jobs_status ON crawl_jobs(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_crawl_jobs_createdAt ON crawl_jobs(createdAt)")
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS crawl_queue (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        jobId TEXT NOT NULL,
                        url TEXT NOT NULL,
                        depth INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        httpStatus INTEGER,
                        pageTitle TEXT,
                        linksDiscovered INTEGER NOT NULL,
                        errorMessage TEXT,
                        createdAt INTEGER NOT NULL,
                        completedAt INTEGER,
                        FOREIGN KEY(jobId) REFERENCES crawl_jobs(jobId)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_crawl_queue_jobId_url ON crawl_queue(jobId, url)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_crawl_queue_jobId_status_depth_id ON crawl_queue(jobId, status, depth, id)")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE crawl_queue ADD COLUMN extractedLinksJson TEXT NOT NULL DEFAULT '[]'")
            }
        }

        @Volatile private var instance: SetuSferaDatabase? = null

        fun get(context: Context): SetuSferaDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SetuSferaDatabase::class.java,
                    "setusfera-local.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build().also { instance = it }
            }
    }
}
