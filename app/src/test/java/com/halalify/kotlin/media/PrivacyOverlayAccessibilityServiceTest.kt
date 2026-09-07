package com.halalify.kotlin.media

import android.graphics.Rect
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityWindowInfo
import java.io.Closeable
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@LooperMode(LooperMode.Mode.PAUSED)
class PrivacyOverlayAccessibilityServiceTest {
    private lateinit var service: PrivacyOverlayAccessibilityService
    private lateinit var subscription: Closeable
    private val invalidations = mutableListOf<Pair<Boolean, Boolean>>()

    @Before
    fun setUp() {
        service = Robolectric.buildService(PrivacyOverlayAccessibilityService::class.java).create().get()
        TrustedOverlayHost.connect(service)
        subscription = TrustedOverlayHost.subscribeToContentInvalidation { discard, suppress ->
            invalidations += discard to suppress
        }
    }

    @After
    fun tearDown() {
        subscription.close()
        service.onDestroy()
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun `returning to Halalify also invalidates the previous app`() {
        event(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED, "com.android.chrome")
        invalidations.clear()

        event(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED, service.packageName)

        assertEquals(listOf(true to true), invalidations)
    }

    @Test
    fun `overlay window events do not invalidate unchanged application windows`() {
        shadowOf(service).setWindows(listOf(window(1)))
        event(AccessibilityEvent.TYPE_WINDOWS_CHANGED, null)
        invalidations.clear()

        repeat(5) { event(AccessibilityEvent.TYPE_WINDOWS_CHANGED, null) }

        assertTrue(invalidations.isEmpty())
        shadowOf(service).setWindows(listOf(window(2)))
        event(AccessibilityEvent.TYPE_WINDOWS_CHANGED, null)
        assertEquals(listOf(true to true), invalidations)
    }

    @Test
    fun `leaving window cancels pending refresh for the old page`() {
        event(AccessibilityEvent.TYPE_VIEW_CLICKED)
        event(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED)
        event(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED, "example.next")
        invalidations.clear()

        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(600))

        assertTrue(invalidations.isEmpty())
    }

    @Test
    fun `ambiguous compositor event does not cancel a pending page refresh`() {
        event(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED)
        invalidations.clear()
        event(AccessibilityEvent.TYPE_VIEW_CLICKED)
        event(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED)
        service.onAccessibilityEvent(AccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED).apply {
            packageName = "com.android.chrome"
            className = "android.widget.FrameLayout"
            eventTime = SystemClock.uptimeMillis()
        })

        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(150))

        assertEquals(listOf(true to false), invalidations)
    }

    @Test
    fun `continuous page loading cannot postpone replacement refresh indefinitely`() {
        event(AccessibilityEvent.TYPE_VIEW_CLICKED)
        event(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED)
        repeat(4) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            event(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED)
        }
        assertTrue(invalidations.isEmpty())

        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))

        assertEquals(listOf(true to false), invalidations)
    }

    @Test
    fun `Chrome overview suspends and returning to Halalify resumes analysis`() {
        service.onAccessibilityEvent(AccessibilityEvent(AccessibilityEvent.TYPE_VIEW_CLICKED).apply {
            packageName = "com.android.chrome"
            className = "android.widget.ImageButton"
            contentDescription = "See 3 tabs"
            eventTime = SystemClock.uptimeMillis()
        })
        assertTrue(TrustedOverlayHost.isContentAnalysisSuspended)
        assertEquals(listOf(true to true), invalidations)

        event(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED, service.packageName)

        assertFalse(TrustedOverlayHost.isContentAnalysisSuspended)
    }

    private fun event(type: Int, sourcePackage: String? = "com.android.chrome") {
        service.onAccessibilityEvent(AccessibilityEvent(type).apply {
            packageName = sourcePackage
            className = "example.MainActivity"
            eventTime = SystemClock.uptimeMillis()
        })
    }

    private fun window(id: Int): AccessibilityWindowInfo = AccessibilityWindowInfo.obtain().also {
        shadowOf(it).apply {
            setId(id)
            setType(AccessibilityWindowInfo.TYPE_APPLICATION)
            setActive(true)
            setBoundsInScreen(Rect(0, 0, 320, 470))
        }
    }
}
