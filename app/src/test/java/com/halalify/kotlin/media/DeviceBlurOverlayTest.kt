package com.halalify.kotlin.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Looper
import android.view.WindowManager
import java.util.concurrent.atomic.AtomicBoolean
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode
import org.robolectric.shadows.ShadowSettings
import org.robolectric.shadows.ShadowWindowManagerImpl
import org.robolectric.shadow.api.Shadow

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@LooperMode(LooperMode.Mode.PAUSED)
class DeviceBlurOverlayTest {
    private lateinit var context: Context
    private lateinit var overlay: DeviceBlurOverlay

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        ShadowSettings.setCanDrawOverlays(true)
        overlay = DeviceBlurOverlay(context) { error(it) }
    }

    @After
    fun tearDown() {
        overlay.close()
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun `queued bitmap is rejected when navigation precedes main thread drawing`() {
        val current = AtomicBoolean(true)
        Thread { overlay.update(listOf(region()), current::get) }.apply { start(); join() }
        current.set(false)

        shadowOf(Looper.getMainLooper()).idle()

        assertEquals(0, windowCount())
    }

    @Test
    fun `main thread clear removes visible and queued protection immediately`() {
        overlay.update(listOf(region()))
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(1, windowCount())
        Thread { overlay.update(listOf(region())) }.apply { start(); join() }

        overlay.update(emptyList())

        assertEquals(0, windowCount())
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(0, windowCount())
    }

    @Test
    fun `valid fresh bitmap still renders after a discarded queued bitmap`() {
        overlay.update(listOf(region())) { false }
        overlay.update(listOf(region())) { true }
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(1, windowCount())
    }

    private fun region() = OverlayRegion(
        Bitmap.createBitmap(20, 20, Bitmap.Config.ARGB_8888),
        Rect(10, 10, 30, 30), 100, 100, isFiltered = false, protectionId = 1L,
    )

    private fun windowCount(): Int =
        Shadow.extract<ShadowWindowManagerImpl>(context.getSystemService(WindowManager::class.java)).views.size
}
