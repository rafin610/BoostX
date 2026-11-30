package com.boostx.app.service

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.MediaRecorder
import android.media.MediaScannerConnection
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.util.DisplayMetrics
import android.view.WindowManager
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.graphics.createBitmap
import com.boostx.app.R
import com.boostx.app.domain.analytics.AnalyticsTracker
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

@AndroidEntryPoint
class ScreenCaptureService : Service() {

    @Inject
    lateinit var captureStateHolder: CaptureStateHolder

    @Inject
    lateinit var analyticsTracker: AnalyticsTracker

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mainHandler = Handler(Looper.getMainLooper())

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var mediaRecorder: MediaRecorder? = null
    private var activeRecordingFile: File? = null
    private var activeRecordingUri: android.net.Uri? = null
    private var activeRecordingPfd: ParcelFileDescriptor? = null

    private val projectionCallback = object : MediaProjection.Callback() {
        override fun onStop() {
            mainHandler.post {
                stopAllCapture(showToast = false)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_RECORDING -> {
                stopAllCapture(showToast = true)
                return START_NOT_STICKY
            }

            ACTION_CAPTURE -> {
                val mode = intent.getStringExtra(EXTRA_MODE) ?: MODE_SCREENSHOT
                val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
                val resultData = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(EXTRA_RESULT_DATA)
                }

                if (resultCode != Activity.RESULT_OK || resultData == null) {
                    stopSelf()
                    return START_NOT_STICKY
                }

                startForegroundProjection(mode = mode)
                beginMediaProjection(mode = mode, resultCode = resultCode, data = resultData)
            }
        }
        return START_NOT_STICKY
    }

