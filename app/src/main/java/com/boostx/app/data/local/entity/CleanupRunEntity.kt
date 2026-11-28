package com.boostx.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.CleanupMode
import com.boostx.app.domain.model.CleanupRun
import com.boostx.app.domain.model.CleanupTrigger

@Entity(
    tableName = "cleanup_runs",
    indices = [
        Index(value = ["startedAt"]),
    ],
)
data class CleanupRunEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val startedAt: Long,
    val availableBeforeMb: Long,
    val availableAfterMb: Long,
    val freedMb: Long,
    val killedCount: Int,
    val durationMs: Long,
    val mode: CleanupMode,
    val aggressiveness: CleanupAggressiveness,
    val trigger: CleanupTrigger,
) {
    fun toDomain(): CleanupRun = CleanupRun(
        id = id,
        startedAt = startedAt,
        availableBeforeMb = availableBeforeMb,
        availableAfterMb = availableAfterMb,
        freedMb = freedMb,
        killedCount = killedCount,
        durationMs = durationMs,
        mode = mode,
        aggressiveness = aggressiveness,
        trigger = trigger,
    )

    companion object {
        fun fromDomain(run: CleanupRun): CleanupRunEntity = CleanupRunEntity(
            id = run.id,
            startedAt = run.startedAt,
            availableBeforeMb = run.availableBeforeMb,
            availableAfterMb = run.availableAfterMb,
            freedMb = run.freedMb,
            killedCount = run.killedCount,
            durationMs = run.durationMs,
            mode = run.mode,
            aggressiveness = run.aggressiveness,
            trigger = run.trigger,
        )
    }
}
