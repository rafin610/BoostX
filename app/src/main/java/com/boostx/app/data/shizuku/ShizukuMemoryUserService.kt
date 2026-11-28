package com.boostx.app.data.shizuku

import android.os.Build
import androidx.annotation.Keep
import com.boostx.app.shizuku.IBoostXMemoryService
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

@Keep
class ShizukuMemoryUserService @Keep constructor() : IBoostXMemoryService.Stub() {

    override fun destroy() {
        exitProcess(0)
    }

    override fun readDumpsysMeminfo(): String {
        val process = try {
            ProcessBuilder("dumpsys", "meminfo")
                .redirectErrorStream(true)
                .start()
        } catch (_: Throwable) {
            return ""
        }

        return try {
            val output = StringBuilder()
            BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                var linesRead = 0
                while (linesRead < MAX_DUMPSYS_LINES) {
                    val line = reader.readLine() ?: break
                    output.append(line).append('\n')
                    linesRead++
                }
            }
            val finished = process.waitFor(DUMPSYS_WAIT_MS, TimeUnit.MILLISECONDS)
            if (!finished) {
                process.destroyForcibly()
            }
            output.toString()
        } catch (_: Throwable) {
            ""
        } finally {
            runCatching { process.destroyForcibly() }
        }
    }

    override fun forceStopPackage(packageName: String?): Boolean {
        if (!ShizukuCommandValidator.isValidPackageName(packageName)) {
            return false
        }
        return runAllowlistedCommand(
            command = listOf("am", "force-stop", requireNotNull(packageName)),
            timeoutMs = ACTION_WAIT_MS,
        )
    }

    override fun sendTrimMemory(processOrPackage: String?, level: String?): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return false
        }
        if (
            !ShizukuCommandValidator.isValidProcessName(processOrPackage) ||
            !ShizukuCommandValidator.isValidTrimLevel(level)
        ) {
            return false
        }
        return runAllowlistedCommand(
            command = listOf(
                "cmd",
                "activity",
                "send-trim-memory",
                requireNotNull(processOrPackage),
                requireNotNull(level),
            ),
            timeoutMs = TRIM_WAIT_MS,
        )
    }

    private fun runAllowlistedCommand(
        command: List<String>,
        timeoutMs: Long,
    ): Boolean {
        val process = try {
            ProcessBuilder(command)
                .redirectErrorStream(true)
                .start()
        } catch (_: Throwable) {
            return false
        }

        return try {
            // Drain stream briefly so buffers cannot block exit
            BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                var lines = 0
                while (lines < MAX_ACTION_OUTPUT_LINES && reader.readLine() != null) {
                    lines++
                }
            }
            val finished = process.waitFor(timeoutMs, TimeUnit.MILLISECONDS)
            if (!finished) {
                process.destroyForcibly()
                false
            } else {
                process.exitValue() == 0
            }
        } catch (_: Throwable) {
            false
        } finally {
            runCatching { process.destroyForcibly() }
        }
    }

    private companion object {
        const val DUMPSYS_WAIT_MS = 8_000L
        const val ACTION_WAIT_MS = 3_000L
        const val TRIM_WAIT_MS = 1_500L
        const val MAX_DUMPSYS_LINES = 25_000
        const val MAX_ACTION_OUTPUT_LINES = 64
    }
}
