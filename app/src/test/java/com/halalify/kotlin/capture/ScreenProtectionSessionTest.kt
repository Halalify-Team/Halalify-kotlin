package com.halalify.kotlin.capture

import android.content.Context
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.projection.MediaProjection
import android.os.Handler
import android.view.Surface
import com.halalify.kotlin.media.FrameBlurRenderer
import com.halalify.kotlin.media.OverlayRegion
import com.halalify.kotlin.media.ProtectionOverlay
import com.halalify.kotlin.media.TrustedOverlayHost
import com.halalify.kotlin.model.Detection
import com.halalify.kotlin.model.VisionProcessor
import com.halalify.kotlin.settings.BlurSettings
import com.halalify.kotlin.settings.BlurStyle
import java.nio.ByteBuffer
import java.util.concurrent.atomic.AtomicLong
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.annotation.LooperMode
import org.robolectric.shadow.api.Shadow
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], shadows = [ScreenProtectionSessionTest.ProjectionShadow::class])
@LooperMode(LooperMode.Mode.PAUSED)
class ScreenProtectionSessionTest {
    private lateinit var session: ScreenProtectionSession
    private val overlay = RecordingOverlay()
    private val processor = FakeVisionProcessor()
    private var nowMs = 1_000L

    @Before
    fun setUp() {
        TrustedOverlayHost.setContentAnalysisSuspended(false)
        val context: Context = RuntimeEnvironment.getApplication()
        val projection = Shadow.newInstanceOf(MediaProjection::class.java)
        session = ScreenProtectionSession(
            context, projection, BlurSettings(style = BlurStyle.SOLID), processor,
            overlay, CaptureSessionStore, clock = { nowMs },
        )
        session.start()
    }

    @After
    fun tearDown() {
        if (::session.isInitialized) session.close()
        TrustedOverlayHost.setContentAnalysisSuspended(false)
        CaptureSessionStore.updateState { CaptureUiState() }
    }

    @Test
    fun `navigation clears visible protection without waiting for another frame`() {
        analyze(frame())
        assertEquals(1, overlay.visibleCount)

        TrustedOverlayHost.invalidateContent(discardExistingProtection = true)

        assertEquals(0, overlay.visibleCount)
        assertEquals(1, processor.calls)
    }

    @Test
    fun `suspending analysis clears immediately and does not run inference`() {
        analyze(frame())
        TrustedOverlayHost.setContentAnalysisSuspended(true)
        assertEquals(0, overlay.visibleCount)

        nowMs += 500L
        analyze(frame())
        assertEquals(1, processor.calls)
        assertEquals(0, overlay.visibleCount)
    }

    @Test
    fun `navigation during inference cannot restore departed protection`() {
        analyze(frame())
        processor.onProcess = {
            TrustedOverlayHost.invalidateContent(discardExistingProtection = true)
            assertEquals(0, overlay.visibleCount)
        }
        nowMs += 500L
        analyze(frame())

        assertEquals(0, overlay.visibleCount)
        processor.onProcess = {}
        processor.detections = emptyList()
        nowMs += 500L
        analyze(frame())
        assertEquals(0, overlay.visibleCount)
    }

    @Test
    fun `screenshot requested before navigation is rejected before inference`() {
        val oldFrame = frame()
        TrustedOverlayHost.invalidateContent(discardExistingProtection = true)

        analyze(oldFrame)

        assertEquals(0, processor.calls)
        assertEquals(0, overlay.visibleCount)
        nowMs += 500L
        analyze(frame())
        assertEquals(1, overlay.visibleCount)
    }

    @Test
    fun `same position in a new unobscured scene can be protected immediately`() {
        analyze(frame())
        TrustedOverlayHost.invalidateContent(discardExistingProtection = true)
        nowMs += 100L
        analyze(frame())

        assertEquals(1, overlay.visibleCount)
    }

