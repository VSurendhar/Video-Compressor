package com.voiddeveleopers.videocompressor.feature.videos.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.voiddeveleopers.videocompressor.R
import com.voiddeveleopers.videocompressor.core.designsystem.AppChip
import com.voiddeveleopers.videocompressor.core.designsystem.AppColors
import com.voiddeveleopers.videocompressor.core.designsystem.AppIconButton
import com.voiddeveleopers.videocompressor.core.designsystem.AppIcons
import com.voiddeveleopers.videocompressor.core.designsystem.AppPreview
import com.voiddeveleopers.videocompressor.core.designsystem.AppType
import com.voiddeveleopers.videocompressor.core.designsystem.Mascot
import com.voiddeveleopers.videocompressor.core.designsystem.VideoCompressorTheme
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.EmptyMessage
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.FolderUi
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.LimitedAccessNote
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.PermissionCard
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.SearchField
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.SelectionBar
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.SortSheet
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.TilePlaceholder
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.VideoAccess
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.VideoTile
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.VideoUi
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.VideosAction
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.VideosState
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.openAppSettings
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.rememberVideoAccessRequest
import com.voiddeveleopers.videocompressor.feature.videos.presentation.viewmodel.VideosViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun VideosRoot(
    onNext: (videoId: Long) -> Unit,
    bottomBar: @Composable () -> Unit,
    viewModel: VideosViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val requestAccess = rememberVideoAccessRequest(viewModel::onAction)

    VideosScreen(
        state = state,
        onAction = viewModel::onAction,
        onAllowAccess = requestAccess,
        onOpenSettings = { context.openAppSettings() },
        onNext = onNext,
        bottomBar = bottomBar,
    )
}

@Composable
fun VideosScreen(
    state: VideosState,
    onAction: (VideosAction) -> Unit,
    onAllowAccess: () -> Unit,
    onOpenSettings: () -> Unit,
    onNext: (videoId: Long) -> Unit,
    bottomBar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val keyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    Column(modifier
        .fillMaxSize()
        .imePadding()) {
        // Two columns on a phone, more on wide screens.
        LazyVerticalGrid(
            columns = GridCells.Adaptive(130.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            fullRow("header") { Header(state, onAction) }
            if (state.access.canRead) {
                library(state, onAction, onAllowAccess)
            } else if (state.access != VideoAccess.Unknown) {
                fullRow("permission") {
                    PermissionCard(
                        blocked = state.access == VideoAccess.Blocked,
                        onAllow = onAllowAccess,
                        onOpenSettings = onOpenSettings,
                        modifier = Modifier.padding(top = 22.dp),
                    )
                }
            }
        }
        state.selected?.let { video ->
            SelectionBar(
                video = video,
                onClear = { onAction(VideosAction.OnClearSelection) },
                onNext = { onNext(video.id) },
            )
        }
        // While typing, the space goes to the results and the selection bar.
        if (!keyboardOpen) bottomBar()
    }
    if (state.sortSheetOpen) {
        SortSheet(
            current = state.sort,
            onPick = { onAction(VideosAction.OnSortPick(it)) },
            onDismiss = { onAction(VideosAction.OnSortDismiss) },
        )
    }
}

private fun LazyGridScope.fullRow(key: String, content: @Composable LazyGridItemScope.() -> Unit) =
    item(key = key, span = { GridItemSpan(maxLineSpan) }, content = content)

private fun LazyGridScope.library(
    state: VideosState,
    onAction: (VideosAction) -> Unit,
    onManage: () -> Unit,
) {
    if (state.searchOpen) {
        fullRow("search") {
            SearchField(
                query = state.query,
                onQueryChange = { onAction(VideosAction.OnQueryChange(it)) },
                modifier = Modifier.padding(top = 10.dp),
            )
        }
    }
    if (state.folders.isNotEmpty()) {
        fullRow("folders") { FolderChips(state, onAction) }
    }
    if (state.access == VideoAccess.Limited) {
        fullRow("limited") { LimitedAccessNote(onManage, Modifier.padding(top = 14.dp)) }
    }
    when {
        state.isLoading -> items(6, key = { "placeholder$it" }) {
            TilePlaceholder(Modifier.padding(top = if (it < 2) 22.dp else 26.dp))
        }

        state.loadFailed -> fullRow("failed") {
            EmptyMessage(
                stringResource(R.string.load_failed),
                onRetry = { onAction(VideosAction.OnRetry) })
        }

        state.libraryEmpty -> fullRow("none") { EmptyMessage(stringResource(R.string.no_videos)) }
        state.videos.isEmpty() -> fullRow("noMatch") { EmptyMessage(stringResource(R.string.no_match)) }
        else -> {
            // 22 above the first row, 26 between rows.
            fullRow("gap") { Spacer(Modifier.padding(top = 22.dp)) }
            items(state.videos, key = { it.id }) { video ->
                VideoTile(
                    video = video,
                    selected = video.id == state.selected?.id,
                    onClick = { onAction(VideosAction.OnVideoClick(video.id)) },
                    modifier = Modifier.padding(bottom = 26.dp),
                )
            }
        }
    }
}

@Composable
private fun Header(state: VideosState, onAction: (VideosAction) -> Unit) {
    val enabled = state.access.canRead
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
            .heightIn(min = 56.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Mascot(size = 42.dp, squishOnTap = true)
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.videos_title),
                style = AppType.ScreenTitle,
                color = AppColors.TextPrimary
            )
            Text(
                stringResource(R.string.videos_subtitle),
                style = AppType.Body14,
                color = AppColors.TextSecondary,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        AppIconButton(
            AppIcons.Search,
            stringResource(R.string.search_videos),
            { onAction(VideosAction.OnSearchToggle) },
            enabled = enabled,
        )
        AppIconButton(
            AppIcons.Sort,
            stringResource(R.string.sort_videos),
            { onAction(VideosAction.OnSortClick) },
            enabled = enabled,
        )
    }
}

