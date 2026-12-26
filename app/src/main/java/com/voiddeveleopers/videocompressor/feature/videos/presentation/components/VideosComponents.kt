package com.voiddeveleopers.videocompressor.feature.videos.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.video.videoFramePercent
import com.voiddeveleopers.videocompressor.R
import com.voiddeveleopers.videocompressor.core.designsystem.AppColors
import com.voiddeveleopers.videocompressor.core.designsystem.AppIconButton
import com.voiddeveleopers.videocompressor.core.designsystem.AppIcons
import com.voiddeveleopers.videocompressor.core.designsystem.AppPreview
import com.voiddeveleopers.videocompressor.core.designsystem.AppType
import com.voiddeveleopers.videocompressor.core.designsystem.Mascot
import com.voiddeveleopers.videocompressor.core.designsystem.MascotFace
import com.voiddeveleopers.videocompressor.core.designsystem.PreviewColumn
import com.voiddeveleopers.videocompressor.core.designsystem.PrimaryButton
import com.voiddeveleopers.videocompressor.core.designsystem.SecondaryButton
import com.voiddeveleopers.videocompressor.feature.videos.models.VideoSort

private val ThumbShape = RoundedCornerShape(14.dp)

@Composable
fun VideoTile(video: VideoUi, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val description = listOfNotNull(
        video.name,
        video.size,
        video.duration,
        video.folderName ?: stringResource(R.string.internal_storage),
    ).joinToString()
    Column(
        modifier
            .selectable(selected, role = Role.Button, onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = description
                this.selected = selected
                onClick { onClick(); true }
            },
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(102.dp)
                // The ring sits just outside the thumbnail.
                .drawWithContent {
                    drawContent()
                    if (selected) {
                        val out = 1.dp.toPx()
                        drawRoundRect(
                            color = AppColors.Primary,
                            topLeft = Offset(-out, -out),
                            size = Size(size.width + out * 2, size.height + out * 2),
                            cornerRadius = CornerRadius(15.dp.toPx()),
                            style = Stroke(2.dp.toPx()),
                        )
                    }
                },
        ) {
            val request = remember(video.uri) {
                ImageRequest.Builder(context).data(video.uri).videoFramePercent(0.1).build()
            }
            AsyncImage(
                model = request,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(ThumbShape).background(AppColors.Elevated),
            )
            video.size?.let { Badge(it, Alignment.BottomStart) }
            video.duration?.let { Badge(it, Alignment.BottomEnd) }
            CheckCircle(selected)
        }
        Text(
            video.name,
            style = AppType.Medium14,
            color = AppColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 10.dp),
        )
        Text(
            listOfNotNull(video.resolution, VideoFormats.dateLabel(video.dateMillis)).joinToString(" · "),
            style = AppType.Caption,
            color = AppColors.TextSecondary,
            maxLines = 1,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

@Composable
private fun BoxScope.Badge(text: String, alignment: Alignment) {
    Text(
        text,
        style = AppType.Badge,
        color = Color.White,
        modifier = Modifier
            .align(alignment)
            .padding(6.dp)
            .background(AppColors.Badge, RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

@Composable
private fun BoxScope.CheckCircle(selected: Boolean) {
    Box(
        Modifier
            .align(Alignment.TopEnd)
            .padding(8.dp)
            .size(22.dp)
            .background(if (selected) AppColors.Primary else Color.Black.copy(alpha = 0.35f), CircleShape)
            .border(2.dp, if (selected) AppColors.Primary else Color.White.copy(alpha = 0.85f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) Icon(AppIcons.Check, null, Modifier.size(14.dp), tint = AppColors.OnPrimary)
    }
}

@Composable
fun TilePlaceholder(modifier: Modifier = Modifier) {
    Column(modifier) {
        Box(Modifier.fillMaxWidth().height(102.dp).background(AppColors.Elevated, ThumbShape))
        Box(Modifier.padding(top = 10.dp).width(110.dp).height(14.dp).background(AppColors.Elevated, CircleShape))
        Box(Modifier.padding(top = 8.dp).width(70.dp).height(10.dp).background(AppColors.Elevated, CircleShape))
    }
}

@Composable
fun SearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val focus = remember { FocusRequester() }
    var value by remember { mutableStateOf(TextFieldValue(query, TextRange(query.length))) }
    // Focus once when the field is opened.
    LaunchedEffect(Unit) { focus.requestFocus() }
    val label = stringResource(R.string.search_videos_by_name)
    Row(
        modifier
            .fillMaxWidth()
            .height(46.dp)
            .background(AppColors.Surface, ThumbShape)
            .border(2.dp, AppColors.BorderStrong, ThumbShape)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(AppIcons.Search, null, Modifier.size(18.dp), tint = AppColors.TextPrimary)
        BasicTextField(
            value = value,
            onValueChange = {
                value = it
                onQueryChange(it.text)
            },
            singleLine = true,
            textStyle = AppType.Medium14.copy(color = AppColors.TextPrimary),
            cursorBrush = SolidColor(AppColors.Primary),
            modifier = Modifier
                .weight(1f)
                .focusRequester(focus)
                .semantics { contentDescription = label },
            decorationBox = { field ->
                if (value.text.isEmpty()) {
                    Text(stringResource(R.string.search_hint), style = AppType.Medium14, color = AppColors.TextTertiary)
                }
                field()
            },
        )
    }
}

@Composable
fun PermissionCard(blocked: Boolean, onAllow: () -> Unit, onOpenSettings: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier
            .fillMaxWidth()
            .background(AppColors.Surface, shape)
            .border(2.dp, AppColors.Border, shape)
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Mascot(size = 84.dp, face = if (blocked) MascotFace.Sleepy else MascotFace.Happy)
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(if (blocked) R.string.access_off_title else R.string.access_ask_title),
            style = AppType.Title,
            color = AppColors.TextPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(if (blocked) R.string.access_off_body else R.string.access_ask_body),
            style = AppType.Body14,
            color = AppColors.TextSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = stringResource(if (blocked) R.string.open_settings else R.string.allow_access),
            onClick = if (blocked) onOpenSettings else onAllow,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun LimitedAccessNote(onManage: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier
            .fillMaxWidth()
            .background(AppColors.Elevated, shape)
            .border(2.dp, AppColors.BorderStrong, shape)
            .padding(start = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.limited_access_note),
            style = AppType.Body14,
            color = AppColors.TextSecondary,
            modifier = Modifier.weight(1f).padding(vertical = 12.dp),
        )
        Text(
            stringResource(R.string.manage),
            style = AppType.Label,
            color = AppColors.Primary,
            modifier = Modifier
                .clip(shape)
                .clickable(role = Role.Button, onClick = onManage)
                .padding(horizontal = 14.dp, vertical = 14.dp),
        )
    }
}

/** Sleepy raisin with a message, for the empty and failed states. */
@Composable
fun EmptyMessage(message: String, modifier: Modifier = Modifier, onRetry: (() -> Unit)? = null) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Mascot(size = 84.dp, face = MascotFace.Sleepy, dryness = 1f)
        Text(message, style = AppType.Body14, color = AppColors.TextSecondary, textAlign = TextAlign.Center)
        if (onRetry != null) SecondaryButton(stringResource(R.string.try_again), onRetry)
    }
}

@Composable
fun SelectionBar(video: VideoUi, onClear: () -> Unit, onNext: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 14.dp, bottom = 10.dp)
            .background(AppColors.Elevated, shape)
            .border(2.dp, AppColors.BorderStrong, shape)
            .padding(start = 18.dp, top = 10.dp, end = 10.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.one_video_selected), style = AppType.Title, color = AppColors.TextPrimary)
            video.size?.let {
                Text(stringResource(R.string.size_in_total, it), style = AppType.Caption, color = AppColors.TextSecondary)
            }
        }
        AppIconButton(AppIcons.Close, stringResource(R.string.clear_selection), onClear, iconSize = 18.dp)
        PrimaryButton(stringResource(R.string.next), onNext)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortSheet(current: VideoSort, onPick: (VideoSort) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = SheetShape,
        containerColor = AppColors.Surface,
        scrimColor = AppColors.Scrim,
        dragHandle = { SheetHandle() },
    ) {
        SortOptions(current, onPick)
    }
}

