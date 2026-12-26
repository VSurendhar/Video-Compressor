package com.voiddeveleopers.videocompressor.feature.videos.presentation

import org.junit.Assert.assertEquals
import org.junit.Test
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.VideoAccess
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.PermissionSnapshot
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.accessOnCheck
import com.voiddeveleopers.videocompressor.feature.videos.presentation.components.accessOnRequestResult

class VideoAccessTest {
    private val refused = PermissionSnapshot(full = false, partial = false, rationale = false)
    private val canAskAgain = refused.copy(rationale = true)

    @Test
    fun firstLaunchAsks() =
        assertEquals(VideoAccess.Ask, accessOnCheck(refused, VideoAccess.Unknown))

    @Test
    fun refusalWithRationaleStillAsks() =
        assertEquals(VideoAccess.Ask, accessOnRequestResult(canAskAgain))

    @Test
    fun refusalWithoutRationaleBlocks() =
        assertEquals(VideoAccess.Blocked, accessOnRequestResult(refused))

    @Test
    fun aBlockSurvivesAResume() =
        assertEquals(VideoAccess.Blocked, accessOnCheck(refused, VideoAccess.Blocked))

    @Test
    fun theRationaleFlagLiftsABlock() =
        assertEquals(VideoAccess.Ask, accessOnCheck(canAskAgain, VideoAccess.Blocked))

    @Test
    fun grantingLiftsABlock() =
        assertEquals(VideoAccess.Granted, accessOnCheck(refused.copy(full = true), VideoAccess.Blocked))

    @Test
    fun losingAccessAsksAgain() =
        assertEquals(VideoAccess.Ask, accessOnCheck(refused, VideoAccess.Granted))

    @Test
    fun partialAccessIsLimited() {
        val partial = refused.copy(partial = true)
        assertEquals(VideoAccess.Limited, accessOnCheck(partial, VideoAccess.Unknown))
        assertEquals(VideoAccess.Limited, accessOnRequestResult(partial))
    }
}
