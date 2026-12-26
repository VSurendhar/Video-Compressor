package com.voiddeveleopers.videocompressor.feature.settings.data

import android.content.Context
import android.content.Intent
import androidx.core.content.edit
import androidx.core.net.toUri
import com.voiddeveleopers.videocompressor.feature.settings.domain.SettingsRepository
import com.voiddeveleopers.videocompressor.feature.settings.helper.isOnDeviceStorage
import com.voiddeveleopers.videocompressor.feature.settings.models.Codec
import com.voiddeveleopers.videocompressor.feature.settings.models.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SharedPrefsSettingsRepository(private val context: Context) : SettingsRepository {

    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(read())
    override val settings = _settings.asStateFlow()

    override fun update(transform: (Settings) -> Settings) {
        val new = transform(_settings.value)
        prefs.edit {
            putString(KEY_CODEC, new.codec.name)
            putBoolean(KEY_KEEP_DATE, new.keepDateAndLocation)
            putBoolean(KEY_NOTIFY, new.notifyWhenDone)
            putString(KEY_FOLDER, new.saveFolderUri)
        }
        _settings.value = new
    }

    override fun setSaveFolder(uri: String) {
        val resolver = context.contentResolver
        resolver.takePersistableUriPermission(uri.toUri(), ACCESS)
        // Android limits how many folders an app may keep, so give the old one back.
        _settings.value.saveFolderUri?.takeIf { it != uri }?.let { old ->
            runCatching { resolver.releasePersistableUriPermission(old.toUri(), ACCESS) }
        }
        update { it.copy(saveFolderUri = uri) }
    }

    private fun read(): Settings {
        val defaults = Settings()
        // A restored backup or revoked access leaves a folder we can no longer write to.
        val writable = context.contentResolver.persistedUriPermissions
            .filter { it.isWritePermission }
            .map { it.uri.toString() }
        return Settings(
            codec = Codec.entries.firstOrNull { it.name == prefs.getString(KEY_CODEC, null) } ?: defaults.codec,
            keepDateAndLocation = prefs.getBoolean(KEY_KEEP_DATE, defaults.keepDateAndLocation),
            notifyWhenDone = prefs.getBoolean(KEY_NOTIFY, defaults.notifyWhenDone),
            saveFolderUri = prefs.getString(KEY_FOLDER, null)?.takeIf { it in writable && isOnDeviceStorage(it.toUri()) },
        )
    }

    private companion object {
        const val ACCESS = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        const val KEY_CODEC = "codec"
        const val KEY_KEEP_DATE = "keepDateAndLocation"
        const val KEY_NOTIFY = "notifyWhenDone"
        const val KEY_FOLDER = "saveFolderUri"
    }
}
