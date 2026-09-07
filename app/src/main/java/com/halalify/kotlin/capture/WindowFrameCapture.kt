package com.halalify.kotlin.capture

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityWindowInfo
import androidx.annotation.RequiresApi
import com.halalify.kotlin.media.TrustedOverlayHost
import com.halalify.kotlin.media.getRealDisplayBounds
import java.io.Closeable
import java.nio.ByteBuffer

internal data class RgbaFrame(
    val buffer: ByteBuffer,
    val width: Int,
    val height: Int,
    val rowStride: Int,
    val timestampNs: Long,
    val unobscured: Boolean = false,
    val contentGeneration: Long? = null,
) {
    val pixelStride: Int get() = 4
}

/** One screenshot/inference in flight. Created only by an active protection session. */
@RequiresApi(34)
internal class WindowFrameCapture(
    private val context: Context,
    private val worker: Handler,
    private val width: Int,
    private val height: Int,
    private val onFrame: (RgbaFrame) -> Unit,
    private val contentGeneration: () -> Long,
    private val onWindowChanged: () -> Unit,
    private val onError: (String) -> Unit,
) : Closeable {
    private val main = Handler(Looper.getMainLooper())
    @Volatile private var closed = false
    private var frameBitmap: Bitmap? = null
    private var frameBuffer: ByteBuffer? = null
    private var lastWindowId: Int? = null
    private var lastBounds: Rect? = null
    private var hasObservedWindow = false
    private var inFlight = false
    private var lastRequestStartedAt = Long.MIN_VALUE
    private val request = Runnable { capture() }

    fun start() { main.post(request) }

    fun requestRefresh() {
        main.post {
            if (!closed && !inFlight) {
                main.removeCallbacks(request)
                main.postDelayed(request, remainingCaptureInterval())
            }
        }
    }

    private fun remainingCaptureInterval(): Long =
        if (lastRequestStartedAt == Long.MIN_VALUE) 0L else
            (MIN_CAPTURE_INTERVAL_MS - (SystemClock.elapsedRealtime() - lastRequestStartedAt))
                .coerceAtLeast(0L)

    private fun schedule(delayMs: Long = 40L) {
        main.post {
            inFlight = false
            if (!closed) {
                main.removeCallbacks(request)
                main.postDelayed(request, maxOf(delayMs, remainingCaptureInterval()))
            }
        }
    }

    private fun observeWindow(id: Int?, bounds: Rect?) {
        if (hasObservedWindow && lastWindowId == id && lastBounds == bounds) return
        val changed = hasObservedWindow || id == null
        hasObservedWindow = true
        lastWindowId = id
        lastBounds = bounds?.let(::Rect)
        if (changed) onWindowChanged()
    }

    private fun capture() {
        if (closed || inFlight) return
        inFlight = true
        val service = TrustedOverlayHost.currentService()
        if (service == null || TrustedOverlayHost.isContentAnalysisSuspended) {
            observeWindow(null, null)
            schedule(350L)
            return
        }
        // Window metadata only: no page text, node tree, or hidden application is read.
        val window = service.windows.firstOrNull {
            it.type == AccessibilityWindowInfo.TYPE_APPLICATION && it.isActive
        }
        if (window == null) {
            observeWindow(null, null)
            schedule(350L)
            return
        }
        val id = window.id
        val bounds = Rect().also(window::getBoundsInScreen)
        if (bounds.isEmpty) {
            observeWindow(null, null)
            schedule(350L)
            return
        }
        // Observe navigation on the main looper before requesting pixels, even
        // when the new window will reject the screenshot (for example secure apps).
        observeWindow(id, bounds)
        val generation = contentGeneration()
        val display = context.getRealDisplayBounds()
        val started = SystemClock.elapsedRealtime()
        lastRequestStartedAt = started
        try {
            service.takeScreenshotOfWindow(id, service.mainExecutor,
                object : AccessibilityService.TakeScreenshotCallback {
                    override fun onSuccess(result: AccessibilityService.ScreenshotResult) {
                        val hardware = result.hardwareBuffer
                        if (closed) { hardware.close(); return }
                        val current = service.windows.firstOrNull {
                            it.type == AccessibilityWindowInfo.TYPE_APPLICATION && it.isActive
                        }
                        val currentBounds = Rect()
                        current?.getBoundsInScreen(currentBounds)
                        if (current?.id != id || currentBounds != bounds) {
                            observeWindow(current?.id, currentBounds.takeUnless(Rect::isEmpty))
                            hardware.close()
                            schedule()
                            return
                        }
                        if (generation != contentGeneration() || TrustedOverlayHost.isContentAnalysisSuspended) {
                            hardware.close()
                            schedule()
                            return
                        }
                        val posted = worker.post {
                            try {
                                if (closed || generation != contentGeneration() ||
                                    TrustedOverlayHost.isContentAnalysisSuspended) return@post
                                val wrapped = Bitmap.wrapHardwareBuffer(hardware, result.colorSpace)
                                    ?: error("Could not read the foreground window screenshot.")
                                // Downscale before CPU readback: a 1080x2340 software
                                // copy every frame creates severe memory pressure.
                                val scaled = try {
                                    Bitmap.createScaledBitmap(wrapped,
                                        (bounds.width().toLong() * width / display.width()).toInt().coerceAtLeast(1),
                                        (bounds.height().toLong() * height / display.height()).toInt().coerceAtLeast(1), true)
                                } catch (error: Exception) {
                                    wrapped.recycle()
                                    throw error
                                }
                                val software = try {
                                    scaled.copy(Bitmap.Config.ARGB_8888, false)
                                        ?: error("Could not copy the foreground window screenshot.")
                                } finally {
                                    if (scaled !== wrapped) scaled.recycle()
                                    wrapped.recycle()
                                }
                                val bitmap = frameBitmap ?: Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                                    .also { frameBitmap = it }
                                try {
                                    val canvas = Canvas(bitmap)
                                    canvas.drawColor(Color.BLACK)
                                    val destination = mapWindowToCapture(
                                        bounds.left, bounds.top, bounds.right, bounds.bottom,
                                        display.left, display.top, display.width(), display.height(),
                                        width, height,
                                    )
                                    canvas.drawBitmap(software, null,
                                        RectF(destination[0], destination[1], destination[2], destination[3]),
                                        Paint(Paint.FILTER_BITMAP_FLAG))
                                    val buffer = frameBuffer ?: ByteBuffer.allocateDirect(bitmap.byteCount)
                                        .also { frameBuffer = it }
                                    buffer.clear()
                                    bitmap.copyPixelsToBuffer(buffer)
                                    buffer.rewind()
                                    Log.d("HalalifyVision", "window_capture_ms=${SystemClock.elapsedRealtime() - started} window=$id bounds=$bounds")
                                    onFrame(RgbaFrame(buffer, width, height, bitmap.rowBytes,
                                        result.timestamp * 1_000_000L, unobscured = true,
                                        contentGeneration = generation))
                                } finally {
                                    software.recycle()
                                }
                            } catch (error: Exception) {
                                Log.e("HalalifyVision", "Window capture failed", error)
                                onError("Window capture failed: ${error.message}")
                            } finally {
                                hardware.close()
                                // Android rate-limits window screenshots. Measure
                                // from request start, including capture and inference,
                                // to avoid alternating successful and rejected calls.
                                schedule()
                            }
                        }
                        if (!posted) hardware.close()
                    }
                    override fun onFailure(errorCode: Int) {
                        if (closed) return
                        Log.w("HalalifyVision", "Window screenshot error=$errorCode")
                        if (errorCode == AccessibilityService.ERROR_TAKE_SCREENSHOT_INVALID_WINDOW ||
                            errorCode == AccessibilityService.ERROR_TAKE_SCREENSHOT_SECURE_WINDOW ||
                            errorCode == AccessibilityService.ERROR_TAKE_SCREENSHOT_NO_ACCESSIBILITY_ACCESS) {
                            observeWindow(null, null)
                        }
                        // Secure app windows stay protected by Android. Never bypass
                        // that restriction or interpret capture failure as no subject.
                        onError("Could not capture this app window (Android error $errorCode).")
                        schedule(350L)
                    }
                })
        } catch (error: Exception) {
            onError("Window capture unavailable: ${error.message}")
            schedule(500L)
        }
    }

    override fun close() {
        closed = true
        main.removeCallbacks(request)
        worker.post {
            frameBitmap?.recycle()
            frameBitmap = null
            frameBuffer = null
        }
    }

    private companion object {
        const val MIN_CAPTURE_INTERVAL_MS = 350L
    }
}

/** Window screenshots are local to the window; overlays use full display coordinates. */
internal fun mapWindowToCapture(
    left: Int, top: Int, right: Int, bottom: Int,
    displayLeft: Int, displayTop: Int, displayWidth: Int, displayHeight: Int,
    captureWidth: Int, captureHeight: Int,
): FloatArray {
    require(displayWidth > 0 && displayHeight > 0 && captureWidth > 0 && captureHeight > 0)
    val sx = captureWidth.toFloat() / displayWidth
    val sy = captureHeight.toFloat() / displayHeight
    return floatArrayOf((left - displayLeft) * sx, (top - displayTop) * sy,
        (right - displayLeft) * sx, (bottom - displayTop) * sy)
}
