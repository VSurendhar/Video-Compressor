package com.voiddeveleopers.videocompressor.feature.settings.helper

import android.net.Uri
import android.provider.DocumentsContract

/** True for a folder in the phone's own storage: not an SD card, USB drive or cloud provider. */
fun isOnDeviceStorage(uri: Uri): Boolean =
    runCatching { isDeviceFolder(uri.authority, DocumentsContract.getTreeDocumentId(uri)) }.getOrDefault(false)

fun isDeviceFolder(authority: String?, documentId: String): Boolean =
    authority == "com.android.externalstorage.documents" &&
        // "home" is the Documents folder of the primary storage.
        documentId.substringBefore(':') in setOf("primary", "home")
