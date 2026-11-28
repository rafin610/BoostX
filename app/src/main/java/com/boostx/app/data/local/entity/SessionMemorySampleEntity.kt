package com.boostx.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.boostx.app.domain.model.SessionMemorySample

@Entity(
    tableName = "session_memory_samples",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["sessionId", "tOffsetSec"]),
    ],
)
data class SessionMemorySampleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val sessionId: Long,
    val tOffsetSec: Int,
    val availableMb: Long,
) {
    fun toDomain(): SessionMemorySample = SessionMemorySample(
        sessionId = sessionId,
        tOffsetSec = tOffsetSec,
        availableMb = availableMb,
    )

    companion object {
        fun fromDomain(sample: SessionMemorySample): SessionMemorySampleEntity =
            SessionMemorySampleEntity(
                sessionId = sample.sessionId,
                tOffsetSec = sample.tOffsetSec,
                availableMb = sample.availableMb,
            )
    }
}
