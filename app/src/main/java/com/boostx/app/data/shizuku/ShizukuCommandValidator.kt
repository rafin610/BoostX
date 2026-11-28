package com.boostx.app.data.shizuku

internal object ShizukuCommandValidator {
    private const val MAX_PACKAGE_NAME_LENGTH = 255
    private const val MAX_PROCESS_NAME_LENGTH = 320

    private val PACKAGE_NAME_REGEX =
        Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z0-9_]+)+$")

    private val PROCESS_NAME_REGEX =
        Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z0-9_]+)+(:[a-zA-Z0-9_.-]+)?$")

    val ALLOWED_TRIM_LEVELS: Set<String> = setOf("BACKGROUND", "MODERATE", "COMPLETE")

    fun isValidPackageName(packageName: String?): Boolean {
        if (packageName.isNullOrBlank()) return false
        if (packageName.length > MAX_PACKAGE_NAME_LENGTH) return false
        return PACKAGE_NAME_REGEX.matches(packageName)
    }

    fun isValidProcessName(processName: String?): Boolean {
        if (processName.isNullOrBlank()) return false
        if (processName.length > MAX_PROCESS_NAME_LENGTH) return false
        return PROCESS_NAME_REGEX.matches(processName)
    }

    fun isValidTrimLevel(level: String?): Boolean =
        level != null && level in ALLOWED_TRIM_LEVELS
}
