package com.boostx.app.data.local

import androidx.room.TypeConverter
import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.CleanupMode
import com.boostx.app.domain.model.CleanupTrigger
import com.boostx.app.domain.model.ScreenOrientation

class BoostXConverters {
    @TypeConverter
    fun fromScreenOrientation(value: ScreenOrientation): String = value.name

    @TypeConverter
    fun toScreenOrientation(raw: String): ScreenOrientation =
        ScreenOrientation.entries.firstOrNull { it.name == raw } ?: ScreenOrientation.AUTO

    @TypeConverter
    fun fromCleanupAggressiveness(value: CleanupAggressiveness): String = value.name

    @TypeConverter
    fun toCleanupAggressiveness(raw: String): CleanupAggressiveness =
        CleanupAggressiveness.entries.firstOrNull { it.name == raw }
            ?: CleanupAggressiveness.BALANCED

    @TypeConverter
    fun fromCleanupMode(value: CleanupMode): String = value.name

    @TypeConverter
    fun toCleanupMode(raw: String): CleanupMode =
        CleanupMode.entries.firstOrNull { it.name == raw } ?: CleanupMode.NORMAL

    @TypeConverter
    fun fromCleanupTrigger(value: CleanupTrigger): String = value.name

    @TypeConverter
    fun toCleanupTrigger(raw: String): CleanupTrigger =
        CleanupTrigger.entries.firstOrNull { it.name == raw } ?: CleanupTrigger.MANUAL
}
