package com.voiddeveleopers.videocompressor.feature.jobs

import com.voiddeveleopers.videocompressor.feature.jobs.data.sampleJobs
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobListItem
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleJobsTest {

    private val items = sampleJobs(now = 1_000_000_000_000)

    @Test
    fun `has 6 single jobs, 9 groups and 33 videos`() {
        assertEquals(6, items.count { it is JobListItem.Single })
        assertEquals(9, items.count { it is JobListItem.Group })
        assertEquals(33, items.sumOf { it.jobs.size })
    }

    @Test
    fun `is listed newest first`() {
        assertEquals(items.sortedByDescending { it.createdAt }, items)
    }

    @Test
    fun `sets the end values that match each status`() {
        items.flatMap { it.jobs }.forEach { job ->
            val open = job.status == JobStatus.QUEUED || job.status == JobStatus.ONGOING
            assertTrue((job.finishedAt == null) == open)
            assertTrue((job.finalSizeBytes != null) == (job.status == JobStatus.FINISHED))
            assertTrue((job.failureReason != null) == (job.status == JobStatus.FAILED))
        }
    }
}
