package com.boostx.app.service

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.boostx.app.domain.repository.AppPreferencesRepository
import com.boostx.app.ui.theme.BoostXTheme
import com.boostx.app.util.BoostXPermission
import com.boostx.app.util.PermissionUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Singleton
class FloatingOverlayController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val activeSessionHolder: ActiveSessionHolder,
    private val captureStateHolder: CaptureStateHolder,
    private val preferencesRepository: AppPreferencesRepository,
) {
    private val windowManager =
        context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager

    private val controllerScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var overlayView: ComposeView? = null
    private var windowLayoutParams: WindowManager.LayoutParams? = null
    private var lifecycleOwner: OverlayLifecycleOwner? = null
    private var showJob: Job? = null

    fun show(keepScreenOn: Boolean) {
        val wm = windowManager ?: return
        if (!PermissionUtils.isGranted(context, BoostXPermission.OVERLAY)) return
        if (overlayView != null) {
            updateKeepScreenOn(keepScreenOn)
            return
        }

        showJob?.cancel()
        showJob = controllerScope.launch {
            if (overlayView != null) return@launch
            val config = preferencesRepository.getOverlayConfig()
            val density = context.resources.displayMetrics.density
            val initialX = (config.xDp * density).roundToInt()
            val initialY = (config.yDp * density).roundToInt()

            val flags = buildWindowFlags(wm = wm, keepScreenOn = keepScreenOn)
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                flags,
                PixelFormat.TRANSLUCENT,
            ).apply {
                gravity = Gravity.TOP or Gravity.START
                x = initialX
                y = initialY
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val blurSupported = runCatching { wm.isCrossWindowBlurEnabled }.getOrDefault(false)
                    if (blurSupported) {
                        blurBehindRadius = (18f * density).roundToInt()
                    }
                }
            }

            val owner = OverlayLifecycleOwner().apply {
                performCreate()
                performResume()
            }

            val composeView = ComposeView(context).apply {
                setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
                setViewTreeLifecycleOwner(owner)
                setViewTreeSavedStateRegistryOwner(owner)
                setContent {
                    val sessionState by activeSessionHolder.sessionState.collectAsStateWithLifecycle()
                    val telemetry by activeSessionHolder.liveTelemetry.collectAsStateWithLifecycle()
                    val overlayConfig by preferencesRepository.observeOverlayConfig()
                        .collectAsStateWithLifecycle(initialValue = config)
                    val isRecording by captureStateHolder.isRecording.collectAsStateWithLifecycle()

                    BoostXTheme {
                        FloatingOverlayContent(
                            sessionState = sessionState,
                            telemetry = telemetry,
                            config = overlayConfig,
                            isRecording = isRecording,
                            onDragDelta = { dx, dy ->
                                val currentParams = windowLayoutParams ?: return@FloatingOverlayContent
                                val currentView = overlayView ?: return@FloatingOverlayContent
                                val (maxX, maxY) = readMaxOffsets(currentView)
                                currentParams.x = (currentParams.x + dx.roundToInt()).coerceIn(0, maxX)
                                currentParams.y = (currentParams.y + dy.roundToInt()).coerceIn(0, maxY)
                                runCatching { wm.updateViewLayout(currentView, currentParams) }
                            },
                            onDragEnd = {
                                val currentParams = windowLayoutParams ?: return@FloatingOverlayContent
                                val currentDensity = context.resources.displayMetrics.density
                                controllerScope.launch {
                                    preferencesRepository.updateOverlayPosition(
                                        xDp = currentParams.x / currentDensity,
                                        yDp = currentParams.y / currentDensity,
                                    )
                                }
                            },
                            onToggleCollapsed = {
                                controllerScope.launch {
                                    val latest = preferencesRepository.getOverlayConfig()
                                    preferencesRepository.setOverlayCollapsed(!latest.collapsed)
                                }
                            },
                            onScreenshotClick = {
                                context.startActivity(
                                    CaptureShortcutActivity.createIntent(
                                        context = context,
                                        mode = ScreenCaptureService.MODE_SCREENSHOT,
                                    ),
                                )
                            },
                            onRecordToggleClick = {
                                if (captureStateHolder.isRecording.value) {
                                    context.startService(ScreenCaptureService.stopIntent(context))
                                } else {
                                    context.startActivity(
                                        CaptureShortcutActivity.createIntent(
                                            context = context,
                                            mode = ScreenCaptureService.MODE_RECORD,
                                        ),
                                    )
                                }
                            },
                            onStopSessionClick = {
                                context.startService(SessionMonitorService.stopIntent(context))
                            },
                            onCleanMemoryNowClick = {
                                context.startService(SessionMonitorService.cleanNowIntent(context))
                            },
                            onDismissMemoryHintClick = {
                                activeSessionHolder.updateSession {
                                    it.copy(
                                        showCriticalMemoryHint = false,
                                        overlayCleanupStatusMessage = null,
                                    )
                                }
                            },
                        )
                    }
                }
            }

            val added = runCatching {
                wm.addView(composeView, params)
            }.isSuccess

            if (added) {
                overlayView = composeView
                windowLayoutParams = params
                lifecycleOwner = owner
            } else {
                owner.performDestroy()
            }
        }
    }

    fun updateKeepScreenOn(keepScreenOn: Boolean) {
        val wm = windowManager ?: return
        val params = windowLayoutParams ?: return
        val view = overlayView ?: return
        params.flags = buildWindowFlags(wm = wm, keepScreenOn = keepScreenOn)
        runCatching { wm.updateViewLayout(view, params) }
    }

    fun hide() {
        showJob?.cancel()
        showJob = null
        val wm = windowManager
        val view = overlayView
        if (wm != null && view != null) {
            runCatching { wm.removeViewImmediate(view) }
        }
        overlayView = null
        windowLayoutParams = null
        lifecycleOwner?.performDestroy()
        lifecycleOwner = null
    }

    private fun buildWindowFlags(wm: WindowManager, keepScreenOn: Boolean): Int {
        var flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        if (keepScreenOn) {
            flags = flags or WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val blurSupported = runCatching { wm.isCrossWindowBlurEnabled }.getOrDefault(false)
            if (blurSupported) {
                flags = flags or WindowManager.LayoutParams.FLAG_BLUR_BEHIND
            }
        }
        return flags
    }

    private fun readMaxOffsets(view: ComposeView): Pair<Int, Int> {
        val metrics = context.resources.displayMetrics
        val viewW = view.width.coerceAtLeast(48)
        val viewH = view.height.coerceAtLeast(48)
        val maxX = (metrics.widthPixels - viewW).coerceAtLeast(0)
        val maxY = (metrics.heightPixels - viewH).coerceAtLeast(0)
        return maxX to maxY
    }

    private class OverlayLifecycleOwner : LifecycleOwner, SavedStateRegistryOwner {
        private val registry = LifecycleRegistry(this)
        private val savedStateController = SavedStateRegistryController.create(this)

        override val lifecycle: Lifecycle
            get() = registry

        override val savedStateRegistry: SavedStateRegistry
            get() = savedStateController.savedStateRegistry

        fun performCreate() {
            savedStateController.performAttach()
            savedStateController.performRestore(null)
            registry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
            registry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        }

        fun performResume() {
            registry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }

        fun performDestroy() {
            registry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
            registry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
            registry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        }
    }
}
