package com.boostx.app.service

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

/**
 * Translucent trampoline Activity that opens Android's official system capture consent dialog
 * (screenshot or screen recording) and hands the result to [ScreenCaptureService].
 */
class CaptureShortcutActivity : ComponentActivity() {

    private var requestedMode: String = ScreenCaptureService.MODE_SCREENSHOT

    private val captureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val data = result.data
        if (result.resultCode == Activity.RESULT_OK && data != null) {
            val serviceIntent = ScreenCaptureService.captureIntent(
                context = this,
                mode = requestedMode,
                resultCode = result.resultCode,
                resultData = data,
            )
            ContextCompat.startForegroundService(this, serviceIntent)
        }
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedMode = intent.getStringExtra(EXTRA_MODE) ?: ScreenCaptureService.MODE_SCREENSHOT

        val projectionManager =
            getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
        if (projectionManager == null) {
            finish()
            return
        }

        captureLauncher.launch(projectionManager.createScreenCaptureIntent())
    }

    companion object {
        private const val EXTRA_MODE = "extra_mode"

        fun createIntent(context: Context, mode: String): Intent =
            Intent(context, CaptureShortcutActivity::class.java).apply {
                putExtra(EXTRA_MODE, mode)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
    }
}
