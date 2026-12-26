package com.voiddeveleopers.videocompressor.feature.jobs

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.voiddeveleopers.videocompressor.feature.jobs.data.JobDatabase
import com.voiddeveleopers.videocompressor.feature.jobs.data.RoomJobDataSource
import com.voiddeveleopers.videocompressor.feature.jobs.domain.FailureReason
import com.voiddeveleopers.videocompressor.feature.jobs.domain.Job
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobGroup
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobListItem
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

/** Runs against an in-memory database, so the app's own data is not touched. */
@RunWith(AndroidJUnit4::class)
class RoomJobDataSourceTest {

    private val database = Room.inMemoryDatabaseBuilder(
        InstrumentationRegistry.getInstrumentation().targetContext,
        JobDatabase::class.java,
    ).build()
    private val dataSource = RoomJobDataSource(database.jobDao(), now = { 500 })

    @After
    fun close() = database.close()

    private fun job(title: String, status: JobStatus = JobStatus.QUEUED, createdAt: Long = 1) =
        Job(title = title, status = status, initialSizeBytes = 100, createdAt = createdAt)

    private fun group(createdAt: Long, vararg jobs: Job) =
        JobGroup(name = "Group 1", createdAt = createdAt, jobs = jobs.toList())

    private suspend fun items() = dataSource.observeJobs().first()

    private suspend fun jobs() = items().flatMap { it.jobs }.associateBy { it.title }

    @Test
    fun listsSinglesAndGroupsNewestFirstWithMembersInOrder() = runBlocking {
        dataSource.insertJob(job("old", createdAt = 1))
        dataSource.insertGroup(group(2, job("b", createdAt = 2), job("a", createdAt = 2)))
        dataSource.insertJob(job("new", createdAt = 3))

        val titles = items().map { item -> item.jobs.map { it.title } }

        assertEquals(listOf(listOf("new"), listOf("b", "a"), listOf("old")), titles)
    }

    @Test
    fun startsFinishesAndFailsJobs() = runBlocking {
        val first = dataSource.insertJob(job("first"))
        val second = dataSource.insertJob(job("second"))

        dataSource.startJob(first)
        assertEquals(JobStatus.ONGOING, jobs().getValue("first").status)
        dataSource.finishJob(first, finalSizeBytes = 40)
        dataSource.failJob(second, FailureReason.NOT_ENOUGH_SPACE)

        val finished = jobs().getValue("first")
        assertEquals(JobStatus.FINISHED, finished.status)
        assertEquals(40L, finished.finalSizeBytes)
        assertEquals(500L, finished.finishedAt)
        val failed = jobs().getValue("second")
        assertEquals(JobStatus.FAILED, failed.status)
        assertEquals(FailureReason.NOT_ENOUGH_SPACE, failed.failureReason)
        assertNull(failed.finalSizeBytes)
    }

    @Test
    fun anEndedJobIsNeverChanged() = runBlocking {
        val id = dataSource.insertJob(job("a"))
        dataSource.cancelJob(id)

        dataSource.startJob(id)
        dataSource.finishJob(id, finalSizeBytes = 40)
        dataSource.failJob(id, FailureReason.STOPPED)

        val job = jobs().getValue("a")
        assertEquals(JobStatus.CANCELLED, job.status)
        assertNull(job.finalSizeBytes)
        assertNull(job.failureReason)
    }

    @Test
    fun cancellingAGroupLeavesEndedMembersAndOtherJobsAlone() = runBlocking {
        val groupId = dataSource.insertGroup(
            group(1, job("done", JobStatus.FINISHED), job("running", JobStatus.ONGOING), job("waiting"))
        )
        dataSource.insertJob(job("single"))

        dataSource.cancelGroup(groupId)

        val jobs = jobs()
        assertEquals(JobStatus.FINISHED, jobs.getValue("done").status)
        assertNull(jobs.getValue("done").finishedAt)
        assertEquals(JobStatus.CANCELLED, jobs.getValue("running").status)
        assertEquals(JobStatus.CANCELLED, jobs.getValue("waiting").status)
        assertEquals(500L, jobs.getValue("waiting").finishedAt)
        assertEquals(JobStatus.QUEUED, jobs.getValue("single").status)
    }

    @Test
    fun insertsOnlyIntoAnEmptyDatabase() = runBlocking {
        val sample = listOf(JobListItem.Single(job("single")), JobListItem.Group(group(2, job("member"))))

        dataSource.insertIfEmpty(sample)
        dataSource.insertIfEmpty(sample)

        assertEquals(2, items().size)
        assertEquals(2, jobs().size)
    }
}
