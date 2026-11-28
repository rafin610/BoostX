package com.boostx.app.domain.model

data class Game(
    val packageName: String,
    val name: String,
    val lastPlayedAt: Long? = null,
    val totalPlayMs: Long = 0L,
    val profileId: Long = Profile.DEFAULT_ID,
)
