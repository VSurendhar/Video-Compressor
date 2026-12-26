package com.voiddeveleopers.videocompressor.feature.videos.presentation

import com.voiddeveleopers.videocompressor.feature.videos.domain.Video

fun video(
    id: Long,
    name: String = "clip$id.mp4",
    folder: String? = "Camera",
    size: Long = id,
    duration: Long = id,
    date: Long = id,
) = Video(id, "content://$id", name, folder ?: "root", folder, size, duration, 1920, 1080, date)
