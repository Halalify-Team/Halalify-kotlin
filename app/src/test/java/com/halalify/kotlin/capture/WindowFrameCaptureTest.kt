package com.halalify.kotlin.capture

import android.accessibilityservice.AccessibilityService
import android.graphics.ColorSpace
import android.graphics.Rect
import android.hardware.HardwareBuffer
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityWindowInfo
import com.halalify.kotlin.media.PrivacyOverlayAccessibilityService
import com.halalify.kotlin.media.TrustedOverlayHost
import java.time.Duration
import java.util.concurrent.Executor
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.annotation.LooperMode
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowAccessibilityService
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], shadows = [WindowFrameCaptureTest.WindowScreenshotShadow::class])
@LooperMode(LooperMode.Mode.PAUSED)
class WindowFrameCaptureTest {
    private lateinit var service: PrivacyOverlayAccessibilityService
    private lateinit var screenshots: WindowScreenshotShadow
    private lateinit var capture: WindowFrameCapture
    private var generation = 0L
    private var invalidations = 0
    private var frames = 0

    @Before
    fun setUp() {
        service = Robolectric.buildService(PrivacyOverlayAccessibilityService::class.java).create().get()
        screenshots = Shadow.extract(service)
        TrustedOverlayHost.connect(service)
        screenshots.setWindows(listOf(window(1)))
        capture = WindowFrameCapture(
            RuntimeEnvironment.getApplication(), Handler(Looper.getMainLooper()), 20, 32,
            onFrame = { frames++ }, contentGeneration = { generation },
            onWindowChanged = { generation++; invalidations++ }, onError = {},
        )
        capture.start()
        shadowOf(Looper.getMainLooper()).idle()
    }

    @After
    fun tearDown() {
        capture.close()
        TrustedOverlayHost.disconnect(service)
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun `new window invalidates old protection before screenshot succeeds`() {
        screenshots.callbacks.single().onFailure(AccessibilityService.ERROR_TAKE_SCREENSHOT_INTERVAL_TIME_SHORT)
        screenshots.setWindows(listOf(window(2)))
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(350))

        assertEquals(1, invalidations)
        assertEquals(2, screenshots.callbacks.size)
        assertEquals(0, frames)
    }

    @Test
    fun `loss of active window clears without a successful screenshot`() {
        screenshots.callbacks.single().onFailure(AccessibilityService.ERROR_TAKE_SCREENSHOT_INTERVAL_TIME_SHORT)
        screenshots.setWindows(emptyList())
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(350))

        assertEquals(1, invalidations)
        assertEquals(1, screenshots.callbacks.size)
        assertEquals(0, frames)
    }

    @Test
    fun `secure window failure invalidates but rate limit failure does not`() {
        screenshots.callbacks.single().onFailure(AccessibilityService.ERROR_TAKE_SCREENSHOT_INTERVAL_TIME_SHORT)
        assertEquals(0, invalidations)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(350))
        screenshots.callbacks.last().onFailure(AccessibilityService.ERROR_TAKE_SCREENSHOT_SECURE_WINDOW)
        assertEquals(1, invalidations)
    }

    @Test
    fun `late screenshot of same window but previous page is released without analysis`() {
        generation++
        val hardware = HardwareBuffer.create(20, 32, HardwareBuffer.RGBA_8888, 1,
            HardwareBuffer.USAGE_GPU_SAMPLED_IMAGE)
        val result = ReflectionHelpers.callConstructor(AccessibilityService.ScreenshotResult::class.java,
            ClassParameter.from(HardwareBuffer::class.java, hardware),
            ClassParameter.from(ColorSpace::class.java, ColorSpace.get(ColorSpace.Named.SRGB)),
            ClassParameter.from(Long::class.javaPrimitiveType, 0L),
        )
        screenshots.callbacks.single().onSuccess(result)
        shadowOf(Looper.getMainLooper()).idle()

        assertEquals(0, frames)
        assertTrue(hardware.isClosed)
    }

    @Test
    fun `event bursts neither overlap screenshots nor bypass rate limiting`() {
        repeat(20) { capture.requestRefresh() }
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(1, screenshots.callbacks.size)
        screenshots.callbacks.single().onFailure(AccessibilityService.ERROR_TAKE_SCREENSHOT_INTERVAL_TIME_SHORT)
        shadowOf(Looper.getMainLooper()).idle()
        repeat(20) { capture.requestRefresh() }
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(349))
        assertEquals(1, screenshots.callbacks.size)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1))
        assertEquals(2, screenshots.callbacks.size)
    }

    private fun window(id: Int): AccessibilityWindowInfo = AccessibilityWindowInfo.obtain().also {
        shadowOf(it).apply {
            setId(id)
            setType(AccessibilityWindowInfo.TYPE_APPLICATION)
            setActive(true)
            setBoundsInScreen(Rect(0, 0, 320, 470))
        }
    }

    @Implements(AccessibilityService::class)
    class WindowScreenshotShadow : ShadowAccessibilityService() {
        val callbacks = mutableListOf<AccessibilityService.TakeScreenshotCallback>()

        @Implementation(minSdk = 34)
        fun takeScreenshotOfWindow(windowId: Int, executor: Executor,
                                   callback: AccessibilityService.TakeScreenshotCallback) {
            callbacks += callback
        }
    }
}
