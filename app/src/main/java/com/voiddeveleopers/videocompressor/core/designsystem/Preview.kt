package com.voiddeveleopers.videocompressor.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** A phone-width preview on the app's background. */
@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B, widthDp = 360)
annotation class AppPreview

/** Themes and pads a component preview, stacking its variants. */
@Composable
internal fun PreviewColumn(content: @Composable () -> Unit) {
    VideoCompressorTheme {
        Column(
            Modifier.background(AppColors.Background).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) { content() }
    }
}
