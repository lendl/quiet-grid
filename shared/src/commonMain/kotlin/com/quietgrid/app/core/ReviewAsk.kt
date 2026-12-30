package com.quietgrid.app.core

const val REVIEW_ASK_PLAY_SECONDS = 4L * 60 * 60

fun shouldAskForReview(playSeconds: Long, alreadyAsked: Boolean, beQuiet: Boolean): Boolean =
    !alreadyAsked && !beQuiet && playSeconds >= REVIEW_ASK_PLAY_SECONDS
