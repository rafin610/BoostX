package com.boostx.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.boostx.app.domain.model.Game
import com.boostx.app.domain.model.Profile

@Entity(
    tableName = "games",
    indices = [
        Index(value = ["profileId"]),
        Index(value = ["lastPlayedAt"]),
    ],
)
data class GameEntity(
    @PrimaryKey
    val packageName: String,
    val name: String,
    val lastPlayedAt: Long? = null,
    val totalPlayMs: Long = 0L,
    val profileId: Long = Profile.DEFAULT_ID,
) {
    fun toDomain(): Game = Game(
        packageName = packageName,
        name = name,
        lastPlayedAt = lastPlayedAt,
        totalPlayMs = totalPlayMs,
        profileId = profileId,
    )

    companion object {
        fun fromDomain(game: Game): GameEntity = GameEntity(
            packageName = game.packageName,
            name = game.name,
            lastPlayedAt = game.lastPlayedAt,
            totalPlayMs = game.totalPlayMs,
            profileId = game.profileId,
        )
    }
}
