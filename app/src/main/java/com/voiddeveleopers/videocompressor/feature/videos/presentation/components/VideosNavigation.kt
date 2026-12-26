package com.voiddeveleopers.videocompressor.feature.videos.presentation.components

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import com.voiddeveleopers.videocompressor.feature.videos.presentation.ui.VideosRoot

@Serializable
data object VideosRoute

/** The videos feature's destinations. Leaving the feature goes through the callbacks. */
fun NavGraphBuilder.videosGraph(
    onNext: (videoId: Long) -> Unit,
    bottomBar: @Composable () -> Unit,
) {
    composable<VideosRoute> {
        VideosRoot(onNext = onNext, bottomBar = bottomBar)
    }
}
