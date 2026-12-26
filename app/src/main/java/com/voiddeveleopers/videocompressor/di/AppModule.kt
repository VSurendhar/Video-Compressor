package com.voiddeveleopers.videocompressor.di

import com.voiddeveleopers.videocompressor.feature.videos.data.MediaStoreVideoDataSource
import com.voiddeveleopers.videocompressor.feature.videos.domain.VideoDataSource
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.module.dsl.bind
import org.koin.dsl.module
import com.voiddeveleopers.videocompressor.feature.settings.data.SharedPrefsSettingsRepository
import com.voiddeveleopers.videocompressor.feature.settings.domain.SettingsRepository
import com.voiddeveleopers.videocompressor.feature.settings.presentation.viewmodel.SettingsViewModel
import com.voiddeveleopers.videocompressor.feature.videos.presentation.viewmodel.VideosViewModel

val videosModule = module {
    singleOf(::MediaStoreVideoDataSource) { bind<VideoDataSource>() }
    viewModelOf(::VideosViewModel)
}

val settingsModule = module {
    singleOf(::SharedPrefsSettingsRepository) { bind<SettingsRepository>() }
    viewModelOf(::SettingsViewModel)
}
