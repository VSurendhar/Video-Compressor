package com.voiddeveleopers.videocompressor.core.designsystem

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.launch

enum class MascotFace { Happy, Sleepy }

/**
 * Raisin, drawn from the SVG paths in the design system.
 * [dryness] goes from 0 (green grape) to 1 (golden raisin).
 */
@Composable
fun Mascot(
    size: Dp,
    modifier: Modifier = Modifier,
    face: MascotFace = MascotFace.Happy,
    dryness: Float = 0f,
    squishOnTap: Boolean = false,
) {
    val context = LocalContext.current
    val animate = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
    val art = remember(dryness) { MascotArt(dryness) }
    val bob = if (animate) rememberBob() else remember { mutableFloatStateOf(0f) }
    val blink = if (animate) rememberBlink() else remember { mutableFloatStateOf(1f) }
    val squish = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val tap = if (squishOnTap && animate) {
        Modifier.clickable(remember { MutableInteractionSource() }, indication = null) {
            scope.launch {
                squish.snapTo(0f)
                squish.animateTo(1f, tween(500, easing = LinearOutSlowInEasing))
            }
        }
    } else {
        Modifier
    }

    Canvas(
        modifier
            .size(size)
            .then(tap)
            .graphicsLayer {
                translationY = bob.value * density
                val (x, y) = squishScale(squish.value)
                scaleX = x
                scaleY = y
                transformOrigin = TransformOrigin(0.5f, 0.93f)
            },
    ) {
        scale(this.size.width / 200f, pivot = Offset.Zero) { art.draw(this, face, blink.value) }
    }
}

@Composable
private fun rememberBob(): State<Float> = rememberInfiniteTransition(label = "bob").animateFloat(
    initialValue = 0f,
    targetValue = -4f,
    animationSpec = infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    label = "bob",
)

@Composable
private fun rememberBlink(): State<Float> = rememberInfiniteTransition(label = "blink").animateFloat(
    initialValue = 1f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
        keyframes {
            durationMillis = 5000
            1f at 4600 using LinearEasing
            0.1f at 4750 using LinearEasing
            1f at 4900
        },
    ),
    label = "blink",
)

/** The design's squish keyframes: wide and flat, then tall and thin, then rest. */
private fun squishScale(t: Float): Pair<Float, Float> {
    fun between(a: Float, b: Float, f: Float) = a + (b - a) * f
    return when {
        t < 0.3f -> between(1f, 1.16f, t / 0.3f) to between(1f, 0.82f, t / 0.3f)
        t < 0.6f -> between(1.16f, 0.94f, (t - 0.3f) / 0.3f) to between(0.82f, 1.08f, (t - 0.3f) / 0.3f)
        else -> between(0.94f, 1f, (t - 0.6f) / 0.4f) to between(1.08f, 1f, (t - 0.6f) / 0.4f)
    }
}

private val Ink = Color(0xFF1D1507)
private val Mouth = Color(0xFF2A0F0A)
private val Blush = Color(0x73FF8FA3)

private fun path(data: String): Path = PathParser().parsePathString(data).toPath()

/** Paths and colours are built once per dryness, not on every frame. */
private class MascotArt(private val p: Float) {
    private fun mix(from: Long, to: Long) = lerp(Color(from), Color(to), p)

    private val light = mix(0xFFCBEE86, 0xFFFFD95E)
    private val dark = mix(0xFF5BA03A, 0xFFE8A218)
    private val edge = mix(0xFF4A8A30, 0xFFBC7B0C)
    private val arm = mix(0xFF4F9633, 0xFFEBA81C)
    private val foot = mix(0xFF2F5A1C, 0xFFB8780E)
    private val leaf = mix(0xFF7FCB4B, 0xFF8FC24A)
    private val stem = mix(0xFF6F5A2A, 0xFF9A7420)

    private val body = bodyPath()
    private val skin = Brush.radialGradient(listOf(light, dark), center = Offset(76f, 75f), radius = 133f)
    private val stemMain = path("M100 38C100 26 104 16 112 8")
    private val stemCurl = path("M101 32C88 24 76 30 80 39C83 45 91 41 88 35")
    private val leafShape = path("M108 16C120 -2 146 2 152 22C134 33 114 30 108 16Z")
    private val leafVein = path("M112 18C124 14 138 14 148 20")
    private val smile = path("M86 138Q100 153 114 138")
    private val closedEyes = path("M62 110Q76 124 90 110M110 110Q124 124 138 110")
    private val snore = path("M150 46h12l-12 13h12")
    private val wrinkles = listOf(
        "M40 70Q100 52 160 70", "M30 88Q100 68 170 88", "M28 106Q42 98 56 104", "M144 104Q158 98 172 106",
        "M30 128Q44 120 58 126", "M142 126Q156 120 170 128", "M34 148Q100 160 166 148", "M46 164Q100 176 154 164",
        "M84 50Q100 58 118 50", "M60 84Q70 78 80 84", "M122 84Q132 78 142 84",
    ).map(::path)