    private fun startForegroundProjection(mode: String) {
        ensureNotificationChannel()
        val notification = buildCaptureNotification(isRecording = mode == MODE_RECORD)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID_CAPTURE,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION,
            )
        } else {
            startForeground(NOTIFICATION_ID_CAPTURE, notification)
        }
    }

    private fun beginMediaProjection(mode: String, resultCode: Int, data: Intent) {
        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
        if (manager == null) {
            stopAllCapture(showToast = false)
            return
        }

        val projection = runCatching {
            manager.getMediaProjection(resultCode, data)
        }.getOrNull()

        if (projection == null) {
            analyticsTracker.logNonFatalError("screen_capture", "null_projection")
            Toast.makeText(this, "Screen capture could not start.", Toast.LENGTH_SHORT).show()
            stopAllCapture(showToast = false)
            return
        }

        mediaProjection = projection
        projection.registerCallback(projectionCallback, mainHandler)

        val (width, height, density) = readScreenMetrics()
        if (mode == MODE_RECORD) {
            startScreenRecording(projection, width, height, density)
        } else {
            captureSingleScreenshot(projection, width, height, density)
        }
    }

    private fun captureSingleScreenshot(
        projection: MediaProjection,
        width: Int,
        height: Int,
        density: Int,
    ) {
        serviceScope.launch {
            val frameReady = CompletableDeferred<Unit>()
            val reader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2).apply {
                setOnImageAvailableListener(
                    {
                        if (!frameReady.isCompleted) {
                            frameReady.complete(Unit)
                        }
                    },
                    mainHandler,
                )
            }
            imageReader = reader

            virtualDisplay = runCatching {
                projection.createVirtualDisplay(
                    "BoostXScreenshot",
                    width,
                    height,
                    density,
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                    reader.surface,
                    null,
                    mainHandler,
                )
            }.getOrNull()

            if (virtualDisplay == null) {
                analyticsTracker.logNonFatalError("screen_capture", "virtual_display_null")
                Toast.makeText(
                    this@ScreenCaptureService,
                    "Could not capture screen frame.",
                    Toast.LENGTH_SHORT,
                ).show()
                stopAllCapture(showToast = false)
                return@launch
            }

            withTimeoutOrNull(1_500L) { frameReady.await() }
            delay(80L)
            val saved = withContext(Dispatchers.IO) {
                val image = runCatching { reader.acquireLatestImage() }.getOrNull()
                    ?: return@withContext false
                try {
                    val plane = image.planes[0]
                    val buffer = plane.buffer
                    val pixelStride = plane.pixelStride.coerceAtLeast(1)
                    val rowStride = plane.rowStride
                    val rowPadding = (rowStride - pixelStride * width).coerceAtLeast(0)
                    val paddedBitmap = createBitmap(
                        width = width + rowPadding / pixelStride,
                        height = height,
                        config = Bitmap.Config.ARGB_8888,
                    )
                    paddedBitmap.copyPixelsFromBuffer(buffer)
                    val cropped = Bitmap.createBitmap(paddedBitmap, 0, 0, width, height)
                    if (cropped !== paddedBitmap) {
                        paddedBitmap.recycle()
                    }
                    val ok = saveScreenshotBitmap(cropped)
                    cropped.recycle()
                    ok
                } finally {
                    image.close()
                }
            }

            if (saved) {
                analyticsTracker.logFeatureUsed("screenshot_captured")
            } else {
                analyticsTracker.logNonFatalError("screen_capture", "screenshot_save_failed")
            }
            Toast.makeText(
                this@ScreenCaptureService,
                if (saved) "Screenshot saved" else "Could not save screenshot",
                Toast.LENGTH_SHORT,
            ).show()
            stopAllCapture(showToast = false)
        }
    }

    @Suppress("DEPRECATION")
    private fun startScreenRecording(
        projection: MediaProjection,
        width: Int,
        height: Int,
        density: Int,
    ) {
        // Align dimensions to multiples of 2 for H.264 encoder compatibility across devices.
        val recWidth = (width / 2) * 2
        val recHeight = (height / 2) * 2
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val filename = "BoostX_$timestamp.mp4"

        val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(this)
        } else {
            MediaRecorder()
        }

        val outputSetup = runCatching {
            recorder.setVideoSource(MediaRecorder.VideoSource.SURFACE)
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            recorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264)
            recorder.setVideoEncodingBitRate(8_000_000)
            recorder.setVideoFrameRate(30)
            recorder.setVideoSize(recWidth, recHeight)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, filename)
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    put(
                        MediaStore.Video.Media.RELATIVE_PATH,
                        "${Environment.DIRECTORY_MOVIES}/BoostX",
                    )
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }
                val uri = contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("MediaStore insert returned null")
                activeRecordingUri = uri
                val pfd = contentResolver.openFileDescriptor(uri, "w")
                    ?: error("Could not open video descriptor")
                activeRecordingPfd = pfd
                recorder.setOutputFile(pfd.fileDescriptor)
            } else {
                val dir = getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: filesDir
                val outFile = File(dir, filename)
                activeRecordingFile = outFile
                recorder.setOutputFile(outFile.absolutePath)
            }
            recorder.prepare()
            true
        }.getOrDefault(false)

        if (!outputSetup) {
            runCatching { recorder.release() }
            Toast.makeText(this, "Could not start screen recording.", Toast.LENGTH_SHORT).show()
            stopAllCapture(showToast = false)
            return
        }

        mediaRecorder = recorder
        virtualDisplay = runCatching {
            projection.createVirtualDisplay(
                "BoostXRecord",
                recWidth,
                recHeight,
                density,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                recorder.surface,
                null,
                mainHandler,
            )
        }.getOrNull()

        val started = virtualDisplay != null && runCatching { recorder.start() }.isSuccess
        if (!started) {
            Toast.makeText(this, "Could not start screen recording.", Toast.LENGTH_SHORT).show()
            stopAllCapture(showToast = false)
            return
        }

        captureStateHolder.setRecording(true)
        analyticsTracker.logFeatureUsed("screen_recording_started")
        Toast.makeText(this, "Recording started", Toast.LENGTH_SHORT).show()
    }

    private fun saveScreenshotBitmap(bitmap: Bitmap): Boolean {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val filename = "BoostX_$timestamp.png"

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/BoostX",
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return false
            val wrote = runCatching {
                contentResolver.openOutputStream(uri)?.use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                } == true
            }.getOrDefault(false)
            if (wrote) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                contentResolver.update(uri, values, null, null)
            } else {
                contentResolver.delete(uri, null, null)
            }
            wrote
        } else {
            val dir = getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: filesDir
            val file = File(dir, filename)
            val wrote = runCatching {
                FileOutputStream(file).use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                }
            }.getOrDefault(false)
            if (wrote) {
                MediaScannerConnection.scanFile(this, arrayOf(file.absolutePath), null, null)
            }
            wrote
        }
    }

    private fun releaseCaptureResources() {
        captureStateHolder.setRecording(false)

        mediaRecorder?.let { recorder ->
            runCatching { recorder.stop() }
            runCatching { recorder.reset() }
            runCatching { recorder.release() }
        }
        mediaRecorder = null
        runCatching { activeRecordingPfd?.close() }
        activeRecordingPfd = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            activeRecordingUri?.let { uri ->
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.IS_PENDING, 0)
                }
                runCatching { contentResolver.update(uri, values, null, null) }
            }
        } else {
            activeRecordingFile?.let { file ->
                if (file.exists()) {
                    MediaScannerConnection.scanFile(this, arrayOf(file.absolutePath), null, null)
                }
            }
        }
        activeRecordingUri = null
        activeRecordingFile = null

        virtualDisplay?.let { runCatching { it.release() } }
        virtualDisplay = null

        imageReader?.let {
            runCatching { it.setOnImageAvailableListener(null, null) }
            runCatching { it.close() }
        }
        imageReader = null

        mediaProjection?.let { projection ->
            runCatching { projection.unregisterCallback(projectionCallback) }
            runCatching { projection.stop() }
        }
        mediaProjection = null
    }

    private fun stopAllCapture(showToast: Boolean) {
        val wasRecording = captureStateHolder.isRecording.value
        releaseCaptureResources()

        if (showToast && wasRecording) {
            Toast.makeText(this, "Screen recording saved", Toast.LENGTH_SHORT).show()
        }

        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun readScreenMetrics(): Triple<Int, Int, Int> {
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = wm.currentWindowMetrics.bounds
            val density = resources.displayMetrics.densityDpi
            Triple(bounds.width().coerceAtLeast(2), bounds.height().coerceAtLeast(2), density)
        } else {
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            wm.defaultDisplay.getRealMetrics(metrics)
            Triple(
                metrics.widthPixels.coerceAtLeast(2),
                metrics.heightPixels.coerceAtLeast(2),
                metrics.densityDpi,
            )
        }
    }

    private fun ensureNotificationChannel() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channel = NotificationChannel(
            CHANNEL_CAPTURE,
            "Screen capture",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Shown while capturing a screenshot or recording."
            setShowBadge(false)
        }
        nm.createNotificationChannel(channel)
    }

    private fun buildCaptureNotification(isRecording: Boolean): Notification {
        val stopPending = PendingIntent.getService(
            this,
            901,
            stopIntent(this),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_CAPTURE)
            .setSmallIcon(R.drawable.ic_boostx_bolt)
            .setContentTitle(if (isRecording) "Recording screen" else "Capturing screenshot")
            .setContentText(if (isRecording) "Tap Stop recording when done" else "Saving to gallery…")
            .setOngoing(true)
            .setOnlyAlertOnce(true)

        if (isRecording) {
            builder.addAction(0, "Stop recording", stopPending)
        }
        return builder.build()
    }

    override fun onDestroy() {
        releaseCaptureResources()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_CAPTURE = "com.boostx.app.action.CAPTURE"
        const val ACTION_STOP_RECORDING = "com.boostx.app.action.STOP_RECORDING"

        const val EXTRA_MODE = "extra_mode"
        const val EXTRA_RESULT_CODE = "extra_result_code"
        const val EXTRA_RESULT_DATA = "extra_result_data"

        const val MODE_SCREENSHOT = "screenshot"
        const val MODE_RECORD = "record"

        private const val NOTIFICATION_ID_CAPTURE = 1010
        private const val CHANNEL_CAPTURE = "boostx_capture"

        fun captureIntent(
            context: Context,
            mode: String,
            resultCode: Int,
            resultData: Intent,
        ): Intent = Intent(context, ScreenCaptureService::class.java).apply {
            action = ACTION_CAPTURE
            putExtra(EXTRA_MODE, mode)
            putExtra(EXTRA_RESULT_CODE, resultCode)
            putExtra(EXTRA_RESULT_DATA, resultData)
        }

        fun stopIntent(context: Context): Intent =
            Intent(context, ScreenCaptureService::class.java).apply {
                action = ACTION_STOP_RECORDING
            }
    }
}
