package com.voiddeveleopers.videocompressor.feature.videos.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.voiddeveleopers.videocompressor.feature.videos.domain.Video
import com.voiddeveleopers.videocompressor.feature.videos.domain.VideoDataSource
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.VideoAccess
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.accessOnCheck
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.accessOnRequestResult
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.VideoFormats
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.VideoSort
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.foldersOf
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.visibleVideos
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.VideoUi
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.VideosState
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.VideosAction

class VideosViewModel(
    private val savedState: SavedStateHandle,
    private val dataSource: VideoDataSource,
) : ViewModel() {

    private var library: List<Video>? = null
    private var loading: Job? = null
    private var selectedId: Long? = savedState[KEY_SELECTED]

    private val _state = MutableStateFlow(
        VideosState(
            selectedFolderId = savedState[KEY_FOLDER],
            searchOpen = savedState[KEY_SEARCH_OPEN] ?: false,
            query = savedState[KEY_QUERY] ?: "",
            sort = savedState.get<String>(KEY_SORT)?.let(VideoSort::valueOf) ?: VideoSort.Newest,
        ),
    )
    val state = _state.asStateFlow()

    fun onAction(action: VideosAction) {
        when (action) {
            is VideosAction.OnAccessCheck -> onAccess(accessOnCheck(action.snapshot, _state.value.access))
            is VideosAction.OnAccessResult -> onAccess(accessOnRequestResult(action.snapshot))
            VideosAction.OnSearchToggle -> change {
                it.copy(searchOpen = !it.searchOpen, query = if (it.searchOpen) "" else it.query)
            }
            is VideosAction.OnQueryChange -> change { it.copy(query = action.query) }
            is VideosAction.OnFolderClick -> change { it.copy(selectedFolderId = action.folderId) }
            VideosAction.OnSortClick -> _state.update { it.copy(sortSheetOpen = true) }
            VideosAction.OnSortDismiss -> _state.update { it.copy(sortSheetOpen = false) }
            is VideosAction.OnSortPick -> change { it.copy(sort = action.sort, sortSheetOpen = false) }
            is VideosAction.OnVideoClick -> {
                selectedId = action.id.takeIf { it != selectedId }
                change { it }
            }
            VideosAction.OnClearSelection -> {
                selectedId = null
                change { it }
            }
            VideosAction.OnRetry -> load()
        }
    }

    private fun onAccess(new: VideoAccess) {
        _state.update { it.copy(access = new) }
        if (new.canRead) {
            // Reload every time: a changed "selected videos" list may not notify observers.
            load()
        } else {
            loading?.cancel()
            library = null
            selectedId = null
            savedState[KEY_SELECTED] = null
            _state.update {
                it.copy(
                    isLoading = false, loadFailed = false, libraryEmpty = false, sortSheetOpen = false,
                    videos = emptyList(), folders = emptyList(), selected = null,
                )
            }
        }
    }

    private fun load() {
        loading?.cancel()
        _state.update { it.copy(isLoading = library == null, loadFailed = false) }
        loading = viewModelScope.launch {
            dataSource.observeVideos()
                .catch {
                    library = null
                    _state.update {
                        it.copy(
                            isLoading = false, loadFailed = true,
                            videos = emptyList(), folders = emptyList(), selected = null,
                        )
                    }
                }
                .collect { videos ->
                    library = videos
                    change { it }
                }
        }
    }

    /** Applies a user choice, then works out what is on screen from it. */
    private fun change(transform: (VideosState) -> VideosState) {
        _state.update { old ->
            val next = transform(old)
            val videos = library ?: return@update next
            val folders = foldersOf(videos)
            val folderId = next.selectedFolderId?.takeIf { id -> folders.any { it.id == id } }
            if (videos.none { it.id == selectedId }) selectedId = null
            next.copy(
                isLoading = false,
                libraryEmpty = videos.isEmpty(),
                folders = folders,
                selectedFolderId = folderId,
                videos = visibleVideos(videos, folderId, next.query, next.sort).map(::toUi),
                selected = videos.firstOrNull { it.id == selectedId }?.let(::toUi),
            )
        }
        save()
    }

    private fun save() {
        val state = _state.value
        savedState[KEY_FOLDER] = state.selectedFolderId
        savedState[KEY_SEARCH_OPEN] = state.searchOpen
        savedState[KEY_QUERY] = state.query
        savedState[KEY_SORT] = state.sort.name
        savedState[KEY_SELECTED] = selectedId
    }

    private fun toUi(video: Video) = VideoUi(
        id = video.id,
        uri = video.uri,
        name = video.name,
        folderName = video.folderName,
        size = VideoFormats.size(video.sizeBytes),
        duration = VideoFormats.duration(video.durationMs),
        resolution = VideoFormats.resolution(video.width, video.height),
        dateMillis = video.dateMillis,
    )

    private companion object {
        const val KEY_FOLDER = "folder"
        const val KEY_SEARCH_OPEN = "searchOpen"
        const val KEY_QUERY = "query"
        const val KEY_SORT = "sort"
        const val KEY_SELECTED = "selected"
    }
}
