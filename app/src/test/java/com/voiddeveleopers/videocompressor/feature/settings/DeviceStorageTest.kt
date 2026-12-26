package com.voiddeveleopers.videocompressor.feature.settings

import com.voiddeveleopers.videocompressor.feature.settings.helper.isDeviceFolder
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceStorageTest {

    private val storage = "com.android.externalstorage.documents"

    @Test
    fun acceptsFoldersInDeviceStorage() {
        assertTrue(isDeviceFolder(storage, "primary:Movies/Trips"))
        assertTrue(isDeviceFolder(storage, "primary:"))
    }

    @Test
    fun rejectsSdCardsAndOtherProviders() {
        assertFalse(isDeviceFolder(storage, "1A2B-3C4D:Movies"))
        assertFalse(isDeviceFolder("com.google.android.apps.docs.storage", "primary:Movies"))
    }
}
