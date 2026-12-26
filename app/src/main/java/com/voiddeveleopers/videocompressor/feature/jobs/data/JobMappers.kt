package com.voiddeveleopers.videocompressor.feature.jobs.data

import com.voiddeveleopers.videocompressor.feature.jobs.domain.Job
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobGroup

fun JobEntity.toJob() = Job(
    id = id,
    title = title,
    status = status,
    initialSizeBytes = initialSizeBytes,
    createdAt = createdAt,
    finalSizeBytes = finalSizeBytes,
    failureReason = failureReason,
    thumbnailImageName = thumbnailImageName,
    finishedAt = finishedAt,
)

fun Job.toJobEntity(groupId: Long? = null) = JobEntity(
    id = id,
    groupId = groupId,
    title = title,
    status = status,
    initialSizeBytes = initialSizeBytes,
    finalSizeBytes = finalSizeBytes,
    failureReason = failureReason,
    thumbnailImageName = thumbnailImageName,
    createdAt = createdAt,
    finishedAt = finishedAt,
)

fun GroupWithJobs.toJobGroup() = JobGroup(
    id = group.id,
    name = group.name,
    createdAt = group.createdAt,
    jobs = jobs.sortedBy { it.id }.map { it.toJob() },
)

fun JobGroup.toGroupEntity() = GroupEntity(id = id, name = name, createdAt = createdAt)
