package com.setusfera.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CrawlJobDao {
    @Insert
    suspend fun insertJob(job: CrawlJobEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun enqueue(item: CrawlQueueEntity): Long

    @Transaction
    suspend fun createJob(job: CrawlJobEntity, firstPage: CrawlQueueEntity) {
        insertJob(job)
        enqueue(firstPage)
    }

    @Query("SELECT * FROM crawl_jobs WHERE jobId = :jobId")
    suspend fun getJob(jobId: String): CrawlJobEntity?

    @Query("SELECT * FROM crawl_jobs ORDER BY createdAt DESC")
    fun observeJobs(): Flow<List<CrawlJobEntity>>

    @Query("SELECT * FROM crawl_queue WHERE jobId = :jobId ORDER BY depth ASC, id ASC")
    fun observeQueue(jobId: String): Flow<List<CrawlQueueEntity>>

    @Query("SELECT * FROM crawl_queue WHERE jobId = :jobId AND status = 'PENDING' ORDER BY depth ASC, id ASC LIMIT 1")
    suspend fun nextPending(jobId: String): CrawlQueueEntity?

    @Query("SELECT url FROM crawl_queue WHERE jobId = :jobId")
    suspend fun allQueuedUrls(jobId: String): List<String>

    @Query("""
        UPDATE crawl_queue
        SET status = 'IN_PROGRESS', httpStatus = NULL, pageTitle = NULL,
            linksDiscovered = 0, errorMessage = NULL, extractedLinksJson = '[]',
            completedAt = NULL
        WHERE id = :id AND status = 'PENDING'
    """)
    suspend fun markInProgress(id: Long): Int

    @Query("""
        UPDATE crawl_queue
        SET status = :status, httpStatus = :httpStatus, pageTitle = :pageTitle,
            linksDiscovered = :linksDiscovered, errorMessage = :errorMessage,
            extractedLinksJson = :extractedLinksJson, completedAt = :completedAt
        WHERE id = :id
    """)
    suspend fun finishQueueItem(
        id: Long,
        status: String,
        httpStatus: Int?,
        pageTitle: String?,
        linksDiscovered: Int,
        errorMessage: String?,
        extractedLinksJson: String = "[]",
        completedAt: Long? = System.currentTimeMillis()
    )

    /**
     * Persists a terminal page outcome and its job counters atomically.
     * A process death can therefore never leave a DONE/FAILED page uncounted.
     */
    @Transaction
    suspend fun finishQueueItemAndRecordVisit(
        id: Long,
        jobId: String,
        status: String,
        httpStatus: Int?,
        pageTitle: String?,
        linksDiscovered: Int,
        errorMessage: String?,
        extractedLinksJson: String = "[]",
        failed: Int
    ) {
        finishQueueItem(
            id = id,
            status = status,
            httpStatus = httpStatus,
            pageTitle = pageTitle,
            linksDiscovered = linksDiscovered,
            errorMessage = errorMessage,
            extractedLinksJson = extractedLinksJson
        )
        recordVisit(jobId, failed)
    }

    @Query("""
        UPDATE crawl_jobs
        SET pagesVisited = pagesVisited + 1,
            pagesFailed = pagesFailed + :failed,
            updatedAt = :updatedAt
        WHERE jobId = :jobId
    """)
    suspend fun recordVisit(jobId: String, failed: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE crawl_jobs SET status = :status, updatedAt = :updatedAt WHERE jobId = :jobId")
    suspend fun updateStatus(jobId: String, status: String, updatedAt: Long = System.currentTimeMillis())

    /**
     * Worker-owned transitions are conditional so a stale worker cannot
     * overwrite a user pause or cancellation with RUNNING/QUEUED/COMPLETED.
     */
    @Query("""
        UPDATE crawl_jobs SET status = 'RUNNING', updatedAt = :updatedAt
        WHERE jobId = :jobId AND status IN ('QUEUED', 'RUNNING')
    """)
    suspend fun startIfRunnable(jobId: String, updatedAt: Long = System.currentTimeMillis()): Int

    @Query("""
        UPDATE crawl_jobs SET status = 'QUEUED', updatedAt = :updatedAt
        WHERE jobId = :jobId AND status = 'RUNNING'
    """)
    suspend fun requeueIfRunning(jobId: String, updatedAt: Long = System.currentTimeMillis()): Int

    @Query("""
        UPDATE crawl_jobs SET status = 'COMPLETED', updatedAt = :updatedAt
        WHERE jobId = :jobId AND status = 'RUNNING'
    """)
    suspend fun completeIfRunning(jobId: String, updatedAt: Long = System.currentTimeMillis()): Int

    @Query("""
        UPDATE crawl_jobs SET status = 'FAILED', updatedAt = :updatedAt
        WHERE jobId = :jobId AND status = 'RUNNING'
    """)
    suspend fun failIfRunning(jobId: String, updatedAt: Long = System.currentTimeMillis()): Int

    /** User transitions also use compare-and-set semantics. */
    @Query("""
        UPDATE crawl_jobs SET status = 'PAUSED', updatedAt = :updatedAt
        WHERE jobId = :jobId AND status IN ('QUEUED', 'RUNNING')
    """)
    suspend fun pauseIfActive(jobId: String, updatedAt: Long = System.currentTimeMillis()): Int

    @Query("""
        UPDATE crawl_jobs SET status = 'CANCELLED', updatedAt = :updatedAt
        WHERE jobId = :jobId AND status NOT IN ('COMPLETED', 'CANCELLED')
    """)
    suspend fun cancelUnlessTerminal(jobId: String, updatedAt: Long = System.currentTimeMillis()): Int

    @Query("""
        UPDATE crawl_jobs SET status = 'QUEUED', updatedAt = :updatedAt
        WHERE jobId = :jobId AND status IN ('PAUSED', 'FAILED', 'QUEUED')
    """)
    suspend fun queueForResume(jobId: String, updatedAt: Long = System.currentTimeMillis()): Int

    @Query("UPDATE crawl_queue SET status = 'PENDING', completedAt = NULL WHERE jobId = :jobId AND status = 'IN_PROGRESS'")
    suspend fun recoverInProgress(jobId: String): Int

    @Query("SELECT COUNT(*) FROM crawl_queue WHERE jobId = :jobId AND status = 'PENDING'")
    suspend fun pendingCount(jobId: String): Int

    @Query("SELECT COUNT(*) FROM crawl_queue WHERE jobId = :jobId")
    suspend fun queueCount(jobId: String): Int

    @Query("DELETE FROM crawl_jobs WHERE jobId = :jobId")
    suspend fun deleteJob(jobId: String)
}
