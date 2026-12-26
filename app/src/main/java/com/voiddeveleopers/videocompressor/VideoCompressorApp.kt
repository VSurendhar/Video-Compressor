package com.voiddeveleopers.videocompressor

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.video.VideoFrameDecoder
import com.voiddeveleopers.videocompressor.di.settingsModule
import com.voiddeveleopers.videocompressor.di.videosModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class VideoCompressorApp : Application(), SingletonImageLoader.Factory {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@VideoCompressorApp)
            modules(videosModule, settingsModule)
        }
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(VideoFrameDecoder.Factory()) }
            .build()
}
