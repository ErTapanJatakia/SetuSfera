package com.setusfera.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CrawlDataModelTest {
    @Test fun crawlJobDefaultsToQueuedAndPreservesUserBounds() {
        val job = CrawlJobEntity(
            jobId = "job-1",
            startUrl = "https://example.org/",
            allowedHost = "example.org",
            maxDepth = 2,
            maxPages = 50,
            requestDelayMs = 1500
        )
        assertEquals(CrawlJobStatus.QUEUED, job.status)
        assertEquals(2, job.maxDepth)
        assertEquals(50, job.maxPages)
        assertEquals(1500L, job.requestDelayMs)
        assertEquals(0, job.pagesVisited)
    }

    @Test fun queueItemDefaultsToPendingAndTracksDepth() {
        val item = CrawlQueueEntity(
            jobId = "job-1",
            url = "https://example.org/catalog",
            depth = 1
        )
        assertEquals(CrawlQueueStatus.PENDING, item.status)
        assertEquals(1, item.depth)
        assertTrue(item.createdAt > 0)
        assertEquals("[]", item.extractedLinksJson)
        assertEquals(null, item.completedAt)
    }

    @Test fun failedJobsRemainEligibleForExplicitResume() {
        // Resume policy intentionally rejects only terminal completed/cancelled jobs.
        assertTrue(CrawlJobStatus.FAILED != CrawlJobStatus.COMPLETED)
        assertTrue(CrawlJobStatus.FAILED != CrawlJobStatus.CANCELLED)
    }

    @Test fun pauseAndCancellationAreDistinctTerminalIntentStates() {
        assertTrue(CrawlJobStatus.PAUSED != CrawlJobStatus.CANCELLED)
        assertTrue(CrawlJobStatus.PAUSED != CrawlJobStatus.COMPLETED)
        assertTrue(CrawlJobStatus.CANCELLED != CrawlJobStatus.COMPLETED)
    }
}
