package com.voiddeveleopers.videocompressor.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

object AppIcons {
    val Search = icon("search", "M4.5 11a6.5 6.5 0 1 0 13 0a6.5 6.5 0 1 0 -13 0", "M16 16l5 5")
    val Sort = icon("sort", "M4 7h16M7 12h10M10 17h4")
    val Close = icon("close", "M6 6l12 12M18 6L6 18")
    val Check = icon("check", "M5 12.5l4.5 4.5L19 7.5", width = 3f)
    val Grid = icon(
        "grid",
        square(4f, 4f), square(13.5f, 4f), square(4f, 13.5f), square(13.5f, 13.5f),
    )
    val Jar = icon("jar", "M8 3.5h8M7 7h10v12a2.5 2.5 0 0 1-2.5 2.5h-5A2.5 2.5 0 0 1 7 19z", "M7 11h10")
    val Lock = icon(
        "lock",
        "M7.5 11h9a2.5 2.5 0 0 1 2.5 2.5v4a2.5 2.5 0 0 1 -2.5 2.5h-9a2.5 2.5 0 0 1 -2.5 -2.5v-4a2.5 2.5 0 0 1 2.5 -2.5z",
        "M8 11V8a4 4 0 0 1 8 0v3",
    )
    val Gear = icon(
        "gear",
        "M9 12a3 3 0 1 0 6 0a3 3 0 1 0 -6 0",
        "M12 3v3M12 18v3M3 12h3M18 12h3M5.6 5.6l2.1 2.1M16.3 16.3l2.1 2.1M18.4 5.6l-2.1 2.1M7.7 16.3l-2.1 2.1",
    )

    /** A 6.5 x 6.5 square with a corner radius of 2. */
    private fun square(x: Float, y: Float) =
        "M${x + 2} ${y}h2.5a2 2 0 0 1 2 2v2.5a2 2 0 0 1 -2 2h-2.5a2 2 0 0 1 -2 -2v-2.5a2 2 0 0 1 2 -2z"

    private fun icon(name: String, vararg paths: String, width: Float = 2f): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            paths.forEach {
                addPath(
                    pathData = addPathNodes(it),
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = width,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }.build()
}

@AppPreview
@Composable
private fun AppIconsPreview() = PreviewColumn {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        with(AppIcons) {
            listOf(Search, Sort, Close, Check, Grid, Jar, Lock, Gear).forEach {
                Icon(it, it.name, tint = AppColors.TextPrimary)
            }
        }
    }
}
