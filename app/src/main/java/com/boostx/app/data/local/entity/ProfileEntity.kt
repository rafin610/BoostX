package com.boostx.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.Profile
import com.boostx.app.domain.model.ScreenOrientation

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val dnd: Boolean,
    val freeMemory: Boolean,
    @ColumnInfo(defaultValue = "'BALANCED'")
    val cleanupAggressiveness: CleanupAggressiveness = CleanupAggressiveness.BALANCED,
    val floatingStats: Boolean,
    val keepScreenOn: Boolean,
    val lockBrightness: Boolean,
    val brightnessPercent: Int,
    val orientation: ScreenOrientation,
    val overheatAlert: Boolean,
    val overheatTempC: Int,
    val lowBatteryAlert: Boolean,
    val lowBatteryPercent: Int,
    val pingHost: String,
) {
    fun toDomain(): Profile = Profile(
        id = id,
        name = name,
        dnd = dnd,
        freeMemory = freeMemory,
        cleanupAggressiveness = cleanupAggressiveness,
        floatingStats = floatingStats,
        keepScreenOn = keepScreenOn,
        lockBrightness = lockBrightness,
        brightnessPercent = brightnessPercent,
        orientation = orientation,
        overheatAlert = overheatAlert,
        overheatTempC = overheatTempC,
        lowBatteryAlert = lowBatteryAlert,
        lowBatteryPercent = lowBatteryPercent,
        pingHost = pingHost,
    )

    companion object {
        fun fromDomain(profile: Profile): ProfileEntity = ProfileEntity(
            id = profile.id,
            name = profile.name,
            dnd = profile.dnd,
            freeMemory = profile.freeMemory,
            cleanupAggressiveness = profile.cleanupAggressiveness,
            floatingStats = profile.floatingStats,
            keepScreenOn = profile.keepScreenOn,
            lockBrightness = profile.lockBrightness,
            brightnessPercent = profile.brightnessPercent.coerceIn(10, 100),
            orientation = profile.orientation,
            overheatAlert = profile.overheatAlert,
            overheatTempC = profile.overheatTempC,
            lowBatteryAlert = profile.lowBatteryAlert,
            lowBatteryPercent = profile.lowBatteryPercent,
            pingHost = profile.pingHost,
        )
    }
}
