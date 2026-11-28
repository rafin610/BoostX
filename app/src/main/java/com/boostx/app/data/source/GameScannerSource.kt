package com.boostx.app.data.source

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import com.boostx.app.domain.model.InstalledAppInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class GameScannerSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun getLaunchableApps(): List<InstalledAppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(
                    launcherIntent,
                    PackageManager.ResolveInfoFlags.of(0L),
                )
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(launcherIntent, 0)
            }
        }.getOrDefault(emptyList())

        val seenPackages = HashSet<String>()
        val apps = ArrayList<InstalledAppInfo>(resolveInfos.size)

        for (info in resolveInfos) {
            val appInfo = info.activityInfo?.applicationInfo ?: continue
            val pkg = appInfo.packageName ?: continue
            if (pkg == context.packageName || !seenPackages.add(pkg)) continue

            val label = runCatching {
                info.loadLabel(pm).toString().trim()
            }.getOrNull().orEmpty().ifEmpty { pkg }

            apps += InstalledAppInfo(
                packageName = pkg,
                name = label,
                isGameCategory = isGameApplication(appInfo),
            )
        }

        apps.sortWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
        apps
    }

    suspend fun scanInstalledGames(): List<InstalledAppInfo> =
        getLaunchableApps().filter { it.isGameCategory }

    fun getLaunchIntent(packageName: String): Intent? =
        runCatching {
            context.packageManager.getLaunchIntentForPackage(packageName)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }.getOrNull()

    fun isPackageInstalled(packageName: String): Boolean =
        getLaunchIntent(packageName) != null

    @Suppress("DEPRECATION")
    private fun isGameApplication(appInfo: ApplicationInfo): Boolean {
        if (appInfo.category == ApplicationInfo.CATEGORY_GAME) {
            return true
        }
        return (appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0
    }
}
