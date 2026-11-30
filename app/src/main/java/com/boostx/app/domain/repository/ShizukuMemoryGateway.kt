package com.boostx.app.domain.repository

import com.boostx.app.domain.model.ShizukuAvailability
import com.boostx.app.domain.model.ShizukuProcessMemoryInfo
import kotlinx.coroutines.flow.StateFlow

interface ShizukuMemoryGateway {
    val availability: StateFlow<ShizukuAvailability>

    fun refreshAvailability(): ShizukuAvailability
    fun requestPermission()
    fun shouldShowPermissionRationale(): Boolean = false
    fun openShizukuAppOrStore(): Boolean

    suspend fun isReadyAndEnabled(): Boolean
    suspend fun queryProcessMemory(): Result<List<ShizukuProcessMemoryInfo>>
    suspend fun forceStopPackage(packageName: String): Result<Boolean>
    suspend fun trimMemory(packageName: String, level: String = "BACKGROUND"): Result<Boolean>
}

object NoOpShizukuMemoryGateway : ShizukuMemoryGateway {
    private val mutableAvailability =
        kotlinx.coroutines.flow.MutableStateFlow(ShizukuAvailability.NOT_INSTALLED)

    override val availability: StateFlow<ShizukuAvailability> = mutableAvailability

    override fun refreshAvailability(): ShizukuAvailability = ShizukuAvailability.NOT_INSTALLED
    override fun requestPermission() = Unit
    override fun openShizukuAppOrStore(): Boolean = false
    override suspend fun isReadyAndEnabled(): Boolean = false

    override suspend fun queryProcessMemory(): Result<List<ShizukuProcessMemoryInfo>> =
        Result.failure(UnsupportedOperationException("Shizuku unavailable"))

    override suspend fun forceStopPackage(packageName: String): Result<Boolean> =
        Result.failure(UnsupportedOperationException("Shizuku unavailable"))

    override suspend fun trimMemory(packageName: String, level: String): Result<Boolean> =
        Result.success(false)
}
