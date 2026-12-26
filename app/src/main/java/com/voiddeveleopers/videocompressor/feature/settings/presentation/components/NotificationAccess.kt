package com.voiddeveleopers.videocompressor.feature.settings.presentation.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect

// The permission exists from Android 13. Older versions need none.
private fun Context.notificationsAllowed() =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    } else {
        true
    }

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun Context.openNotificationSettings() {
    startActivity(
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName),
    )
}

/** Returns what to do when the user turns the notification switch on. */
@Composable
fun rememberNotificationRequest(onAction: (SettingsAction) -> Unit): () -> Unit {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        onAction(SettingsAction.OnNotificationCheck(context.notificationsAllowed()))
        if (granted) {
            onAction(SettingsAction.OnNotifyChange(true))
        } else if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && activity != null &&
            !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.POST_NOTIFICATIONS)
        ) {
            // Android will not show the dialog again.
            context.openNotificationSettings()
        }
    }
    // Notifications can be turned off in Settings at any time.
    LifecycleResumeEffect(Unit) {
        onAction(SettingsAction.OnNotificationCheck(context.notificationsAllowed()))
        onPauseOrDispose {}
    }
    return {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !context.notificationsAllowed()) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onAction(SettingsAction.OnNotifyChange(true))
        }
    }
}
