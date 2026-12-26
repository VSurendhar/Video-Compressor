package com.voiddeveleopers.videocompressor.feature.jobs.domain

enum class JobStatus { QUEUED, ONGOING, FINISHED, CANCELLED, FAILED }

enum class FailureReason { TARGET_SIZE_MISSED, NOT_ENOUGH_SPACE, STOPPED }

/** One video. An [id] of zero means it is not saved yet. */
data class Job(
    val id: Long = 0,
    val title: String,
    val status: JobStatus,
    val initialSizeBytes: Long,
    val createdAt: Long,
    val finalSizeBytes: Long? = null,
    val failureReason: FailureReason? = null,
    val thumbnailImageName: String? = null,
    val finishedAt: Long? = null,
) {
    /** Null unless the job is finished. Negative if the output is larger than the input. */
    val savedBytes: Long?
        get() = finalSizeBytes?.takeIf { status == JobStatus.FINISHED }?.let { initialSizeBytes - it }

    val savedPercent: Double?
        get() = savedBytes?.takeIf { initialSizeBytes > 0 }?.let { it * 100.0 / initialSizeBytes }
}

/** A batch of videos. Everything about it other than its name comes from its members. */
data class JobGroup(
    val id: Long = 0,
    val name: String,
    val createdAt: Long,
    val jobs: List<Job>,
) {
    val status: JobStatus
        get() = listOf(JobStatus.ONGOING, JobStatus.QUEUED, JobStatus.FAILED, JobStatus.CANCELLED)
            .firstOrNull { status -> jobs.any { it.status == status } }
            ?: JobStatus.FINISHED

    val memberCount: Int get() = jobs.size

    val finishedCount: Int get() = finished.size

    /** Finished members only, the same as [toSizeBytes], so the two can be compared. */
    val fromSizeBytes: Long get() = finished.sumOf { it.initialSizeBytes }

    val toSizeBytes: Long get() = finished.sumOf { it.finalSizeBytes ?: 0 }

    private val finished: List<Job> get() = jobs.filter { it.status == JobStatus.FINISHED }
}

/** One entry on the Jobs list. */
sealed interface JobListItem {
    val createdAt: Long
    val jobs: List<Job>

    data class Single(val job: Job) : JobListItem {
        override val createdAt: Long get() = job.createdAt
        override val jobs: List<Job> get() = listOf(job)
    }

    data class Group(val group: JobGroup) : JobListItem {
        override val createdAt: Long get() = group.createdAt
        override val jobs: List<Job> get() = group.jobs
    }
}

/** A job whose output is larger than its input counts as zero. */
fun List<JobListItem>.totalSavedBytes(): Long =
    sumOf { item -> item.jobs.sumOf { (it.savedBytes ?: 0).coerceAtLeast(0) } }
