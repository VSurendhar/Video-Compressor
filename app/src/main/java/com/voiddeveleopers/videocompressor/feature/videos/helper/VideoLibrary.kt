package com.voiddeveleopers.videocompressor.feature.videos.helper

import com.voiddeveleopers.videocompressor.feature.videos.domain.Video
import com.voiddeveleopers.videocompressor.feature.videos.models.VideoSort
import com.voiddeveleopers.videocompressor.feature.videos.models.FolderUi

/** Folders by number of videos, most first. */
fun foldersOf(videos: List<Video>): List<FolderUi> =
    videos.groupBy { it.folderId }
        .values
        .sortedWith(compareByDescending<List<Video>> { it.size }.thenBy { it.first().folderName.orEmpty().lowercase() })
        .map { FolderUi(it.first().folderId, it.first().folderName) }

/** Applies the folder chip, the search text and the sort together. */
fun visibleVideos(videos: List<Video>, folderId: String?, query: String, sort: VideoSort): List<Video> {
    val needle = query.trim()
    val order: Comparator<Video> = when (sort) {
        VideoSort.Newest -> compareByDescending { it.dateMillis }
        VideoSort.Largest -> compareByDescending { it.sizeBytes }
        VideoSort.Longest -> compareByDescending { it.durationMs }
        VideoSort.Name -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.name }
    }
    return videos
        .filter { (folderId == null || it.folderId == folderId) && it.name.contains(needle, ignoreCase = true) }
        .sortedWith(order.thenByDescending { it.id })
}
