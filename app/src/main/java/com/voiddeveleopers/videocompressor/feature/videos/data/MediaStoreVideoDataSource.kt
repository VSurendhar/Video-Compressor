package com.voiddeveleopers.videocompressor.feature.videos.data

import android.content.ContentUris
import android.content.Context
import android.database.ContentObserver
import android.database.Cursor
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import com.voiddeveleopers.videocompressor.feature.videos.domain.Video
import com.voiddeveleopers.videocompressor.feature.videos.domain.VideoDataSource
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class MediaStoreVideoDataSource(private val context: Context) : VideoDataSource {

    private val resolver = context.contentResolver

    /** Values read from the file itself, kept so a broken file is only opened once. */
    private val sizes = ConcurrentHashMap<String, Long>()
    private val durations = ConcurrentHashMap<String, Long>()

    private val collection: Uri =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        }

    override fun observeVideos(): Flow<List<Video>> = callbackFlow {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                trySend(Unit)
            }
        }
        resolver.registerContentObserver(collection, true, observer)
        trySend(Unit)
        awaitClose { resolver.unregisterContentObserver(observer) }
    }
        .conflate()
        .map { query() }
        .flowOn(Dispatchers.IO)

    private fun query(): List<Video> {
        val cursor = checkNotNull(resolver.query(collection, PROJECTION, null, null, null)) {
            "MediaStore returned no cursor"
        }
        return cursor.use {
            buildList {
                while (it.moveToNext()) add(it.toVideo())
            }
        }
    }

    private fun Cursor.toVideo(): Video {
        fun index(column: String) = getColumnIndexOrThrow(column)
        fun long(column: String) = getLong(index(column))
        fun string(column: String) = getString(index(column))

        val id = long(MediaStore.Video.Media._ID)
        val uri = ContentUris.withAppendedId(collection, id)
        val folderName = string(BUCKET_NAME)?.takeUnless { it.isBlank() || it == "0" }
        val taken = long(DATE_TAKEN)
        return Video(
            id = id,
            uri = uri.toString(),
            name = string(MediaStore.Video.Media.DISPLAY_NAME) ?: uri.lastPathSegment.orEmpty(),
            folderId = string(BUCKET_ID) ?: folderName.orEmpty(),
            folderName = folderName,
            sizeBytes = long(MediaStore.Video.Media.SIZE).takeIf { it > 0 } ?: readSize(uri),
            durationMs = long(DURATION).takeIf { it > 0 } ?: readDuration(uri),
            width = getInt(index(MediaStore.Video.Media.WIDTH)),
            height = getInt(index(MediaStore.Video.Media.HEIGHT)),
            // DATE_TAKEN is in milliseconds, DATE_ADDED in seconds.
            dateMillis = taken.takeIf { it > 0 } ?: (long(MediaStore.Video.Media.DATE_ADDED) * 1000),
        )
    }

    private fun readSize(uri: Uri): Long = sizes.getOrPut(uri.toString()) {
        runCatching { resolver.openFileDescriptor(uri, "r")?.use { it.statSize } }
            .getOrNull()?.coerceAtLeast(0) ?: 0
    }

    private fun readDuration(uri: Uri): Long = durations.getOrPut(uri.toString()) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0
        } catch (_: RuntimeException) {
            0
        } finally {
            retriever.release()
        }
    }

    private companion object {
        // The names behind constants that only became public on newer API levels.
        const val BUCKET_ID = "bucket_id"
        const val BUCKET_NAME = "bucket_display_name"
        const val DATE_TAKEN = "datetaken"
        const val DURATION = "duration"

        val PROJECTION = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.SIZE,
            DURATION,
            MediaStore.Video.Media.WIDTH,
            MediaStore.Video.Media.HEIGHT,
            MediaStore.Video.Media.DATE_ADDED,
            DATE_TAKEN,
            BUCKET_ID,
            BUCKET_NAME,
        )
    }
}
