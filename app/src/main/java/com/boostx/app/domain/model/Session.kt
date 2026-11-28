package com.boostx.app.domain.model

data class Session(
    val id: Long = 0L,
    val packageName: String,
    val startedAt: Long,
    val endedAt: Long,
    val avgTempC: Float,
    val batteryDropPercent: Int,
    val memoryFreedMb: Long,
) {
    val durationMs: Long
        get() = (endedAt - startedAt).coerceAtLeast(0L)
}
