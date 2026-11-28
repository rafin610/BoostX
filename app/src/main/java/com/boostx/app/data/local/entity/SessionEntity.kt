package com.boostx.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.boostx.app.domain.model.Session

@Entity(
    tableName = "sessions",
    indices = [
        Index(value = ["packageName"]),
        Index(value = ["startedAt"]),
    ],
)
data class SessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val packageName: String,
    val startedAt: Long,
    val endedAt: Long,
    val avgTempC: Float,
    val batteryDropPercent: Int,
    val memoryFreedMb: Long,
) {
    fun toDomain(): Session = Session(
        id = id,
        packageName = packageName,
        startedAt = startedAt,
        endedAt = endedAt,
        avgTempC = avgTempC,
        batteryDropPercent = batteryDropPercent,
        memoryFreedMb = memoryFreedMb,
    )

    companion object {
        fun fromDomain(session: Session): SessionEntity = SessionEntity(
            id = session.id,
            packageName = session.packageName,
            startedAt = session.startedAt,
            endedAt = session.endedAt,
            avgTempC = session.avgTempC,
            batteryDropPercent = session.batteryDropPercent,
            memoryFreedMb = session.memoryFreedMb,
        )
    }
}
