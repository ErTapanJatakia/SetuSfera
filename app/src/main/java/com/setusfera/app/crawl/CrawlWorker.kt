package com.setusfera.app.crawl

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.setusfera.app.data.CrawlJobDao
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
            dao.failIfRunning(jobId)
            return Result.failure()
        }

        val fetcher = HttpPageFetcher(minRedirectDelayMs = job.requestDelayMs)
        // Seed sitemaps once per crawl, not once per WorkManager batch/retry.
        // If interrupted before any sitemap URLs are queued, a later run may retry.
        if (job.maxDepth > 0 && job.maxPages > 1 && job.pagesVisited == 0 && dao.queueCount(jobId) <= 1) {
            seedFromSitemaps(
                jobId, job.startUrl, job.allowedHost, job.maxPages,
                job.requestDelayMs, robotsPolicy, fetcher, dao
            )
        }

        val batchLimit = 8
        var processed = 0
        var feedFetches = 0

        while (processed < batchLimit && !isStopped) {
            job = dao.getJob(jobId) ?: return Result.failure()
            if (job.status != CrawlJobStatus.RUNNING) return Result.success()
            if (job.pagesVisited >= job.maxPages) {
                dao.completeIfRunning(jobId)
                return Result.success()
            }

            val item = dao.nextPending(jobId) ?: break
            if (dao.markInProgress(item.id) == 0) continue

            job = dao.getJob(jobId) ?: return Result.failure()
            if (job.status != CrawlJobStatus.RUNNING || isStopped) {
                dao.finishQueueItem(
                    id = item.id, status = CrawlQueueStatus.PENDING, httpStatus = null,
                    pageTitle = null, linksDiscovered = 0, errorMessage = null, completedAt = null
                )
                return Result.success()
            }

            val path = runCatching {
                val uri = URI(item.url)
                uri.rawPath.ifBlank { "/" } + (uri.rawQuery?.let { "?$it" } ?: "")
            }.getOrDefault("/")
            if (!robotsPolicy.allows(path)) {
                dao.finishQueueItem(
                    id = item.id, status = CrawlQueueStatus.BLOCKED, httpStatus = null,
                    pageTitle = null, linksDiscovered = 0,
                    errorMessage = "Blocked by robots.txt policy.", extractedLinksJson = "[]"
                )
                processed++
                continue
            }

            try {
                val page = fetcher.fetch(item.url, allowedHost = job.allowedHost)
                if (isStopped || dao.getJob(jobId)?.status != CrawlJobStatus.RUNNING) {
                    releasePending(dao, item.id)
                    return Result.success()
                }
                val document = Jsoup.parse(page.html, page.finalUrl)
                val title = HtmlExtractor.pageTitle(page.html)
                val links = document.select("a[href]").map { it.attr("abs:href") }
                    .filter { it.isNotBlank() }
                val existing = dao.allQueuedUrls(jobId).toMutableSet()
                var remaining = (job.maxPages - dao.queueCount(jobId)).coerceAtLeast(0)
                val candidates = if (remaining == 0) emptyList() else CrawlPlanner.plan(
                    baseUrl = page.finalUrl, discoveredLinks = links, currentDepth = item.depth,
                    maxDepth = job.maxDepth, maxPages = remaining, alreadyQueued = existing
                ).take(remaining)
                if (isStopped || dao.getJob(jobId)?.status != CrawlJobStatus.RUNNING) {
                    releasePending(dao, item.id)
                    return Result.success()
                }
                candidates.forEach { candidate ->
                    if (dao.enqueue(CrawlQueueEntity(jobId = jobId, url = candidate.url, depth = candidate.depth)) != -1L) {
                        existing += candidate.url
                    }
                }

                // Feed discovery is opportunistic and tightly bounded per worker batch.
                // It never follows off-host feed links or bypasses robots.txt.
                if (job.maxDepth > item.depth && feedFetches < MAX_FEED_DOCUMENTS) {
                    val feedUrls = FeedParser.discoverFeedUrls(
                        page.html, page.finalUrl, job.allowedHost,
                        maxFeeds = (MAX_FEED_DOCUMENTS - feedFetches).coerceAtLeast(1)
                    )
                    for (feedUrl in feedUrls) {
                        if (feedFetches >= MAX_FEED_DOCUMENTS) break
                        val feedPath = runCatching {
                            val feedUri = URI(feedUrl)
                            feedUri.rawPath.ifBlank { "/" } + (feedUri.rawQuery?.let { "?$it" } ?: "")
                        }.getOrDefault("/")
                        if (!robotsPolicy.allows(feedPath)) continue
                        if (isStopped || dao.getJob(jobId)?.status != CrawlJobStatus.RUNNING) {
                            releasePending(dao, item.id)
                            return Result.success()
                        }
                        feedFetches++
                        delay(job.requestDelayMs.coerceIn(500L, 30_000L))
                        if (isStopped || dao.getJob(jobId)?.status != CrawlJobStatus.RUNNING) {
                            releasePending(dao, item.id)
                            return Result.success()
                        }
                        val feedEntries = runCatching {
                            fetcher.fetch(feedUrl, allowedHost = job.allowedHost, allowXml = true)
                                .let { FeedParser.parse(it.html, feedUrl, job.allowedHost, maxEntries = job.maxPages) }
                        }.getOrDefault(emptyList())
                        if (isStopped || dao.getJob(jobId)?.status != CrawlJobStatus.RUNNING) {
                            releasePending(dao, item.id)
                            return Result.success()
                        }
                        remaining = (job.maxPages - dao.queueCount(jobId)).coerceAtLeast(0)
                        if (remaining == 0) break
                        val feedCandidates = CrawlPlanner.plan(
                            baseUrl = feedUrl, discoveredLinks = feedEntries,
                            currentDepth = item.depth, maxDepth = job.maxDepth,
                            maxPages = remaining, alreadyQueued = dao.allQueuedUrls(jobId).toSet()
                        ).take(remaining)
                        feedCandidates.forEach { candidate ->
                            dao.enqueue(CrawlQueueEntity(jobId = jobId, url = candidate.url, depth = candidate.depth))
                        }
                    }
                }
                if (isStopped || dao.getJob(jobId)?.status != CrawlJobStatus.RUNNING) {
                    releasePending(dao, item.id)
                    return Result.success()
                }
                dao.finishQueueItemAndRecordVisit(
                    id = item.id, jobId = jobId, status = CrawlQueueStatus.DONE,
                    httpStatus = page.statusCode, pageTitle = title, linksDiscovered = candidates.size,
                    errorMessage = null, extractedLinksJson = JSONArray(candidates.map { it.url }).toString(),
                    failed = 0
                )
            } catch (cancelled: CancellationException) {
                dao.finishQueueItem(
                    id = item.id, status = CrawlQueueStatus.PENDING, httpStatus = null,
                    pageTitle = null, linksDiscovered = 0,
                    errorMessage = "Cancelled; queued for recovery.", completedAt = null
                )
                dao.requeueIfRunning(jobId)
                return Result.success()
            } catch (interrupted: InterruptedException) {
                dao.finishQueueItem(
                    id = item.id, status = CrawlQueueStatus.PENDING, httpStatus = null,
                    pageTitle = null, linksDiscovered = 0,
                    errorMessage = "Interrupted; queued for recovery.", completedAt = null
                )
                return if (dao.requeueIfRunning(jobId) > 0) Result.retry() else Result.success()
            } catch (error: Exception) {
                dao.finishQueueItemAndRecordVisit(
                    id = item.id, jobId = jobId, status = CrawlQueueStatus.FAILED,
                    httpStatus = null, pageTitle = null, linksDiscovered = 0,
                    errorMessage = error.message?.take(500) ?: "Page fetch failed.", failed = 1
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
        return if (dao.requeueIfRunning(jobId) > 0) Result.retry() else Result.success()
    }

    private suspend fun seedFromSitemaps(
        jobId: String,
        startUrl: String,
        allowedHost: String,
        maxPages: Int,
        requestDelayMs: Long,
        robotsPolicy: RobotsTxtPolicy,
        fetcher: HttpPageFetcher,
        dao: com.setusfera.app.data.CrawlJobDao
    ) {
        // A conventional sitemap is a low-cost fallback when robots.txt has no declaration.
        val declared = robotsPolicy.sitemapUrls.ifEmpty {
            listOf(URI(startUrl).resolve("/sitemap.xml").toString())
        }
        val pendingSitemaps = ArrayDeque(declared.take(MAX_SITEMAP_DOCUMENTS))
        val visitedSitemaps = mutableSetOf<String>()
        while (pendingSitemaps.isNotEmpty() && visitedSitemaps.size < MAX_SITEMAP_DOCUMENTS) {
            val sitemapUrl = pendingSitemaps.removeFirst()
            if (!visitedSitemaps.add(sitemapUrl)) continue
            val currentJob = dao.getJob(jobId) ?: return
            if (currentJob.status != CrawlJobStatus.RUNNING || isStopped) return
            delay(requestDelayMs.coerceIn(500L, 30_000L))
            val readyJob = dao.getJob(jobId) ?: return
            if (isStopped || readyJob.status != CrawlJobStatus.RUNNING) return
            val document = runCatching {
                val response = fetcher.fetch(sitemapUrl, allowedHost = allowedHost, allowXml = true)
                SitemapParser.parse(response.html, startUrl, allowedHost, maxEntries = maxPages)
            }.getOrNull() ?: continue

            val afterFetchJob = dao.getJob(jobId) ?: return
            if (isStopped || afterFetchJob.status != CrawlJobStatus.RUNNING) return
            val remaining = (maxPages - dao.queueCount(jobId)).coerceAtLeast(0)
            if (remaining > 0 && currentJob.maxDepth > 0) {
                val candidates = CrawlPlanner.plan(
                    baseUrl = startUrl, discoveredLinks = document.pageUrls, currentDepth = 0,
                    maxDepth = currentJob.maxDepth, maxPages = remaining,
                    alreadyQueued = dao.allQueuedUrls(jobId).toSet()
                )
                candidates.take(remaining).forEach { candidate ->
                    dao.enqueue(CrawlQueueEntity(jobId = jobId, url = candidate.url, depth = candidate.depth))
                }
            }
            document.childSitemapUrls.forEach { child ->
                if (pendingSitemaps.size + visitedSitemaps.size < MAX_SITEMAP_DOCUMENTS) {
                    pendingSitemaps.addLast(child)
                }
            }
        }
    }

    private suspend fun releasePending(dao: CrawlJobDao, itemId: Long) {
        dao.finishQueueItem(
            id = itemId, status = CrawlQueueStatus.PENDING, httpStatus = null,
            pageTitle = null, linksDiscovered = 0,
            errorMessage = "Paused or stopped before page completion.",
            extractedLinksJson = "[]", completedAt = null
        )
    }

    companion object {
        const val KEY_JOB_ID = "crawl_job_id"
        private const val MAX_SITEMAP_DOCUMENTS = 3
        private const val MAX_FEED_DOCUMENTS = 3
    }
}
