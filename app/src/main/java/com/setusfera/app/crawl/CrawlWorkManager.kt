package com.setusfera.app.crawl

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.setusfera.app.data.CrawlJobEntity
import com.setusfera.app.data.CrawlJobStatus
import com.setusfera.app.data.CrawlQueueEntity
import com.setusfera.app.data.SetuSferaDatabase
import com.setusfera.app.extraction.UrlPolicy
import java.net.URI
import java.util.UUID
import java.util.concurrent.TimeUnit

object CrawlWorkManager {
    suspend fun createAndStart(
        context: Context,
        database: SetuSferaDatabase,
        startUrl: String,
        maxDepth: Int,
        maxPages: Int,
        requestDelayMs: Long
    ): String {
        val normalized = UrlPolicy.normalizeAndValidate(startUrl).getOrThrow()
        require(maxDepth in 0..10) { "Maximum depth must be between 0 and 10." }
        require(maxPages in 1..500) { "Maximum pages must be between 1 and 500." }
        require(requestDelayMs in 500L..30_000L) { "Request delay must be between 500 ms and 30 seconds." }
        val host = URI(normalized).host ?: error("The start URL has no valid host.")
        val id = UUID.randomUUID().toString()
        database.crawlJobDao().createJob(
            CrawlJobEntity(
                jobId = id,
                startUrl = normalized,
                allowedHost = host,
                maxDepth = maxDepth,
                maxPages = maxPages,
                requestDelayMs = requestDelayMs
            ),
            CrawlQueueEntity(jobId = id, url = normalized, depth = 0)
        )
        enqueue(context, id, ExistingWorkPolicy.KEEP)
        return id
    }

    suspend fun pause(context: Context, database: SetuSferaDatabase, jobId: String) {
        database.crawlJobDao().updateStatus(jobId, CrawlJobStatus.PAUSED)
        WorkManager.getInstance(context).cancelUniqueWork(workName(jobId))
    }

    suspend fun resume(context: Context, database: SetuSferaDatabase, jobId: String) {
        val dao = database.crawlJobDao()
        val job = dao.getJob(jobId) ?: return
        if (job.status == CrawlJobStatus.COMPLETED || job.status == CrawlJobStatus.CANCELLED) return
        dao.recoverInProgress(jobId)
        dao.updateStatus(jobId, CrawlJobStatus.QUEUED)
        enqueue(context, jobId, ExistingWorkPolicy.REPLACE)
    }

    suspend fun cancel(context: Context, database: SetuSferaDatabase, jobId: String) {
        database.crawlJobDao().updateStatus(jobId, CrawlJobStatus.CANCELLED)
        WorkManager.getInstance(context).cancelUniqueWork(workName(jobId))
    }

    private fun enqueue(context: Context, jobId: String, policy: ExistingWorkPolicy) {
        val request = OneTimeWorkRequestBuilder<CrawlWorker>()
            .setInputData(workDataOf(CrawlWorker.KEY_JOB_ID to jobId))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(workName(jobId), policy, request)
    }

    private fun workName(jobId: String) = "setusfera-crawl-$jobId"
}
