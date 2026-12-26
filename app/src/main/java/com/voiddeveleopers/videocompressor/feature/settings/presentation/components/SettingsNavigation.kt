package com.voiddeveleopers.videocompressor.feature.settings.presentation.components

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.voiddeveleopers.videocompressor.feature.settings.presentation.ui.SettingsRoot
import kotlinx.serialization.Serializable

@Serializable
data object SettingsRoute

fun NavGraphBuilder.settingsGraph(bottomBar: @Composable () -> Unit) {
    composable<SettingsRoute> {
        SettingsRoot(bottomBar = bottomBar)
    }
}
