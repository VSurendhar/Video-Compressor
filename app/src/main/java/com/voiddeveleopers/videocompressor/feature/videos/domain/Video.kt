package com.voiddeveleopers.videocompressor.feature.videos.domain

/** A video on the device. Zero or null means Android did not report the value. */
data class Video(
    val id: Long,
    val uri: String,
    val name: String,
    val folderId: String,
    /** Null for videos at the root of storage. */
    val folderName: String?,
    val sizeBytes: Long,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val dateMillis: Long,
)
