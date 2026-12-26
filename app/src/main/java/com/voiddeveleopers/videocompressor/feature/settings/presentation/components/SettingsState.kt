package com.voiddeveleopers.videocompressor.feature.settings.presentation.components

import com.voiddeveleopers.videocompressor.feature.settings.models.Codec
import com.voiddeveleopers.videocompressor.feature.settings.models.Settings

data class SettingsState(
    val settings: Settings = Settings(),
    val notificationsAllowed: Boolean = false,
) {
    val notifyOn: Boolean get() = settings.notifyWhenDone && notificationsAllowed
}

sealed interface SettingsAction {
    data class OnCodecPick(val codec: Codec) : SettingsAction
    data class OnKeepDateChange(val on: Boolean) : SettingsAction
    data class OnNotifyChange(val on: Boolean) : SettingsAction
    data class OnNotificationCheck(val allowed: Boolean) : SettingsAction
    data class OnSaveFolderPick(val uri: String) : SettingsAction
}
