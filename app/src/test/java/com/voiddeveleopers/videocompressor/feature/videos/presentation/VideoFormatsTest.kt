package com.voiddeveleopers.videocompressor.feature.videos.presentation

import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.VideoFormats

class VideoFormatsTest {
    @Test
    fun sizes() {
        assertEquals("1.84 GB", VideoFormats.size(1_840_000_000))
        assertEquals("286 MB", VideoFormats.size(286_000_000))
        assertEquals("16.4 MB", VideoFormats.size(16_400_000))
        assertEquals("1.00 GB", VideoFormats.size(999_700_000))
        assertNull(VideoFormats.size(0))
    }

    @Test
    fun durations() {
        assertEquals("0:48", VideoFormats.duration(48_000))
        assertEquals("52:00", VideoFormats.duration(3_120_000))
        assertEquals("1:02:09", VideoFormats.duration(3_729_000))
        assertNull(VideoFormats.duration(0))
    }

    @Test
    fun resolutionsUseTheShorterSide() {
        assertEquals("4K", VideoFormats.resolution(3840, 2160))
        assertEquals("1440p", VideoFormats.resolution(2560, 1440))
        assertEquals("1080p", VideoFormats.resolution(1080, 2400))
        assertEquals("720p", VideoFormats.resolution(1280, 720))
        assertEquals("480p", VideoFormats.resolution(854, 480))
        assertNull(VideoFormats.resolution(0, 0))
    }

    @Test
    fun dates() {
        val utc = TimeZone.getTimeZone("UTC")
        fun at(year: Int, month: Int, day: Int) = Calendar.getInstance(utc).apply {
            clear()
            set(year, month, day, 12, 0)
        }.timeInMillis
        val now = at(2026, Calendar.JANUARY, 1)
        fun format(millis: Long) = VideoFormats.date(millis, now, "Today", "Yesterday", utc)

        assertEquals("Today", format(now))
        assertEquals("Yesterday", format(at(2025, Calendar.DECEMBER, 31)))
        assertEquals("Nov 8, 2025", format(at(2025, Calendar.NOVEMBER, 8)))
        assertNull(format(0))
    }
}
