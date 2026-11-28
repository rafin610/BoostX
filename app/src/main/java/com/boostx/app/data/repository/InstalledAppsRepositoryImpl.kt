package com.boostx.app.data.repository

import android.content.Context
import com.boostx.app.data.source.GameScannerSource
import com.boostx.app.domain.model.InstalledAppInfo
import com.boostx.app.domain.repository.InstalledAppsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InstalledAppsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gameScannerSource: GameScannerSource,
) : InstalledAppsRepository {

    override suspend fun getLaunchableApps(): List<InstalledAppInfo> =
        gameScannerSource.getLaunchableApps()

    override suspend fun scanInstalledGames(): List<InstalledAppInfo> =
        gameScannerSource.scanInstalledGames()

    override fun isPackageInstalled(packageName: String): Boolean =
        gameScannerSource.isPackageInstalled(packageName)

    override fun launchApp(packageName: String): Boolean {
        val intent = gameScannerSource.getLaunchIntent(packageName) ?: return false
        return runCatching {
            context.startActivity(intent)
        }.isSuccess
    }
}
