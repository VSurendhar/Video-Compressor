package com.voiddeveleopers.videocompressor.feature.videos.presentation.components

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect

private val permissions: Array<String> = when {
    Build.VERSION.SDK_INT >= 34 ->
        arrayOf(Manifest.permission.READ_MEDIA_VIDEO, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
    Build.VERSION.SDK_INT >= 33 -> arrayOf(Manifest.permission.READ_MEDIA_VIDEO)
    else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
}

private fun Context.granted(permission: String) =
    ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

private fun Context.permissionSnapshot(activity: Activity?): PermissionSnapshot {
    val main = permissions.first()
    return PermissionSnapshot(
        full = granted(main),
        partial = Build.VERSION.SDK_INT >= 34 && granted(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED),
        rationale = activity?.let { ActivityCompat.shouldShowRequestPermissionRationale(it, main) } == true,
    )
}

/** Keeps the access state current and returns the function that opens the system dialog. */
@Composable
fun rememberVideoAccessRequest(onAction: (VideosAction) -> Unit): () -> Unit {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        onAction(VideosAction.OnAccessResult(context.permissionSnapshot(activity)))
    }
    // Runs on every return to the app, including from Settings.
    LifecycleResumeEffect(Unit) {
        onAction(VideosAction.OnAccessCheck(context.permissionSnapshot(activity)))
        onPauseOrDispose {}
    }
    return { launcher.launch(permissions) }
}

fun Context.openAppSettings() {
    startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )
}
