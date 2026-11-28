package com.boostx.app.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.AppOpsManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

enum class BoostXPermission {
    OVERLAY,
    USAGE_ACCESS,
    DND_ACCESS,
    WRITE_SETTINGS,
    NOTIFICATIONS,
    FOREGROUND_SERVICE,
}

object PermissionUtils {

    @SuppressLint("InlinedApi")
    fun isGranted(context: Context, permission: BoostXPermission): Boolean = when (permission) {
        BoostXPermission.OVERLAY -> runCatching {
            Settings.canDrawOverlays(context)
        }.getOrDefault(false)

        BoostXPermission.USAGE_ACCESS -> hasUsageStatsAccess(context)

        BoostXPermission.DND_ACCESS -> {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            nm?.isNotificationPolicyAccessGranted == true
        }

        BoostXPermission.WRITE_SETTINGS -> runCatching {
            Settings.System.canWrite(context)
        }.getOrDefault(false)

        BoostXPermission.NOTIFICATIONS -> {
            val appEnabled = runCatching {
                NotificationManagerCompat.from(context).areNotificationsEnabled()
            }.getOrDefault(true)
            val runtimeGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
            appEnabled && runtimeGranted
        }

        BoostXPermission.FOREGROUND_SERVICE -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.FOREGROUND_SERVICE,
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        }
    }

    fun isBatteryUnrestricted(context: Context): Boolean {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            ?: return false
        return runCatching {
            powerManager.isIgnoringBatteryOptimizations(context.packageName)
        }.getOrDefault(false)
    }

    fun countGrantedChecklistPermissions(context: Context): Int =
        BoostXPermission.entries.count { isGranted(context, it) }

    @Suppress("DEPRECATION")
    fun hasUsageStatsAccess(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
            ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        } else {
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun openSystemSettings(context: Context, permission: BoostXPermission): Boolean {
        val packageUri = Uri.fromParts("package", context.packageName, null)
        val primaryIntent = when (permission) {
            BoostXPermission.OVERLAY -> Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                packageUri,
            )
            BoostXPermission.USAGE_ACCESS -> Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            BoostXPermission.DND_ACCESS -> Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
            BoostXPermission.WRITE_SETTINGS -> Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                packageUri,
            )
            BoostXPermission.NOTIFICATIONS -> Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
            BoostXPermission.FOREGROUND_SERVICE -> Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                packageUri,
            )
        }.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return runCatching {
            context.startActivity(primaryIntent)
            true
        }.getOrElse {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    },
                )
                true
            }.getOrDefault(false)
        }
    }
}