    private fun bodyPath(): Path {
        val n = 28
        val points = List(n) { i ->
            val a = i / n.toDouble() * PI * 2
            val w = 1 + p * (0.008 * sin(3 * a + 0.6) + 0.012 * sin(7 * a + 1.7) + 0.01 * sin(11 * a + 0.3))
            Offset((100 + 74 * w * cos(a)).toFloat(), (108 + 74 * w * sin(a)).toFloat())
        }
        return Path().apply {
            moveTo(points[0].x, points[0].y)
            for (i in 0 until n) {
                val p0 = points[(i - 1 + n) % n]
                val p1 = points[i]
                val p2 = points[(i + 1) % n]
                val p3 = points[(i + 2) % n]
                val c1 = p1 + (p2 - p0) / 6f
                val c2 = p2 - (p3 - p1) / 6f
                cubicTo(c1.x, c1.y, c2.x, c2.y, p2.x, p2.y)
            }
            close()
        }
    }

    private fun line(width: Float) = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)

    private fun DrawScope.oval(color: Color, cx: Float, cy: Float, rx: Float, ry: Float, degrees: Float = 0f) {
        rotate(degrees, Offset(cx, cy)) {
            drawOval(color, Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2))
        }
    }

    fun draw(scope: DrawScope, face: MascotFace, blink: Float) = with(scope) {
        oval(Color.Black.copy(alpha = 0.4f), 100f, 191f, 50f, 6f)
        oval(foot, 78f, 182f, 15f, 8f)
        oval(foot, 122f, 182f, 15f, 8f)
        oval(arm, 24f, 130f, 9f, 16f, -16f)
        oval(arm, 176f, 130f, 9f, 16f, 16f)
        drawPath(stemMain, stem, style = line(6f))
        drawPath(stemCurl, stem, style = line(3f))
        drawPath(leafShape, leaf)
        drawPath(leafVein, Color.Black.copy(alpha = 0.2f), style = line(2f))
        drawPath(body, skin)
        drawPath(body, edge, style = line(2f))
        if (p > 0f) {
            wrinkles.forEach { wrinkle ->
                drawPath(wrinkle, Color(0xFFA86400).copy(alpha = 0.42f * p * 0.95f), style = line(1.9f))
                translate(1.2f, 2.2f) {
                    drawPath(wrinkle, Color(0xFFFFF3C4).copy(alpha = 0.5f * p * 0.95f), style = line(1.3f))
                }
            }
        }
        oval(Color.White.copy(alpha = 0.5f - 0.2f * p), 64f, 64f, 19f, 10f, -30f)
        drawCircle(Color.White.copy(alpha = 0.5f - 0.4f * p), 3.2f, Offset(86f, 50f))
        oval(Blush, 57f, 134f, 9f, 5.5f)
        oval(Blush, 143f, 134f, 9f, 5.5f)
        when (face) {
            MascotFace.Happy -> {
                scale(1f, blink, pivot = Offset(100f, 112f)) {
                    drawCircle(Color.White, 13f, Offset(76f, 112f))
                    drawCircle(Color.White, 13f, Offset(124f, 112f))
                    drawCircle(Ink, 7f, Offset(79f, 114f))
                    drawCircle(Ink, 7f, Offset(121f, 114f))
                    drawCircle(Color.White, 2.5f, Offset(81.5f, 111f))
                    drawCircle(Color.White, 2.5f, Offset(123.5f, 111f))
                }
                drawPath(smile, Ink, style = line(4.5f))
            }
            MascotFace.Sleepy -> {
                drawPath(closedEyes, Ink, style = line(5.5f))
                oval(Mouth, 100f, 144f, 5f, 6f)
                drawPath(snore, AppColors.TextPrimary, style = line(3.5f))
            }
        }
    }
}

@AppPreview
@Composable
private fun MascotPreview() = PreviewColumn {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Mascot(size = 84.dp)
        Mascot(size = 84.dp, face = MascotFace.Sleepy)
        Mascot(size = 84.dp, dryness = 0.5f)
        Mascot(size = 84.dp, dryness = 1f)
    }
}
