package com.boostx.app.data.shizuku

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import com.boostx.app.BuildConfig
import com.boostx.app.data.di.IoDispatcher
import com.boostx.app.data.source.DumpsysMemInfoParser
import com.boostx.app.domain.model.ShizukuAvailability
import com.boostx.app.domain.model.ShizukuProcessMemoryInfo
import com.boostx.app.domain.repository.AppPreferencesRepository
import com.boostx.app.domain.repository.ShizukuMemoryGateway
import com.boostx.app.shizuku.IBoostXMemoryService
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuProvider

@Singleton
class AndroidShizukuMemoryGateway @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesRepository: AppPreferencesRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ShizukuMemoryGateway {

    private val _availability = MutableStateFlow(computeAvailabilitySafe())
    override val availability: StateFlow<ShizukuAvailability> = _availability.asStateFlow()

    private val serviceMutex = Mutex()

    @Volatile
    private var remoteService: IBoostXMemoryService? = null

    @Volatile
    private var activeConnection: ServiceConnection? = null

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        refreshAvailability()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        remoteService = null
        activeConnection = null
        refreshAvailability()
    }

    private val permissionResultListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, _ ->
            if (requestCode == REQUEST_CODE_SHIZUKU) {
                refreshAvailability()
            }
        }

    init {
        runCatching {
            Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
            Shizuku.addBinderDeadListener(binderDeadListener)
            Shizuku.addRequestPermissionResultListener(permissionResultListener)
        }
    }

    override fun refreshAvailability(): ShizukuAvailability {
        val current = computeAvailabilitySafe()
        _availability.value = current
        return current
    }

    override fun requestPermission() {
        val current = refreshAvailability()
        if (current != ShizukuAvailability.PERMISSION_NOT_GRANTED) return
        runCatching {
            Shizuku.requestPermission(REQUEST_CODE_SHIZUKU)
        }
        refreshAvailability()
    }

    override fun shouldShowPermissionRationale(): Boolean =
        runCatching {
            Shizuku.pingBinder() && !Shizuku.isPreV11() && Shizuku.shouldShowRequestPermissionRationale()
        }.getOrDefault(false)

    override fun openShizukuAppOrStore(): Boolean {
        val pm = context.packageManager
        val launchIntent = pm.getLaunchIntentForPackage(ShizukuProvider.MANAGER_APPLICATION_ID)
        if (launchIntent != null) {
            return runCatching {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                true
            }.getOrDefault(false)
        }
        val playIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://details?id=${ShizukuProvider.MANAGER_APPLICATION_ID}"),
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(playIntent) }.isSuccess) {
            return true
        }
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://shizuku.rikka.app/download/"),
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(webIntent)
            true
        }.getOrDefault(false)
    }

    override suspend fun isReadyAndEnabled(): Boolean =
        preferencesRepository.isShizukuModeEnabled() &&
            refreshAvailability() == ShizukuAvailability.READY

    override suspend fun queryProcessMemory(): Result<List<ShizukuProcessMemoryInfo>> =
        withRemoteService(timeoutMs = DUMPSYS_TIMEOUT_MS) { service ->
            val raw = service.readDumpsysMeminfo().orEmpty()
            if (raw.isBlank()) {
                throw IllegalStateException("Empty dumpsys meminfo response from Shizuku service")
            }
            DumpsysMemInfoParser.parse(raw)
        }

    override suspend fun forceStopPackage(packageName: String): Result<Boolean> {
        if (!ShizukuCommandValidator.isValidPackageName(packageName)) {
            return Result.failure(IllegalArgumentException("Invalid package name"))
        }
        return withRemoteService(timeoutMs = ACTION_TIMEOUT_MS) { service ->
            service.forceStopPackage(packageName)
        }
    }

    override suspend fun trimMemory(packageName: String, level: String): Result<Boolean> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return Result.success(false)
        }
        if (
            !ShizukuCommandValidator.isValidPackageName(packageName) ||
            !ShizukuCommandValidator.isValidTrimLevel(level)
        ) {
            return Result.failure(IllegalArgumentException("Invalid trim memory target or level"))
        }
        return withRemoteService(timeoutMs = TRIM_TIMEOUT_MS) { service ->
            runCatching { service.sendTrimMemory(packageName, level) }.getOrDefault(false)
        }
    }

    private suspend fun <T> withRemoteService(
        timeoutMs: Long,
        block: suspend (IBoostXMemoryService) -> T,
    ): Result<T> {
        if (!isReadyAndEnabled()) {
            return Result.failure(IllegalStateException("Shizuku mode is not ready"))
        }
        return try {
            val result = withContext(ioDispatcher) {
                withTimeout(timeoutMs) {
                    val service = getOrBindService()
                    block(service)
                }
            }
            Result.success(result)
        } catch (timeout: TimeoutCancellationException) {
            clearCachedService()
            Result.failure(timeout)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Throwable) {
            clearCachedService()
            Result.failure(error)
        }
    }

    private suspend fun getOrBindService(): IBoostXMemoryService = serviceMutex.withLock {
        val cached = remoteService
        if (cached != null && runCatching { cached.asBinder().isBinderAlive }.getOrDefault(false)) {
            return cached
        }
        clearCachedService()

        val args = Shizuku.UserServiceArgs(
            ComponentName(context, ShizukuMemoryUserService::class.java),
        )
            .daemon(false)
            .processNameSuffix("shizuku_mem")
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)

        return withTimeout(BIND_TIMEOUT_MS) {
            suspendCancellableCoroutine { continuation ->
                val connection = object : ServiceConnection {
                    override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                        val stub = binder?.let { IBoostXMemoryService.Stub.asInterface(it) }
                        if (stub != null) {
                            remoteService = stub
                            activeConnection = this
                            if (continuation.isActive) {
                                continuation.resume(stub)
                            }
                        } else if (continuation.isActive) {
                            continuation.resumeWith(
                                Result.failure(IllegalStateException("Null Shizuku user service binder")),
                            )
                        }
                    }

                    override fun onServiceDisconnected(name: ComponentName?) {
                        remoteService = null
                        activeConnection = null
                    }
                }

                continuation.invokeOnCancellation {
                    runCatching { Shizuku.unbindUserService(args, connection, false) }
                }

                try {
                    Shizuku.bindUserService(args, connection)
                } catch (error: Throwable) {
                    if (continuation.isActive) {
                        continuation.resumeWith(Result.failure(error))
                    }
                }
            }
        }
    }

    private fun clearCachedService() {
        val prevConnection = activeConnection
        remoteService = null
        activeConnection = null
        if (prevConnection != null) {
            val args = Shizuku.UserServiceArgs(
                ComponentName(context, ShizukuMemoryUserService::class.java),
            )
                .daemon(false)
                .processNameSuffix("shizuku_mem")
                .debuggable(BuildConfig.DEBUG)
                .version(BuildConfig.VERSION_CODE)
            runCatching { Shizuku.unbindUserService(args, prevConnection, false) }
        }
    }

    private fun computeAvailabilitySafe(): ShizukuAvailability {
        val binderAlive = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
        if (!binderAlive) {
            return if (isShizukuManagerInstalled()) {
                ShizukuAvailability.NOT_RUNNING
            } else {
                ShizukuAvailability.NOT_INSTALLED
            }
        }
        val isLegacyPreV11 = runCatching { Shizuku.isPreV11() }.getOrDefault(false)
        if (isLegacyPreV11) {
            return ShizukuAvailability.NOT_RUNNING
        }
        val granted = runCatching {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        }.getOrDefault(false)
        return if (granted) {
            ShizukuAvailability.READY
        } else {
            ShizukuAvailability.PERMISSION_NOT_GRANTED
        }
    }

    private fun isShizukuManagerInstalled(): Boolean {
        val pm = context.packageManager
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(
                    ShizukuProvider.MANAGER_APPLICATION_ID,
                    PackageManager.PackageInfoFlags.of(0L),
                )
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(ShizukuProvider.MANAGER_APPLICATION_ID, 0)
            }
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        } catch (_: Throwable) {
            false
        }
    }

    private companion object {
        const val REQUEST_CODE_SHIZUKU = 6201
        const val BIND_TIMEOUT_MS = 4_000L
        const val DUMPSYS_TIMEOUT_MS = 10_000L
        const val ACTION_TIMEOUT_MS = 3_500L
        const val TRIM_TIMEOUT_MS = 2_000L
    }
}
