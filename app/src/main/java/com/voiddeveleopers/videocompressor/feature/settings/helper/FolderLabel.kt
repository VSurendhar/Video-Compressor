package com.voiddeveleopers.videocompressor.feature.settings.helper

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import com.voiddeveleopers.videocompressor.R

/** The path of a folder in device storage, for example "Movies/Trips". */
fun folderLabel(context: Context, uri: Uri): String {
    // The id is "volume:path". The top of the storage has no path.
    val id = DocumentsContract.getTreeDocumentId(uri)
    return id.substringAfter(':').ifEmpty { context.getString(R.string.internal_storage) }
}
