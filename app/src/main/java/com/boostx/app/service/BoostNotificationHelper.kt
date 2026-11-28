package com.boostx.app.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.boostx.app.MainActivity
import com.boostx.app.R
import com.boostx.app.util.BoostXPermission
import com.boostx.app.util.FormatUtils
import com.boostx.app.util.PermissionUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BoostNotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager

    fun ensureChannels() {
        val nm = notificationManager ?: return
        val sessionChannel = NotificationChannel(
            CHANNEL_SESSION,
            "Active game session",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Shown while BoostX tracks an active game session."
            setShowBadge(false)
        }

        val summaryChannel = NotificationChannel(
            CHANNEL_SUMMARY,
            "Session summary",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Summary when a game session ends and settings are restored."
        }

        val alertsChannel = NotificationChannel(
            CHANNEL_ALERTS,
            "Temperature & battery alerts",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Warns you when your phone crosses your overheat or low-battery limits."
        }

        nm.createNotificationChannel(sessionChannel)
        nm.createNotificationChannel(summaryChannel)
        nm.createNotificationChannel(alertsChannel)
    }

    fun buildOngoingSessionNotification(
        gameName: String,
        usageAccessAvailable: Boolean,
    ): Notification {
        ensureChannels()

        val openAppIntent = PendingIntent.getActivity(
            context,
            REQ_OPEN_APP,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val stopIntent = PendingIntent.getService(
            context,
            REQ_STOP_SESSION,
            Intent(context, SessionMonitorService::class.java).apply {
                action = SessionMonitorService.ACTION_STOP_SESSION
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val contentText = if (usageAccessAvailable) {
            "Monitoring session · Settings restore automatically when you exit"
        } else {
            "Usage access off · Tap Stop session when finished"
        }

        return NotificationCompat.Builder(context, CHANNEL_SESSION)
            .setSmallIcon(R.drawable.ic_boostx_bolt)
            .setContentTitle("Boosting $gameName")
            .setContentText(contentText)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openAppIntent)
            .addAction(
                0,
                "Stop session",
                stopIntent,
            )
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    fun postSessionSummary(
        gameName: String,
        durationMs: Long,
        peakTempC: Float,
    ) {
        if (!PermissionUtils.isGranted(context, BoostXPermission.NOTIFICATIONS)) return
        ensureChannels()

        val durationText = FormatUtils.formatDurationShort(durationMs)
        val peakText = FormatUtils.formatTemperatureC(peakTempC)
        val summaryLine = "Session ended · $durationText · peak $peakText"

        val notification = NotificationCompat.Builder(context, CHANNEL_SUMMARY)
            .setSmallIcon(R.drawable.ic_boostx_bolt)
            .setContentTitle(gameName)
            .setContentText(summaryLine)
            .setAutoCancel(true)
            .build()

        notifyIfPermitted(NOTIFICATION_ID_SUMMARY, notification)
    }

    fun postOverheatWarning(tempC: Float, thresholdC: Int) {
        if (!PermissionUtils.isGranted(context, BoostXPermission.NOTIFICATIONS)) return
        ensureChannels()

        val formatted = FormatUtils.formatTemperatureC(tempC)
        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(R.drawable.ic_boostx_bolt)
            .setContentTitle("Phone temperature reached $formatted")
            .setContentText("Passed your ${thresholdC}°C alert limit. Consider taking a short break.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notifyIfPermitted(NOTIFICATION_ID_OVERHEAT, notification)
    }

    fun postLowBatteryWarning(percent: Int) {
        if (!PermissionUtils.isGranted(context, BoostXPermission.NOTIFICATIONS)) return
        ensureChannels()

        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(R.drawable.ic_boostx_bolt)
            .setContentTitle("Battery at $percent%")
            .setContentText("Your battery reached your low-battery warning threshold.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notifyIfPermitted(NOTIFICATION_ID_LOW_BATTERY, notification)
    }

    private fun notifyIfPermitted(notificationId: Int, notification: Notification) {
        if (!PermissionUtils.isGranted(context, BoostXPermission.NOTIFICATIONS)) return
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }

    companion object {
        const val NOTIFICATION_ID_SESSION = 1001
        private const val NOTIFICATION_ID_SUMMARY = 1002
        private const val NOTIFICATION_ID_OVERHEAT = 1003
        private const val NOTIFICATION_ID_LOW_BATTERY = 1004

        private const val REQ_OPEN_APP = 10
        private const val REQ_STOP_SESSION = 11

        private const val CHANNEL_SESSION = "boostx_session"
        private const val CHANNEL_SUMMARY = "boostx_summary"
        private const val CHANNEL_ALERTS = "boostx_alerts"
    }
}
