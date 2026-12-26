package com.voiddeveleopers.videocompressor.di

import com.voiddeveleopers.videocompressor.feature.videos.data.MediaStoreVideoDataSource
import com.voiddeveleopers.videocompressor.feature.videos.domain.VideoDataSource
import com.voiddeveleopers.videocompressor.feature.videos.presentation.VideosViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.module.dsl.bind
import org.koin.dsl.module

val videosModule = module {
    singleOf(::MediaStoreVideoDataSource) { bind<VideoDataSource>() }
    viewModelOf(::VideosViewModel)
}