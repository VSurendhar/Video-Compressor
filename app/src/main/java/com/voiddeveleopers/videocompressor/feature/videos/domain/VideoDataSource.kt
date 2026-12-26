package com.voiddeveleopers.videocompressor.feature.videos.domain

import kotlinx.coroutines.flow.Flow

interface VideoDataSource {
    fun observeVideos(): Flow<List<Video>>
}
