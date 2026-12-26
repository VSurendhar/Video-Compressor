package com.voiddeveleopers.videocompressor.feature.settings.presentation.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.voiddeveleopers.videocompressor.R
import com.voiddeveleopers.videocompressor.core.designsystem.AppChip
import com.voiddeveleopers.videocompressor.core.designsystem.AppColors
import com.voiddeveleopers.videocompressor.core.designsystem.AppPreview
import com.voiddeveleopers.videocompressor.core.designsystem.AppType
import com.voiddeveleopers.videocompressor.core.designsystem.VideoCompressorTheme
import com.voiddeveleopers.videocompressor.feature.settings.helper.folderLabel
import com.voiddeveleopers.videocompressor.feature.settings.helper.isOnDeviceStorage
import com.voiddeveleopers.videocompressor.feature.settings.models.Codec
import com.voiddeveleopers.videocompressor.feature.settings.presentation.components.ClickRow
import com.voiddeveleopers.videocompressor.feature.settings.presentation.components.RowDivider
import com.voiddeveleopers.videocompressor.feature.settings.presentation.components.SettingsAction
import com.voiddeveleopers.videocompressor.feature.settings.presentation.components.SettingsGroup
import com.voiddeveleopers.videocompressor.feature.settings.presentation.components.SettingsRow
import com.voiddeveleopers.videocompressor.feature.settings.presentation.components.SettingsState
import com.voiddeveleopers.videocompressor.feature.settings.presentation.components.SwitchRow
import com.voiddeveleopers.videocompressor.feature.settings.presentation.components.TrustCard
import com.voiddeveleopers.videocompressor.feature.settings.presentation.components.rememberNotificationRequest
import com.voiddeveleopers.videocompressor.feature.settings.presentation.viewmodel.SettingsViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingsRoot(bottomBar: @Composable () -> Unit, viewModel: SettingsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val requestNotifications = rememberNotificationRequest(viewModel::onAction)
    val picker = remember {
        object : ActivityResultContracts.OpenDocumentTree() {
            // Hides cloud providers. An SD card can still show, so the result is checked too.
            override fun createIntent(context: Context, input: Uri?) =
                super.createIntent(context, input).putExtra(Intent.EXTRA_LOCAL_ONLY, true)
        }
    }
    val folderPicker = rememberLauncherForActivityResult(picker) { uri ->
        when {
            uri == null -> Unit
            isOnDeviceStorage(uri) -> viewModel.onAction(SettingsAction.OnSaveFolderPick(uri.toString()))
            else -> Toast.makeText(context, R.string.internal_folders_only, Toast.LENGTH_LONG).show()
        }
    }
    val folderName = remember(state.settings.saveFolderUri) {
        state.settings.saveFolderUri?.let { folderLabel(context, it.toUri()) }
    }
    val version = remember { context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty() }

    SettingsScreen(
        state = state,
        folderName = folderName,
        version = version,
        onAction = viewModel::onAction,
        onNotifyOn = requestNotifications,
        onPickFolder = { folderPicker.launch(state.settings.saveFolderUri?.toUri()) },
        bottomBar = bottomBar,
    )
}

@Composable
fun SettingsScreen(
    state: SettingsState,
    folderName: String?,
    version: String,
    onAction: (SettingsAction) -> Unit,
    onNotifyOn: () -> Unit,
    onPickFolder: () -> Unit,
    bottomBar: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp)) {
            Text(
                stringResource(R.string.tab_settings),
                style = AppType.ScreenTitle,
                color = AppColors.TextPrimary,
                modifier = Modifier.padding(bottom = 20.dp),
            )
            TrustCard(stringResource(R.string.trust_title), stringResource(R.string.trust_body))

            SettingsGroup(stringResource(R.string.settings_defaults)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.codec_title), style = AppType.Label, color = AppColors.TextPrimary)
                    FlowRow(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Codec.entries.forEach { codec ->
                            AppChip(
                                codec.label,
                                selected = codec == state.settings.codec,
                                onClick = { onAction(SettingsAction.OnCodecPick(codec)) },
                            )
                        }
                    }
                }
                RowDivider()
                SwitchRow(
                    stringResource(R.string.keep_date_title),
                    stringResource(R.string.keep_date_body),
                    checked = state.settings.keepDateAndLocation,
                    onChange = { onAction(SettingsAction.OnKeepDateChange(it)) },
                )
                RowDivider()
                SwitchRow(
                    stringResource(R.string.notify_title),
                    stringResource(R.string.notify_body),
                    checked = state.notifyOn,
                    onChange = { on -> if (on) onNotifyOn() else onAction(SettingsAction.OnNotifyChange(false)) },
                )
            }

            SettingsGroup(stringResource(R.string.settings_saving)) {
                ClickRow(
                    stringResource(R.string.save_to),
                    folderName ?: stringResource(R.string.default_save_folder),
                    onPickFolder,
                )
            }

            SettingsGroup(stringResource(R.string.settings_about)) {
                SettingsRow(stringResource(R.string.app_name), stringResource(R.string.version_name, version))
            }
        }
        bottomBar()
    }
}

@AppPreview
@Composable
private fun SettingsPreview() = VideoCompressorTheme {
    SettingsScreen(SettingsState(), null, "1.0", {}, {}, {}, {})
}
