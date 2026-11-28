package com.boostx.app.domain.repository

import com.boostx.app.domain.model.InstalledAppInfo

interface InstalledAppsRepository {
    suspend fun getLaunchableApps(): List<InstalledAppInfo>
    suspend fun scanInstalledGames(): List<InstalledAppInfo>
    fun isPackageInstalled(packageName: String): Boolean
    fun launchApp(packageName: String): Boolean
}
