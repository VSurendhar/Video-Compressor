package com.voiddeveleopers.videocompressor.feature.settings.domain

import com.voiddeveleopers.videocompressor.feature.settings.models.Settings
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val settings: StateFlow<Settings>

    fun update(transform: (Settings) -> Settings)

    /** Keeps access to a folder from the system picker and makes it the save folder. */
    fun setSaveFolder(uri: String)
}
