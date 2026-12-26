package com.voiddeveleopers.videocompressor.feature.videos.presentation

import org.junit.Assert.assertEquals
import org.junit.Test
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.VideoSort
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.foldersOf
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.visibleVideos

class VideoLibraryTest {
    private val videos = listOf(
        video(1, name = "beach.mp4", size = 30, duration = 10, date = 100),
        video(2, name = "Alps.mp4", folder = "Downloads", size = 10, duration = 30, date = 300),
        video(3, name = "city.mp4", size = 20, duration = 20, date = 200),
    )

    private fun ids(folder: String? = null, query: String = "", sort: VideoSort = VideoSort.Newest) =
        visibleVideos(videos, folder, query, sort).map { it.id }

    @Test
    fun sorts() {
        assertEquals(listOf(2L, 3L, 1L), ids(sort = VideoSort.Newest))
        assertEquals(listOf(1L, 3L, 2L), ids(sort = VideoSort.Largest))
        assertEquals(listOf(2L, 3L, 1L), ids(sort = VideoSort.Longest))
        assertEquals(listOf(2L, 1L, 3L), ids(sort = VideoSort.Name))
    }

    @Test
    fun searchIgnoresCaseAndOuterSpaces() = assertEquals(listOf(2L), ids(query = "  ALP "))

    @Test
    fun searchAndFolderWorkTogether() {
        assertEquals(listOf(3L, 1L), ids(folder = "Camera"))
        assertEquals(emptyList<Long>(), ids(folder = "Camera", query = "alps"))
    }

    @Test
    fun foldersAreOrderedByCount() =
        assertEquals(listOf("Camera", "Downloads"), foldersOf(videos).map { it.name })
}
