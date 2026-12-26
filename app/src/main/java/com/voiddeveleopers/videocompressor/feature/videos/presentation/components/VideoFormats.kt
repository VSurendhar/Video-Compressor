package com.voiddeveleopers.videocompressor.feature.videos.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.voiddeveleopers.videocompressor.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToLong

/** Display rules from section 4 of spec/video_screen.md. Unknown values give null. */
object VideoFormats {

    fun size(bytes: Long): String? {
        if (bytes <= 0) return null
        val mb = bytes / 1_000_000.0
        return when {
            mb.roundToLong() >= 1000 -> String.format(Locale.US, "%.2f GB", mb / 1000)
            mb >= 100 -> "${mb.roundToLong()} MB"
            else -> String.format(Locale.US, "%.1f MB", mb)
        }
    }

    fun duration(millis: Long): String? {
        if (millis <= 0) return null
        val total = (millis / 1000.0).roundToLong()
        val hours = total / 3600
        val minutes = total % 3600 / 60
        val seconds = total % 60
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%d:%02d", minutes, seconds)
        }
    }

    fun resolution(width: Int, height: Int): String? {
        val side = minOf(width, height)
        return when {
            side <= 0 -> null
            side >= 2000 -> "4K"
            side >= 1400 -> "1440p"
            side >= 1000 -> "1080p"
            side >= 700 -> "720p"
            else -> "${side}p"
        }
    }

    /** [date] with the current time and the translated words. */
    @Composable
    fun dateLabel(millis: Long): String? = date(
        millis = millis,
        now = System.currentTimeMillis(),
        today = stringResource(R.string.date_today),
        yesterday = stringResource(R.string.date_yesterday),
    )

    fun date(millis: Long, now: Long, today: String, yesterday: String, zone: TimeZone = TimeZone.getDefault()): String? {
        if (millis <= 0) return null
        fun calendar(time: Long) = Calendar.getInstance(zone, Locale.US).apply { timeInMillis = time }
        fun Calendar.sameDayAs(other: Calendar) =
            get(Calendar.YEAR) == other.get(Calendar.YEAR) && get(Calendar.DAY_OF_YEAR) == other.get(Calendar.DAY_OF_YEAR)

        val date = calendar(millis)
        val current = calendar(now)
        if (date.sameDayAs(current)) return today
        if (date.sameDayAs(calendar(now).apply { add(Calendar.DAY_OF_YEAR, -1) })) return yesterday
        val pattern = if (date.get(Calendar.YEAR) == current.get(Calendar.YEAR)) "MMM d" else "MMM d, yyyy"
        return SimpleDateFormat(pattern, Locale.US).apply { timeZone = zone }.format(Date(millis))
    }
}
