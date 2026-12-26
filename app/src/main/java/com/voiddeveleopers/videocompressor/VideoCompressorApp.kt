package com.voiddeveleopers.videocompressor

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.video.VideoFrameDecoder
import com.voiddeveleopers.videocompressor.di.jobsModule
import com.voiddeveleopers.videocompressor.di.settingsModule
import com.voiddeveleopers.videocompressor.feature.jobs.data.seedJobs
import com.voiddeveleopers.videocompressor.feature.jobs.domain.JobLocalDataSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import com.voiddeveleopers.videocompressor.di.videosModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class VideoCompressorApp : Application(), SingletonImageLoader.Factory {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@VideoCompressorApp)
            modules(jobsModule, videosModule, settingsModule)
        }
        // Does nothing in release builds.
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch { seedJobs(get<JobLocalDataSource>()) }
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(VideoFrameDecoder.Factory()) }
            .build()
}
