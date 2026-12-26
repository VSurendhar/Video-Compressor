package com.voiddeveleopers.videocompressor.feature.videos.presentation.components

enum class VideoAccess {
    /** Not checked yet. */
    Unknown,
    Ask,
    Blocked,
    Limited,
    Granted;

    val canRead get() = this == Limited || this == Granted
}

/** What Android reports about the permission right now. */
data class PermissionSnapshot(val full: Boolean, val partial: Boolean, val rationale: Boolean)

/**
 * For a check without a request, such as a resume. A false rationale flag says nothing here,
 * so a block found by an earlier request is kept.
 */
fun accessOnCheck(snapshot: PermissionSnapshot, current: VideoAccess): VideoAccess = when {
    snapshot.full -> VideoAccess.Granted
    snapshot.partial -> VideoAccess.Limited
    !snapshot.rationale && current == VideoAccess.Blocked -> VideoAccess.Blocked
    else -> VideoAccess.Ask
}

/** Right after a request, a refusal without the rationale flag is read as "won't ask again". */
fun accessOnRequestResult(snapshot: PermissionSnapshot): VideoAccess = when {
    snapshot.full -> VideoAccess.Granted
    snapshot.partial -> VideoAccess.Limited
    snapshot.rationale -> VideoAccess.Ask
    else -> VideoAccess.Blocked
}
