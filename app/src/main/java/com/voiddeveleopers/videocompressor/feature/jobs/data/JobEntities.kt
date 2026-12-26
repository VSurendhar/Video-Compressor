package com.voiddeveleopers.videocompressor.feature.jobs.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.voiddeveleopers.videocompressor.feature.jobs.domain.FailureReason
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobStatus

@Entity(tableName = "groups")
data class GroupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

@Entity(
    tableName = "jobs",
    foreignKeys = [ForeignKey(entity = GroupEntity::class, parentColumns = ["id"], childColumns = ["group_id"])],
    indices = [Index("group_id")],
)
data class JobEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "group_id") val groupId: Long?,
    val title: String,
    val status: JobStatus,
    @ColumnInfo(name = "initial_size_bytes") val initialSizeBytes: Long,
    @ColumnInfo(name = "final_size_bytes") val finalSizeBytes: Long?,
    @ColumnInfo(name = "failure_reason") val failureReason: FailureReason?,
    @ColumnInfo(name = "thumbnail_image_name") val thumbnailImageName: String?,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "finished_at") val finishedAt: Long?,
)

data class GroupWithJobs(
    @Embedded val group: GroupEntity,
    @Relation(parentColumn = "id", entityColumn = "group_id") val jobs: List<JobEntity>,
)
