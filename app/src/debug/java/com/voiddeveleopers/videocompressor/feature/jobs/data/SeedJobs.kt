package com.voiddeveleopers.videocompressor.feature.jobs.data

import com.voiddeveleopers.videocompressor.feature.jobs.domain.FailureReason
import com.voiddeveleopers.videocompressor.feature.jobs.domain.Job
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobGroup
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobListItem
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobLocalDataSource
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobStatus

private const val MINUTE = 60_000L
private const val DAY = 24 * 60 * MINUTE

/** Fills an empty database with the sample jobs from section 7 of spec/database_schema.md. */
suspend fun seedJobs(dataSource: JobLocalDataSource) =
    dataSource.insertIfEmpty(sampleJobs(System.currentTimeMillis()))

private class Sample(val title: String, val inputMb: Long, val outputMb: Long)

private val wed = Sample("Wedding_Dance.mp4", 1420, 388)
private val hike = Sample("Hike_Summit.mp4", 2140, 610)
private val cls = Sample("Class_Notes_Rec.mp4", 540, 96)
private val fire = Sample("Fireworks.mov", 2048, 132)
private val gard = Sample("Garden_Timelapse.mp4", 320, 79)
private val bday = Sample("Birthday_Party.mp4", 860, 231)
private val city = Sample("City_Night_Walk.mov", 478, 120)
private val pasta = Sample("Pasta_Recipe.mp4", 402, 98)
private val skate = Sample("Skate_Clip.mp4", 214, 61)
private val dash = Sample("Road_Trip_Dashcam.mp4", 1320, 340)
private val pup = Sample("Puppy_Zoomies.mp4", 164, 48)
private val beach = Sample("Beach_Sunset.mp4", 1840, 520)
private val lect = Sample("Lecture_Week_4.mp4", 2140, 300)
private val rec = Sample("Screen_Recording_1108.mp4", 612, 90)

private class Member(val sample: Sample, val status: JobStatus, val reason: FailureReason? = null)

private fun done(sample: Sample) = Member(sample, JobStatus.FINISHED)
private fun ongoing(sample: Sample) = Member(sample, JobStatus.ONGOING)
private fun waiting(sample: Sample) = Member(sample, JobStatus.QUEUED)
private fun cancelled(sample: Sample) = Member(sample, JobStatus.CANCELLED)
private fun failed(sample: Sample, reason: FailureReason) = Member(sample, JobStatus.FAILED, reason)

/** Newest first. Times count back from [now]. */
fun sampleJobs(now: Long): List<JobListItem> {
    fun createdAt(daysAgo: Int, minutes: Int) = now - daysAgo * DAY - minutes * MINUTE

    fun Member.toJob(createdAt: Long): Job {
        val ended = status != JobStatus.QUEUED && status != JobStatus.ONGOING
        return Job(
            title = sample.title,
            status = status,
            initialSizeBytes = sample.inputMb * 1_000_000,
            createdAt = createdAt,
            finalSizeBytes = (sample.outputMb * 1_000_000).takeIf { status == JobStatus.FINISHED },
            failureReason = reason,
            finishedAt = (createdAt + MINUTE).takeIf { ended },
        )
    }

    fun single(daysAgo: Int, minutes: Int, member: Member) =
        JobListItem.Single(member.toJob(createdAt(daysAgo, minutes)))

    fun group(number: Int, daysAgo: Int, minutes: Int, vararg members: Member): JobListItem {
        val createdAt = createdAt(daysAgo, minutes)
        return JobListItem.Group(
            JobGroup(name = "Group $number", createdAt = createdAt, jobs = members.map { it.toJob(createdAt) })
        )
    }

    return listOf(
        single(0, 1, done(skate)),
        group(9, 0, 2, done(wed), ongoing(hike), waiting(cls), waiting(gard)),
        single(0, 3, cancelled(rec)),
        single(0, 4, ongoing(beach)),
        group(8, 0, 5, done(bday), done(city), failed(pasta, FailureReason.TARGET_SIZE_MISSED)),
        single(0, 6, waiting(pup)),
        group(7, 1, 1, done(fire), done(gard)),
        single(1, 2, failed(dash, FailureReason.STOPPED)),
        group(6, 1, 3, waiting(dash), waiting(pasta), waiting(rec)),
        single(10, 1, done(lect)),
        group(5, 10, 2, done(lect), cancelled(fire), done(gard)),
        group(4, 11, 1, done(bday), done(city), done(pasta)),
        group(3, 12, 1, cancelled(beach), cancelled(skate), cancelled(pup)),
        group(2, 13, 1, done(wed), failed(hike, FailureReason.NOT_ENOUGH_SPACE), done(cls)),
        group(1, 14, 1, done(cls), cancelled(dash), cancelled(wed)),
    )
}