private val SheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

/** The grab handle, and the 2 dp line that follows the sheet's rounded top. */
@Composable
private fun SheetHandle() {
    Box(
        Modifier
            .fillMaxWidth()
            .drawBehind {
                val radius = 28.dp.toPx()
                val inset = 1.dp.toPx()
                val edge = Path().apply {
                    moveTo(0f, radius)
                    quadraticTo(inset, inset, radius, inset)
                    lineTo(size.width - radius, inset)
                    quadraticTo(size.width - inset, inset, size.width, radius)
                }
                drawPath(edge, AppColors.BorderStrong, style = Stroke(inset * 2))
            }
            .padding(top = 10.dp, bottom = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(40.dp, 4.dp).background(AppColors.Grabber, CircleShape))
    }
}

@Composable
private fun SortOptions(current: VideoSort, onPick: (VideoSort) -> Unit) {
    Column(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 34.dp).selectableGroup()) {
        Text(
            stringResource(R.string.sort_by),
            style = AppType.SheetTitle,
            color = AppColors.TextPrimary,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        VideoSort.entries.forEach { sort ->
            val shape = RoundedCornerShape(18.dp)
            Box(
                Modifier
                    .padding(top = 10.dp)
                    .fillMaxWidth()
                    .clip(shape)
                    .background(AppColors.Elevated)
                    .border(2.dp, if (sort == current) AppColors.Primary else Color.Transparent, shape)
                    .selectable(sort == current, role = Role.RadioButton) { onPick(sort) }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(stringResource(sort.label), style = AppType.Title, color = AppColors.TextPrimary)
            }
        }
    }
}

