package com.boostx.app.domain.model

enum class ScreenOrientation(val label: String) {
    AUTO("Auto"),
    PORTRAIT("Portrait"),
    LANDSCAPE("Landscape"),
}

data class Profile(
    val id: Long = 0L,
    val name: String,
    val dnd: Boolean = true,
    val freeMemory: Boolean = true,
    val cleanupAggressiveness: CleanupAggressiveness = CleanupAggressiveness.BALANCED,
    val floatingStats: Boolean = false,
    val keepScreenOn: Boolean = true,
    val lockBrightness: Boolean = false,
    val brightnessPercent: Int = 70,
    val orientation: ScreenOrientation = ScreenOrientation.AUTO,
    val overheatAlert: Boolean = true,
    val overheatTempC: Int = 42,
    val lowBatteryAlert: Boolean = true,
    val lowBatteryPercent: Int = 20,
    val pingHost: String = DEFAULT_PING_HOST,
) {
    val isDefault: Boolean get() = id == DEFAULT_ID

    companion object {
        const val DEFAULT_ID: Long = 1L
        const val DEFAULT_NAME: String = "Default"
        const val DEFAULT_PING_HOST: String = "8.8.8.8"
        const val CLOUDFLARE_PING_HOST: String = "1.1.1.1"

        fun createDefault(): Profile = Profile(
            id = DEFAULT_ID,
            name = DEFAULT_NAME,
            dnd = true,
            freeMemory = true,
            cleanupAggressiveness = CleanupAggressiveness.BALANCED,
            floatingStats = false,
            keepScreenOn = true,
            lockBrightness = false,
            brightnessPercent = 70,
            orientation = ScreenOrientation.AUTO,
            overheatAlert = true,
            overheatTempC = 42,
            lowBatteryAlert = true,
            lowBatteryPercent = 20,
            pingHost = DEFAULT_PING_HOST,
        )
    }
}
