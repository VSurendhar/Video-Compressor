package com.voiddeveleopers.videocompressor.feature.jobs.domain

import kotlinx.coroutines.flow.Flow

/** Job history. A job that has ended is never changed again. */
interface JobLocalDataSource {

    /** Single jobs and groups together, newest first. Group members are in the order they were added. */
    fun observeJobs(): Flow<List<JobListItem>>

    /** Returns the new job's id. */
    suspend fun insertJob(job: Job): Long

    /** Saves the group and its members together. Returns the new group's id. */
    suspend fun insertGroup(group: JobGroup): Long

    /** Saves all of [items], oldest first, only if nothing is stored yet. */
    suspend fun insertIfEmpty(items: List<JobListItem>)

    /** Only a queued job can start. */
    suspend fun startJob(id: Long)

    suspend fun finishJob(id: Long, finalSizeBytes: Long)

    suspend fun failJob(id: Long, reason: FailureReason)

    suspend fun cancelJob(id: Long)

    /** Cancels the members that have not ended. */
    suspend fun cancelGroup(groupId: Long)
}
