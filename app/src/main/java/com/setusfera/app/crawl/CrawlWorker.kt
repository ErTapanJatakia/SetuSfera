package com.setusfera.app.crawl

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.setusfera.app.data.CrawlJobStatus
import com.setusfera.app.data.CrawlQueueEntity
import com.setusfera.app.data.CrawlQueueStatus
import com.setusfera.app.data.SetuSferaDatabase
import com.setusfera.app.extraction.HtmlExtractor
import com.setusfera.app.extraction.HttpPageFetcher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.jsoup.Jsoup
import java.net.URI

/**
 * Single-host, robots-aware crawl worker.
 * Each invocation processes a bounded batch so WorkManager can checkpoint and
 * reschedule work without holding an unbounded foreground execution.
 */
class CrawlWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val jobId = inputData.getString(KEY_JOB_ID) ?: return Result.failure()
        val dao = SetuSferaDatabase.get(applicationContext).crawlJobDao()
        var job = dao.getJob(jobId) ?: return Result.failure()

        // Compare-and-set prevents a delayed worker from reviving a paused or
        // cancelled job. QUEUED and RUNNING are accepted for normal retries.
        if (dao.startIfRunnable(jobId) == 0) return Result.success()
        dao.recoverInProgress(jobId)
        job = dao.getJob(jobId) ?: return Result.failure()
        if (job.status != CrawlJobStatus.RUNNING) return Result.success()

        val robotsPolicy = try {
            RobotsTxtPolicy.parse(RobotsTxtFetcher().fetch(job.startUrl))
        } catch (cancelled: CancellationException) {
            dao.requeueIfRunning(jobId)
            return Result.success()
        } catch (interrupted: InterruptedException) {
            return if (dao.requeueIfRunning(jobId) > 0) Result.retry() else Result.success()
        } catch (_: Exception) {
            // Fail closed, but preserve the queue for an explicit retry/resume.
            dao.failIfRunning(jobId)
            return Result.failure()
        }

        val fetcher = HttpPageFetcher()
        val batchLimit = 8
        var processed = 0

        while (processed < batchLimit && !isStopped) {
            job = dao.getJob(jobId) ?: return Result.failure()
            if (job.status != CrawlJobStatus.RUNNING) return Result.success()
            if (job.pagesVisited >= job.maxPages) {
                dao.completeIfRunning(jobId)
                return Result.success()
            }

            val item = dao.nextPending(jobId) ?: break
            if (dao.markInProgress(item.id) == 0) continue

            // Re-read after claiming. If a user transition won the race,
            // release the row back to PENDING without changing job state.
            job = dao.getJob(jobId) ?: return Result.failure()
            if (job.status != CrawlJobStatus.RUNNING || isStopped) {
                dao.finishQueueItem(
                    id = item.id,
                    status = CrawlQueueStatus.PENDING,
                    httpStatus = null,
                    pageTitle = null,
                    linksDiscovered = 0,
                    errorMessage = null,
                    completedAt = null
                )
                return Result.success()
            }

            val path = runCatching {
                val uri = URI(item.url)
                uri.rawPath.ifBlank { "/" } + (uri.rawQuery?.let { "?$it" } ?: "")
            }.getOrDefault("/")
            if (!robotsPolicy.allows(path)) {
                dao.finishQueueItem(
                    id = item.id,
                    status = CrawlQueueStatus.BLOCKED,
                    httpStatus = null,
                    pageTitle = null,
                    linksDiscovered = 0,
                    errorMessage = "Blocked by robots.txt policy.",
                    extractedLinksJson = "[]"
                )
                processed++
                continue
            }

            try {
                val page = fetcher.fetch(item.url, allowedHost = job.allowedHost)
                val document = Jsoup.parse(page.html, page.finalUrl)
                val title = HtmlExtractor.pageTitle(page.html)
                val links = document.select("a[href]").map { it.attr("abs:href") }
                    .filter { it.isNotBlank() }
                val existing = dao.allQueuedUrls(jobId).toSet()
                val remaining = (job.maxPages - dao.queueCount(jobId)).coerceAtLeast(0)
                val candidates = if (remaining == 0) emptyList() else CrawlPlanner.plan(
                    baseUrl = page.finalUrl,
                    discoveredLinks = links,
                    currentDepth = item.depth,
                    maxDepth = job.maxDepth,
                    maxPages = remaining,
                    alreadyQueued = existing
                ).take(remaining)
                candidates.forEach { candidate ->
                    dao.enqueue(
                        CrawlQueueEntity(
                            jobId = jobId,
                            url = candidate.url,
                            depth = candidate.depth
                        )
                    )
                }
                dao.finishQueueItemAndRecordVisit(
                    id = item.id,
                    jobId = jobId,
                    status = CrawlQueueStatus.DONE,
                    httpStatus = page.statusCode,
                    pageTitle = title,
                    linksDiscovered = candidates.size,
                    errorMessage = null,
                    extractedLinksJson = JSONArray(candidates.map { it.url }).toString(),
                    failed = 0
                )
            } catch (cancelled: CancellationException) {
                dao.finishQueueItem(
                    id = item.id,
                    status = CrawlQueueStatus.PENDING,
                    httpStatus = null,
                    pageTitle = null,
                    linksDiscovered = 0,
                    errorMessage = "Cancelled; queued for recovery.",
                    completedAt = null
                )
                dao.requeueIfRunning(jobId)
                return Result.success()
            } catch (interrupted: InterruptedException) {
                dao.finishQueueItem(
                    id = item.id,
                    status = CrawlQueueStatus.PENDING,
                    httpStatus = null,
                    pageTitle = null,
                    linksDiscovered = 0,
                    errorMessage = "Interrupted; queued for recovery.",
                    completedAt = null
                )
                return if (dao.requeueIfRunning(jobId) > 0) Result.retry() else Result.success()
            } catch (error: Exception) {
                dao.finishQueueItemAndRecordVisit(
                    id = item.id,
                    jobId = jobId,
                    status = CrawlQueueStatus.FAILED,
                    httpStatus = null,
                    pageTitle = null,
                    linksDiscovered = 0,
                    errorMessage = error.message?.take(500) ?: "Page fetch failed.",
                    failed = 1
                )
            }

            processed++
            if (processed < batchLimit && job.requestDelayMs > 0) {
                delay(job.requestDelayMs.coerceIn(500L, 30_000L))
            }
        }

        job = dao.getJob(jobId) ?: return Result.failure()
        if (job.status != CrawlJobStatus.RUNNING) return Result.success()
        if (job.pagesVisited >= job.maxPages || dao.pendingCount(jobId) == 0) {
            dao.completeIfRunning(jobId)
            return Result.success()
        }

        // Only this worker may move RUNNING back to QUEUED. A pause/cancel
        // arriving after the preceding read therefore remains authoritative.
        return if (dao.requeueIfRunning(jobId) > 0) Result.retry() else Result.success()
    }

    companion object {
        const val KEY_JOB_ID = "crawl_job_id"
    }
}
