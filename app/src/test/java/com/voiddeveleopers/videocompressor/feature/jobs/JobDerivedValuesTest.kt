package com.voiddeveleopers.videocompressor.feature.jobs

import com.voiddeveleopers.videocompressor.feature.jobs.domain.Job
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobGroup
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobListItem
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobStatus
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobStatus.CANCELLED
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobStatus.FAILED
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobStatus.FINISHED
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobStatus.ONGOING
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobStatus.QUEUED
import com.voiddeveleopers.videocompressor.feature.jobs.domain.totalSavedBytes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class JobDerivedValuesTest {

    private fun job(status: JobStatus, initial: Long = 100, final: Long? = null) =
        Job(title = "a.mp4", status = status, initialSizeBytes = initial, createdAt = 0, finalSizeBytes = final)

    private fun group(vararg jobs: Job) = JobGroup(name = "Group 1", createdAt = 0, jobs = jobs.toList())

    private fun statusOf(vararg statuses: JobStatus) = group(*statuses.map { job(it) }.toTypedArray()).status

    @Test
    fun `ongoing beats every other status`() {
        assertEquals(ONGOING, statusOf(FINISHED, QUEUED, FAILED, CANCELLED, ONGOING))
    }

    @Test
    fun `queued beats the ended statuses`() {
        assertEquals(QUEUED, statusOf(FINISHED, FAILED, CANCELLED, QUEUED))
    }

    @Test
    fun `failed beats cancelled`() {
        assertEquals(FAILED, statusOf(FINISHED, CANCELLED, FAILED))
    }

    @Test
    fun `some cancelled and the rest finished is cancelled`() {
        assertEquals(CANCELLED, statusOf(FINISHED, CANCELLED))
    }

    @Test
    fun `all finished is finished`() {
        assertEquals(FINISHED, statusOf(FINISHED, FINISHED))
    }

    @Test
    fun `only a finished job has saved values`() {
        assertEquals(75L, job(FINISHED, final = 25).savedBytes)
        assertEquals(75.0, job(FINISHED, final = 25).savedPercent!!, 0.001)
        assertNull(job(CANCELLED, final = 25).savedBytes)
        assertNull(job(ONGOING).savedPercent)
    }

    @Test
    fun `group sizes leave out unfinished members`() {
        val group = group(job(FINISHED, initial = 1000, final = 200), job(QUEUED, initial = 1000))

        assertEquals(2, group.memberCount)
        assertEquals(1, group.finishedCount)
        assertEquals(1000L, group.fromSizeBytes)
        assertEquals(200L, group.toSizeBytes)
    }

    @Test
    fun `total saved counts a larger output as zero`() {
        val items = listOf(
            JobListItem.Single(job(FINISHED, initial = 100, final = 150)),
            JobListItem.Group(group(job(FINISHED, initial = 100, final = 40), job(FAILED))),
        )

        assertEquals(60L, items.totalSavedBytes())
    }
}
