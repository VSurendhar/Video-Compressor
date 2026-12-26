package com.voiddeveleopers.videocompressor.feature.videos.presentation

import androidx.lifecycle.SavedStateHandle
import com.voiddeveleopers.videocompressor.feature.videos.domain.Video
import com.voiddeveleopers.videocompressor.feature.videos.domain.VideoDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.VideoAccess
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.PermissionSnapshot
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.VideoSort
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.VideosAction
import com.voiddeveleopers.videocompressor.feature.videos.presentation.viewmodel.VideosViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class VideosViewModelTest {
    private val library = MutableStateFlow(listOf(video(1), video(2, folder = "Downloads")))
    private var fail = false
    private val dataSource = object : VideoDataSource {
        override fun observeVideos(): Flow<List<Video>> =
            if (fail) flow { error("boom") } else library.map { it }
    }
    private val savedState = SavedStateHandle()
    private val granted = PermissionSnapshot(full = true, partial = false, rationale = false)

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = VideosViewModel(savedState, dataSource)

    private fun grantedViewModel() = viewModel().apply { onAction(VideosAction.OnAccessCheck(granted)) }

    @Test
    fun grantingShowsVideosNewestFirst() {
        val state = grantedViewModel().state.value
        assertEquals(listOf(2L, 1L), state.videos.map { it.id })
        assertEquals(2, state.folders.size)
    }

    @Test
    fun tappingPicksMovesAndRemovesTheSelection() {
        val vm = grantedViewModel()
        vm.onAction(VideosAction.OnVideoClick(1))
        vm.onAction(VideosAction.OnVideoClick(2))
        assertEquals(2L, vm.state.value.selected?.id)
        vm.onAction(VideosAction.OnVideoClick(2))
        assertNull(vm.state.value.selected)
    }

    @Test
    fun selectionSurvivesFilteringButNotDeletion() {
        val vm = grantedViewModel()
        vm.onAction(VideosAction.OnVideoClick(1))
        vm.onAction(VideosAction.OnFolderClick("Downloads"))
        assertEquals(1L, vm.state.value.selected?.id)

        library.value = listOf(video(2, folder = "Downloads"))
        assertNull(vm.state.value.selected)
    }

    @Test
    fun aVanishedFolderFallsBackToAll() {
        val vm = grantedViewModel()
        vm.onAction(VideosAction.OnFolderClick("Downloads"))
        library.value = listOf(video(1))
        assertNull(vm.state.value.selectedFolderId)
    }

    @Test
    fun choicesAreRestored() {
        grantedViewModel().apply {
            onAction(VideosAction.OnSortPick(VideoSort.Name))
            onAction(VideosAction.OnSearchToggle)
            onAction(VideosAction.OnQueryChange("clip"))
            onAction(VideosAction.OnVideoClick(1))
        }
        val state = grantedViewModel().state.value
        assertEquals(VideoSort.Name, state.sort)
        assertEquals("clip", state.query)
        assertEquals(1L, state.selected?.id)
    }

    @Test
    fun losingAccessClearsTheScreen() {
        val vm = grantedViewModel()
        vm.onAction(VideosAction.OnVideoClick(1))
        vm.onAction(VideosAction.OnAccessCheck(granted.copy(full = false)))
        assertTrue(vm.state.value.videos.isEmpty())
        assertNull(vm.state.value.selected)
    }

    @Test
    fun aBlockedRequestStaysBlockedOnResume() {
        val refused = granted.copy(full = false)
        val vm = viewModel()
        vm.onAction(VideosAction.OnAccessResult(refused))
        vm.onAction(VideosAction.OnAccessCheck(refused))
        assertEquals(VideoAccess.Blocked, vm.state.value.access)
    }

    @Test
    fun aReadFailureCanBeRetried() {
        fail = true
        val vm = grantedViewModel()
        assertTrue(vm.state.value.loadFailed)
        fail = false
        vm.onAction(VideosAction.OnRetry)
        assertEquals(2, vm.state.value.videos.size)
    }
}
