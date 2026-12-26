package com.voiddeveleopers.videocompressor.feature.jobs.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.voiddeveleopers.videocompressor.feature.jobs.domain.FailureReason
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobStatus
import kotlinx.coroutines.flow.Flow

/** A job that has not ended. */
private const val OPEN = "status IN ('QUEUED', 'ONGOING')"

@Dao
interface JobDao {

    @Query("SELECT * FROM jobs WHERE group_id IS NULL")
    fun observeSingleJobs(): Flow<List<JobEntity>>

    @Transaction
    @Query("SELECT * FROM `groups`")
    fun observeGroups(): Flow<List<GroupWithJobs>>

    @Query("SELECT NOT EXISTS (SELECT 1 FROM jobs) AND NOT EXISTS (SELECT 1 FROM `groups`)")
    suspend fun isEmpty(): Boolean

    @Insert
    suspend fun insertJob(job: JobEntity): Long

    @Insert
    suspend fun insertGroup(group: GroupEntity): Long

    @Transaction
    suspend fun insertGroupWithJobs(group: GroupEntity, jobs: List<JobEntity>): Long {
        val groupId = insertGroup(group)
        jobs.forEach { insertJob(it.copy(groupId = groupId)) }
        return groupId
    }

    /** Each pair is a group, or null for a single job, and its jobs. */
    @Transaction
    suspend fun insertIfEmpty(entries: List<Pair<GroupEntity?, List<JobEntity>>>) {
        if (!isEmpty()) return
        entries.forEach { (group, jobs) ->
            if (group == null) jobs.forEach { insertJob(it) } else insertGroupWithJobs(group, jobs)
        }
    }

    @Query("UPDATE jobs SET status = 'ONGOING' WHERE id = :id AND status = 'QUEUED'")
    suspend fun start(id: Long)

    @Query(
        "UPDATE jobs SET status = :status, finished_at = :finishedAt, final_size_bytes = :finalSizeBytes, " +
            "failure_reason = :failureReason WHERE id = :id AND $OPEN"
    )
    suspend fun end(
        id: Long,
        status: JobStatus,
        finishedAt: Long,
        finalSizeBytes: Long? = null,
        failureReason: FailureReason? = null,
    )

    @Query("UPDATE jobs SET status = 'CANCELLED', finished_at = :finishedAt WHERE group_id = :groupId AND $OPEN")
    suspend fun cancelGroup(groupId: Long, finishedAt: Long)
}