private val VideoSort.label: Int
    get() = when (this) {
        VideoSort.Newest -> R.string.sort_newest
        VideoSort.Largest -> R.string.sort_largest
        VideoSort.Longest -> R.string.sort_longest
        VideoSort.Name -> R.string.sort_name
    }

private val previewVideo = VideoUi(1, "", "Beach_Sunset.mp4", "Camera", "1.84 GB", "3:12", "4K", System.currentTimeMillis())

@AppPreview
@Composable
private fun VideoTilePreview() = PreviewColumn {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        VideoTile(previewVideo, selected = false, onClick = {}, modifier = Modifier.weight(1f))
        VideoTile(previewVideo, selected = true, onClick = {}, modifier = Modifier.weight(1f))
    }
}

@AppPreview
@Composable
private fun TilePlaceholderPreview() = PreviewColumn {
    TilePlaceholder(Modifier.width(150.dp))
}

@AppPreview
@Composable
private fun SearchFieldPreview() = PreviewColumn {
    SearchField(query = "", onQueryChange = {})
    SearchField(query = "beach", onQueryChange = {})
}

@AppPreview
@Composable
private fun PermissionCardAskPreview() = PreviewColumn {
    PermissionCard(blocked = false, onAllow = {}, onOpenSettings = {})
}

@AppPreview
@Composable
private fun PermissionCardBlockedPreview() = PreviewColumn {
    PermissionCard(blocked = true, onAllow = {}, onOpenSettings = {})
}

@AppPreview
@Composable
private fun LimitedAccessNotePreview() = PreviewColumn {
    LimitedAccessNote(onManage = {})
}

@AppPreview
@Composable
private fun EmptyMessagePreview() = PreviewColumn {
    EmptyMessage(stringResource(R.string.no_match))
    EmptyMessage(stringResource(R.string.load_failed), onRetry = {})
}

@AppPreview
@Composable
private fun SelectionBarPreview() = PreviewColumn {
    SelectionBar(previewVideo, onClear = {}, onNext = {})
}

@AppPreview
@Composable
private fun SortSheetPreview() = PreviewColumn {
    Column(Modifier.background(AppColors.Surface, SheetShape)) {
        SheetHandle()
        SortOptions(current = VideoSort.Newest, onPick = {})
    }
}
