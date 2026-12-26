package com.voiddeveleopers.videocompressor.feature.videos.presentation.components

import androidx.compose.runtime.Immutable
import com.voiddeveleopers.videocompressor.feature.videos.models.VideoSort
import com.voiddeveleopers.videocompressor.feature.videos.models.FolderUi

@Immutable
data class VideoUi(
    val id: Long,
    val uri: String,
    val name: String,
    val folderName: String?,
    val size: String?,
    val duration: String?,
    val resolution: String?,
    val dateMillis: Long,
)

@Immutable
data class VideosState(
    val access: VideoAccess = VideoAccess.Unknown,
    val isLoading: Boolean = false,
    val loadFailed: Boolean = false,
    val libraryEmpty: Boolean = false,
    val videos: List<VideoUi> = emptyList(),
    val folders: List<FolderUi> = emptyList(),
    /** Null means "All". */
    val selectedFolderId: String? = null,
    val searchOpen: Boolean = false,
    val query: String = "",
    val sort: VideoSort = VideoSort.Newest,
    val sortSheetOpen: Boolean = false,
    val selected: VideoUi? = null,
)

sealed interface VideosAction {
    data class OnAccessCheck(val snapshot: PermissionSnapshot) : VideosAction
    data class OnAccessResult(val snapshot: PermissionSnapshot) : VideosAction
    data object OnSearchToggle : VideosAction
    data class OnQueryChange(val query: String) : VideosAction
    data class OnFolderClick(val folderId: String?) : VideosAction
    data object OnSortClick : VideosAction
    data object OnSortDismiss : VideosAction
    data class OnSortPick(val sort: VideoSort) : VideosAction
    data class OnVideoClick(val id: Long) : VideosAction
    data object OnClearSelection : VideosAction
    data object OnRetry : VideosAction
}
