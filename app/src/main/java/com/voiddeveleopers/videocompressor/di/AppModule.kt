package com.voiddeveleopers.videocompressor.di

import androidx.room.Room
import com.voiddeveleopers.videocompressor.feature.jobs.data.JobDatabase
import com.voiddeveleopers.videocompressor.feature.jobs.data.RoomJobDataSource
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobLocalDataSource
import org.koin.android.ext.koin.androidContext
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

val jobsModule = module {
    single { Room.databaseBuilder(androidContext(), JobDatabase::class.java, JobDatabase.NAME).build() }
    single { get<JobDatabase>().jobDao() }
    single<JobLocalDataSource> { RoomJobDataSource(get()) }
}

val videosModule = module {
    singleOf(::MediaStoreVideoDataSource) { bind<VideoDataSource>() }
    viewModelOf(::VideosViewModel)
}

val settingsModule = module {
    singleOf(::SharedPrefsSettingsRepository) { bind<SettingsRepository>() }
    viewModelOf(::SettingsViewModel)
}