@Composable
private fun FolderChips(state: VideosState, onAction: (VideosAction) -> Unit) {
    LazyRow(
        modifier = Modifier.padding(top = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp),
    ) {
        item(key = "all") {
            AppChip(
                label = stringResource(R.string.all_folders),
                selected = state.selectedFolderId == null,
                onClick = { onAction(VideosAction.OnFolderClick(null)) },
            )
        }
        items(state.folders, key = { "folder:${it.id}" }) { folder ->
            AppChip(
                label = folder.name ?: stringResource(R.string.internal_storage),
                selected = folder.id == state.selectedFolderId,
                onClick = { onAction(VideosAction.OnFolderClick(folder.id)) },
            )
        }
    }
}

private val sample = listOf(
    VideoUi(
        1,
        "",
        "Beach_Sunset.mp4",
        "Camera",
        "1.84 GB",
        "3:12",
        "4K",
        System.currentTimeMillis()
    ),
    VideoUi(
        2,
        "",
        "Lecture_Week_4.mp4",
        "Downloads",
        "2.14 GB",
        "52:00",
        "1080p",
        System.currentTimeMillis() - 86_400_000
    ),
)

@Composable
private fun PreviewOf(state: VideosState) {
    VideoCompressorTheme { VideosScreen(state, {}, {}, {}, {}, {}) }
}

private val granted = VideosState(
    access = VideoAccess.Granted,
    videos = sample,
    folders = listOf(FolderUi("c", "Camera"), FolderUi("d", "Downloads")),
)

@AppPreview
@Composable
private fun VideosPreview() = PreviewOf(granted)

@AppPreview
@Composable
private fun SelectedPreview() = PreviewOf(granted.copy(selected = sample.first()))

@AppPreview
@Composable
private fun SearchPreview() =
    PreviewOf(granted.copy(searchOpen = true, query = "beach", videos = sample.take(1)))

@AppPreview
@Composable
private fun NoMatchPreview() =
    PreviewOf(granted.copy(searchOpen = true, query = "xyz", videos = emptyList()))

@AppPreview
@Composable
private fun LimitedPreview() = PreviewOf(granted.copy(access = VideoAccess.Limited))

@AppPreview
@Composable
private fun LoadingPreview() =
    PreviewOf(VideosState(access = VideoAccess.Granted, isLoading = true))

@AppPreview
@Composable
private fun LoadFailedPreview() =
    PreviewOf(VideosState(access = VideoAccess.Granted, loadFailed = true))

@AppPreview
@Composable
private fun EmptyLibraryPreview() =
    PreviewOf(VideosState(access = VideoAccess.Granted, libraryEmpty = true))

@AppPreview
@Composable
private fun AskPreview() = PreviewOf(VideosState(access = VideoAccess.Ask))

@AppPreview
@Composable
private fun BlockedPreview() = PreviewOf(VideosState(access = VideoAccess.Blocked))
