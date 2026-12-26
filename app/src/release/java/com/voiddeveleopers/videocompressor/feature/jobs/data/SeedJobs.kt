package com.voiddeveleopers.videocompressor.feature.jobs.data

import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobLocalDataSource

/** Release builds have no fake data. The debug source set has the version that does. */
@Suppress("UNUSED_PARAMETER")
suspend fun seedJobs(dataSource: JobLocalDataSource) = Unit
