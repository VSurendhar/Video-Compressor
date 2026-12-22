package com.voiddeveleopers.videocompressor.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.voiddeveleopers.videocompressor.R

/** Colours from spec/design-system.html. The app is dark only. */
object AppColors {
    val Background = Color(0xFF0A0A0B)
    val Surface = Color(0xFF141415)
    val Elevated = Color(0xFF1D1D1F)
    val Bright = Color(0xFF2A2A2D)
    val Border = Color(0xFF262628)
    val BorderStrong = Color(0xFF3A3A3E)
    val Primary = Color(0xFFB4E763)
    val OnPrimary = Color(0xFF0F1A03)
    val TextPrimary = Color(0xFFF3F3F1)
    val TextSecondary = Color(0xFFA2A2A8)
    val TextTertiary = Color(0xFF7E7E85)
    val Grabber = Color(0xFF4A4A50)
    val Badge = Color(0xB8000000)
    val Scrim = Color(0xA8000000)
}

private val Display = FontFamily(Font(R.font.bricolage_bold, FontWeight.Bold))

private val Body = FontFamily(
    Font(R.font.figtree_regular, FontWeight.Normal),
    Font(R.font.figtree_medium, FontWeight.Medium),
    Font(R.font.figtree_semibold, FontWeight.SemiBold),
    Font(R.font.figtree_bold, FontWeight.Bold),
)

private fun body(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontFamily = Body, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp)

object AppType {
    val ScreenTitle = TextStyle(
        fontFamily = Display, fontWeight = FontWeight.Bold,
        fontSize = 24.sp, lineHeight = 26.sp, letterSpacing = (-0.01).em,
    )
    val SheetTitle = TextStyle(
        fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 28.sp,
    )
    val Title = body(16, 22, FontWeight.SemiBold)
    val Button = body(16, 22, FontWeight.Bold)
    val Body14 = body(14, 20)
    val Medium14 = body(14, 20, FontWeight.Medium)
    val Label = body(14, 20, FontWeight.SemiBold)
    val Caption = body(12, 16)
    val Badge = body(12, 16, FontWeight.SemiBold).copy(fontFeatureSettings = "tnum")
    val NavUnSelected = body(12, 16, FontWeight.Medium)
    val NavSelected = body(12, 16, FontWeight.SemiBold)
}

private val Scheme = darkColorScheme(
    primary = AppColors.Primary,
    onPrimary = AppColors.OnPrimary,
    background = AppColors.Background,
    onBackground = AppColors.TextPrimary,
    surface = AppColors.Surface,
    onSurface = AppColors.TextPrimary,
    onSurfaceVariant = AppColors.TextSecondary,
    surfaceContainerLow = AppColors.Surface,
    surfaceContainerHigh = AppColors.Elevated,
    outline = AppColors.BorderStrong,
    outlineVariant = AppColors.Border,
    scrim = Color.Black,
)

@Composable
fun VideoCompressorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Scheme,
        typography = Typography(bodyLarge = AppType.Body14, bodyMedium = AppType.Body14),
        content = content,
    )
}
