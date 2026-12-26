package com.voiddeveleopers.videocompressor

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.voiddeveleopers.videocompressor.core.designsystem.AppColors
import com.voiddeveleopers.videocompressor.core.designsystem.AppIcons
import com.voiddeveleopers.videocompressor.core.designsystem.AppPreview
import com.voiddeveleopers.videocompressor.core.designsystem.AppType
import com.voiddeveleopers.videocompressor.core.designsystem.SecondaryButton
import com.voiddeveleopers.videocompressor.core.designsystem.VideoCompressorTheme
import com.voiddeveleopers.videocompressor.feature.settings.presentation.components.SettingsRoute
import com.voiddeveleopers.videocompressor.feature.settings.presentation.components.settingsGraph
import kotlinx.serialization.Serializable
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.VideosRoute
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.videosGraph

@Serializable
private data object SavedRoute

@Serializable
private data class OptionsRoute(val videoId: Long)

private enum class Tab(val route: Any, val label: Int, val icon: ImageVector) {
    Videos(VideosRoute, R.string.tab_videos, AppIcons.Grid),
    Saved(SavedRoute, R.string.tab_saved, AppIcons.Jar),
    Settings(SettingsRoute, R.string.tab_settings, AppIcons.Gear),
}

/** The app's navigation graph. Saved and Options are placeholders until they have a spec. */
@Composable
fun AppRoot() {
    val navController = rememberNavController()

    Box(
        Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            // The bottom inset belongs to the navigation bar.
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
    ) {
        NavHost(
            navController = navController,
            startDestination = VideosRoute,
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
        ) {
            videosGraph(
                onNext = { navController.navigate(OptionsRoute(it)) { launchSingleTop = true } },
                bottomBar = { BottomBar(Tab.Videos, navController::openTab) },
            )
            composable<SavedRoute> { TabPlaceholder(Tab.Saved, navController::openTab) }
            settingsGraph(bottomBar = { BottomBar(Tab.Settings, navController::openTab) })
            composable<OptionsRoute> {
                Placeholder(stringResource(R.string.options_title)) {
                    // Ignores a second tap while the screen is already leaving.
                    SecondaryButton(
                        stringResource(R.string.back),
                        dropUnlessResumed { navController.popBackStack() },
                    )
                }
            }
        }
    }
}

/** Keeps one copy of each tab, restores its state, and lets Back return to Videos. */
private fun NavController.openTab(tab: Tab) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun TabPlaceholder(tab: Tab, onPick: (Tab) -> Unit) {
    Column {
        Box(Modifier.weight(1f)) { Placeholder(stringResource(tab.label)) }
        BottomBar(tab, onPick)
    }
}

@Composable
private fun Placeholder(title: String, action: @Composable () -> Unit = {}) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, style = AppType.ScreenTitle, color = AppColors.TextPrimary)
        Text(
            stringResource(R.string.coming_soon),
            style = AppType.Body14,
            color = AppColors.TextSecondary
        )
        action()
    }
}

@Composable
private fun BottomBar(current: Tab, onPick: (Tab) -> Unit) {
    val inset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Column(Modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(AppColors.Border)
        )
        Row(Modifier.padding(start = 14.dp, top = 8.dp, end = 14.dp, bottom = inset)) {
            Tab.entries.forEach { tab ->
                val selected = tab == current
                val color = if (selected) AppColors.Primary else AppColors.TextSecondary
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .selectable(selected, role = Role.Tab) { onPick(tab) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(tab.icon, null, Modifier.size(22.dp), tint = color)
                    Text(
                        stringResource(tab.label),
                        style = if (selected) AppType.NavSelected else AppType.NavUnSelected,
                        color = color,
                    )
                }
            }
        }
    }
}

@AppPreview
@Composable
private fun PlaceholderPreview() = VideoCompressorTheme {
    Box(Modifier.height(240.dp)) { Placeholder("Saved") }
}

@AppPreview
@Composable
private fun BottomBarPreview() = VideoCompressorTheme {
    BottomBar(current = Tab.Videos, onPick = {})
}
