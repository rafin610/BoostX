package com.boostx.app.data.source

import android.annotation.SuppressLint
import android.app.GameManager
import android.app.usage.StorageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.storage.StorageManager
import android.provider.Settings
import com.boostx.app.domain.model.Game
import com.boostx.app.domain.model.GameModeInfo
import com.boostx.app.domain.model.GameStorageInfo
import com.boostx.app.util.PermissionUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class ToolsSystemSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val storageStatsManager =
        context.getSystemService(Context.STORAGE_STATS_SERVICE) as? StorageStatsManager

    suspend fun readStorageForGames(games: List<Game>): Pair<Boolean, List<GameStorageInfo>> =
        withContext(Dispatchers.IO) {
            val usageGranted = PermissionUtils.hasUsageStatsAccess(context)
            val ssm = storageStatsManager
            val pm = context.packageManager

            val items = games.map { game ->
                if (!usageGranted || ssm == null) {
                    GameStorageInfo(
                        packageName = game.packageName,
                        name = game.name,
                        appBytes = 0L,
                        dataBytes = 0L,
                        cacheBytes = 0L,
                        totalBytes = 0L,
                        statsAvailable = false,
                    )
                } else {
                    val stats = runCatching {
                        val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            pm.getApplicationInfo(
                                game.packageName,
                                PackageManager.ApplicationInfoFlags.of(0L),
                            )
                        } else {
                            @Suppress("DEPRECATION")
                            pm.getApplicationInfo(game.packageName, 0)
                        }
                        ssm.queryStatsForPackage(
                            appInfo.storageUuid,
                            game.packageName,
                            Process.myUserHandle(),
                        )
                    }.getOrNull()

                    if (stats != null) {
                        val total = stats.appBytes + stats.dataBytes + stats.cacheBytes
                        GameStorageInfo(
                            packageName = game.packageName,
                            name = game.name,
                            appBytes = stats.appBytes,
                            dataBytes = stats.dataBytes,
                            cacheBytes = stats.cacheBytes,
                            totalBytes = total,
                            statsAvailable = true,
                        )
                    } else {
                        GameStorageInfo(
                            packageName = game.packageName,
                            name = game.name,
                            appBytes = 0L,
                            dataBytes = 0L,
                            cacheBytes = 0L,
                            totalBytes = 0L,
                            statsAvailable = false,
                        )
                    }
                }
            }.sortedWith(
                compareByDescending<GameStorageInfo> { it.totalBytes }
                    .thenBy(String.CASE_INSENSITIVE_ORDER) { it.name },
            )

            usageGranted to items
        }

    @SuppressLint("InlinedApi")
    fun canClearSystemAppCaches(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        val intent = Intent(StorageManager.ACTION_CLEAR_APP_CACHE)
        return intent.resolveActivity(context.packageManager) != null
    }

    @SuppressLint("InlinedApi")
    fun openSystemClearAppCache(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        val intent = Intent(StorageManager.ACTION_CLEAR_APP_CACHE).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    suspend fun clearBoostXOwnCache(): Long = withContext(Dispatchers.IO) {
        val before = directorySize(context.cacheDir)
        context.cacheDir?.listFiles()?.forEach { child ->
            runCatching { child.deleteRecursively() }
        }
        val after = directorySize(context.cacheDir)
        (before - after).coerceAtLeast(0L)
    }

    fun openAppStorageSettings(packageName: String): Boolean {
        val packageUri = Uri.fromParts("package", packageName, null)
        val detailsIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(detailsIntent)
            true
        }.getOrDefault(false)
    }

    fun isGameModeSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    suspend fun readGameModes(games: List<Game>): List<GameModeInfo> = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return@withContext emptyList()
        val gameManager = context.getSystemService(GameManager::class.java)

        games.map { game ->
            val modeLabel = if (gameManager == null) {
                "Unavailable"
            } else {
                val queried = runCatching {
                    val method = GameManager::class.java.getMethod(
                        "getGameMode",
                        String::class.java,
                    )
                    method.invoke(gameManager, game.packageName) as? Int
                }.getOrNull()

                when {
                    queried == GameManager.GAME_MODE_PERFORMANCE -> "Performance"
                    queried == GameManager.GAME_MODE_BATTERY -> "Battery"
                    queried == GameManager.GAME_MODE_STANDARD -> "Standard"
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
                        queried == GameManager.GAME_MODE_CUSTOM -> "Custom"
                    queried == GameManager.GAME_MODE_UNSUPPORTED -> "Unsupported"
                    else -> "Managed by system"
                }
            }
            GameModeInfo(
                packageName = game.packageName,
                name = game.name,
                modeLabel = modeLabel,
            )
        }
    }

    fun openSystemGameSettings(packageName: String?): Boolean {
        val candidates = listOf(
            Intent("android.settings.GAME_SETTINGS"),
            Intent("com.android.settings.GAME_SETTINGS"),
        )
        for (candidate in candidates) {
            candidate.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (candidate.resolveActivity(context.packageManager) != null) {
                if (runCatching { context.startActivity(candidate) }.isSuccess) {
                    return true
                }
            }
        }
        return if (!packageName.isNullOrBlank()) {
            openAppStorageSettings(packageName)
        } else {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    },
                )
                true
            }.getOrDefault(false)
        }
    }

    private fun directorySize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var sum = 0L
        dir.walkTopDown().forEach { file ->
            if (file.isFile) sum += file.length()
        }
        return sum
    }
}