    @Test
    fun `ambiguous video control refresh retains protection until clean results`() {
        analyze(frame())
        TrustedOverlayHost.invalidateContent(
            discardExistingProtection = true,
            suppressDiscardedReappearance = false,
        )
        assertEquals(1, overlay.visibleCount)
        processor.detections = emptyList()
        nowMs += 500L
        analyze(frame())
        assertEquals(1, overlay.visibleCount)
        nowMs += 500L
        analyze(frame())
        assertEquals(0, overlay.visibleCount)
    }

    @Test
    fun `projection becoming invisible clears and rejects pending analysis`() {
        analyze(frame())
        session.onProjectionVisibilityChanged(false)
        assertEquals(0, overlay.visibleCount)
        nowMs += 500L
        analyze(frame())
        assertEquals(1, processor.calls)
        session.onProjectionVisibilityChanged(true)
        nowMs += 500L
        analyze(frame())
        assertEquals(1, overlay.visibleCount)
    }

    @Test
    fun `queued render becomes invalid as soon as content moves`() {
        analyze(frame())
        val oldRenderIsCurrent = overlay.lastIsCurrent
        assertTrue(oldRenderIsCurrent())

        TrustedOverlayHost.moveContentBy(0, -100)

        assertEquals(false, oldRenderIsCurrent())
    }

    @Test
    fun `large page replacement clears before inference after a navigation candidate`() {
        analyze(frame())
        TrustedOverlayHost.invalidateContent(true, false)
        processor.onProcess = { assertEquals(0, overlay.visibleCount) }
        processor.detections = emptyList()
        nowMs += 500L

        analyze(frame(0xEEEEEEFF.toInt()))

        assertEquals(0, overlay.visibleCount)
    }

    @Test
    fun `video pixel changes alone do not uncover a protected subject during inference`() {
        analyze(frame())
        processor.onProcess = { assertEquals(1, overlay.visibleCount) }
        nowMs += 500L

        analyze(frame(0xEEEEEEFF.toInt()))

        assertEquals(1, overlay.visibleCount)
    }

    private fun frame(color: Int = 0x808080FF.toInt()): RgbaFrame {
        val generation = ReflectionHelpers.getField<AtomicLong>(session, "requestedContentGeneration").get()
        val buffer = ByteBuffer.allocateDirect(20 * 32 * 4)
        repeat(20 * 32) { buffer.putInt(color) }
        buffer.rewind()
        return RgbaFrame(buffer, 20, 32, 80, nowMs * 1_000_000L,
            unobscured = true, contentGeneration = generation)
    }

    private fun analyze(frame: RgbaFrame) {
        ReflectionHelpers.callInstanceMethod<Unit>(session, "analyzeFrame",
            ClassParameter.from(RgbaFrame::class.java, frame))
    }

    private class RecordingOverlay : ProtectionOverlay {
        var visibleCount = 0
        var lastIsCurrent: () -> Boolean = { true }

        override fun update(regions: List<OverlayRegion>, isCurrent: () -> Boolean) {
            if (isCurrent()) {
                visibleCount = regions.size
                lastIsCurrent = isCurrent
            }
            regions.forEach { FrameBlurRenderer.releaseOverlayBitmap(it.bitmap) }
        }

        override fun close() { visibleCount = 0 }
    }

    private class FakeVisionProcessor : VisionProcessor {
        var calls = 0
        var onProcess: () -> Unit = {}
        var detections = listOf(Detection(0.2F, 0.2F, 0.6F, 0.7F, 0.9F, 0, true))

        override fun process(rgbaBuffer: ByteBuffer, width: Int, height: Int, rowStride: Int,
                             rotationDegrees: Int, timestampNs: Long): List<Detection> {
            calls++
            onProcess()
            return detections
        }

        override fun close() = Unit
    }

    @Implements(MediaProjection::class)
    class ProjectionShadow {
        @Implementation
        fun createVirtualDisplay(name: String, width: Int, height: Int, densityDpi: Int,
                                 flags: Int, surface: Surface?, callback: VirtualDisplay.Callback?,
                                 handler: Handler?): VirtualDisplay =
            RuntimeEnvironment.getApplication().getSystemService(DisplayManager::class.java)
                .createVirtualDisplay(name, width, height, densityDpi, surface, flags, callback, handler)
    }
}
