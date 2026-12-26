package com.voiddeveleopers.videocompressor.feature.settings.models

data class Settings(
    val codec: Codec = Codec.H264,
    val keepDateAndLocation: Boolean = true,
    /** What the user asked for. It only counts while notifications are allowed. */
    val notifyWhenDone: Boolean = false,
    /** A folder picked by the user. Null means Movies/Video Compressor. */
    val saveFolderUri: String? = null,
)
