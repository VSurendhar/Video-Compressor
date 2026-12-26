package com.voiddeveleopers.videocompressor.feature.jobs.data

import com.voiddeveleopers.videocompressor.feature.jobs.domain.FailureReason
import com.voiddeveleopers.videocompressor.feature.jobs.domain.Job
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobGroup
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobListItem
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobLocalDataSource
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class RoomJobDataSource(
    private val dao: JobDao,
    private val now: () -> Long = System::currentTimeMillis,
) : JobLocalDataSource {

    override fun observeJobs(): Flow<List<JobListItem>> =
        combine(dao.observeSingleJobs(), dao.observeGroups()) { singles, groups ->
            val items = singles.map { JobListItem.Single(it.toJob()) } +
                groups.map { JobListItem.Group(it.toJobGroup()) }
            items.sortedByDescending { it.createdAt }
        }

    override suspend fun insertJob(job: Job): Long = dao.insertJob(job.toJobEntity())

    override suspend fun insertGroup(group: JobGroup): Long =
        dao.insertGroupWithJobs(group.toGroupEntity(), group.jobs.map { it.toJobEntity() })

    override suspend fun insertIfEmpty(items: List<JobListItem>) {
        dao.insertIfEmpty(
            items.sortedBy { it.createdAt }.map { item ->
                val group = (item as? JobListItem.Group)?.group?.toGroupEntity()
                group to item.jobs.map { it.toJobEntity() }
            }
        )
    }

    override suspend fun startJob(id: Long) = dao.start(id)

    override suspend fun finishJob(id: Long, finalSizeBytes: Long) =
        dao.end(id, JobStatus.FINISHED, now(), finalSizeBytes = finalSizeBytes)

    override suspend fun failJob(id: Long, reason: FailureReason) =
        dao.end(id, JobStatus.FAILED, now(), failureReason = reason)

    override suspend fun cancelJob(id: Long) = dao.end(id, JobStatus.CANCELLED, now())

    override suspend fun cancelGroup(groupId: Long) = dao.cancelGroup(groupId, now())
}
