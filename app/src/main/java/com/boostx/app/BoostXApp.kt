package com.boostx.app

import android.app.Application
import android.content.ComponentCallbacks2
import com.boostx.app.data.source.AppIconSource
import com.boostx.app.domain.repository.MemoryRepository
import com.boostx.app.domain.repository.ProfileRepository
import com.boostx.app.domain.usecase.RestoreSystemSettingsUseCase
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@HiltAndroidApp
class BoostXApp : Application() {

    @Inject
    lateinit var profileRepository: ProfileRepository

    @Inject
    lateinit var restoreSystemSettingsUseCase: RestoreSystemSettingsUseCase

    @Inject
    lateinit var appIconSource: AppIconSource

    @Inject
    lateinit var memoryRepository: MemoryRepository

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            profileRepository.ensureDefaultProfile()
            restoreSystemSettingsUseCase()
        }
    }

    @Suppress("DEPRECATION")
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (::appIconSource.isInitialized) {
            when {
                level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN ||
                    level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW -> {
                    appIconSource.clearCache()
                }
                level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_MODERATE -> {
                    appIconSource.trimToHalf()
                }
            }
        }
        if (::memoryRepository.isInitialized) {
            memoryRepository.onTrimMemory(level)
        }
    }

    @Suppress("DEPRECATION")
    override fun onLowMemory() {
        super.onLowMemory()
        if (::appIconSource.isInitialized) {
            appIconSource.clearCache()
        }
        if (::memoryRepository.isInitialized) {
            memoryRepository.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_COMPLETE)
        }
    }
}
