package com.halalify.kotlin.capture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FrameActivityDetectorTest {
    @Test
    fun `large scene cut is recognized without running or consuming an analysis`() {
        val detector = FrameActivityDetector()
        detector.analysisReason(IntArray(100) { 0x101010 }, 0L)
        val newPage = IntArray(100) { 0xEEEEEE }
        assertEquals(true, detector.isSceneReplacement(newPage))
        assertEquals(FrameAnalysisReason.CONTENT_CHANGED, detector.analysisReason(newPage, 50L))
    }

    @Test
    fun `small animation and mostly masked frames are not scene replacements`() {
        val detector = FrameActivityDetector()
        val original = IntArray(100) { 0x101010 }
        detector.analysisReason(original, 0L)
        assertEquals(false, detector.isSceneReplacement(original.copyOf().apply {
            repeat(10) { this[it] = 0xEEEEEE }
        }))
        detector.reset()
        detector.analysisReason(IntArray(100) { if (it < 80) -1 else 0x101010 }, 0L)
        assertEquals(false, detector.isSceneReplacement(IntArray(100) { 0xEEEEEE }))
    }

    @Test
    fun `new screen runs a short analysis burst then becomes idle`() {
        val detector = FrameActivityDetector(
            burstAnalyses = 3,
            burstIntervalMs = 100L,
            safetyRefreshMs = 5_000L,
        )
        val frame = IntArray(100) { 0x102030 }

        assertEquals(FrameAnalysisReason.INITIAL, detector.analysisReason(frame, 0L))
        assertNull(detector.analysisReason(frame, 50L))
        assertEquals(FrameAnalysisReason.STABILIZATION, detector.analysisReason(frame, 100L))
        assertEquals(FrameAnalysisReason.STABILIZATION, detector.analysisReason(frame, 200L))
        assertNull(detector.analysisReason(frame, 300L))
    }

    @Test
    fun `meaningful screen change starts analysis immediately`() {
        val detector = FrameActivityDetector(burstAnalyses = 1)
        val original = IntArray(100) { 0x101010 }
        val changed = original.copyOf().apply {
            for (index in 0 until 4) this[index] = 0xF0F0F0
        }

        detector.analysisReason(original, 0L)

        assertEquals(
            FrameAnalysisReason.CONTENT_CHANGED,
            detector.analysisReason(changed, 100L),
        )
    }

    @Test
    fun `static screen receives periodic safety refresh`() {
        val detector = FrameActivityDetector(
            burstAnalyses = 1,
            safetyRefreshMs = 1_000L,
        )
        val frame = IntArray(100) { 0x101010 }

        detector.analysisReason(frame, 0L)

        assertNull(detector.analysisReason(frame, 999L))
        assertEquals(
            FrameAnalysisReason.SAFETY_REFRESH,
            detector.analysisReason(frame, 1_000L),
        )
    }

    @Test
    fun `changes inside ignored overlay samples do not count as page activity`() {
        val detector = FrameActivityDetector(
            burstAnalyses = 1,
            safetyRefreshMs = 5_000L,
        )
        val original = IntArray(100) { 0x101010 }.apply { this[0] = -1 }
        val overlayChanged = original.copyOf().apply { this[0] = 0xFFFFFF }

        detector.analysisReason(original, 0L)

        assertNull(detector.analysisReason(overlayChanged, 100L))
    }

    @Test
    fun ignoredSamplesDoNotMagnifySmallChangesOutsideTheOverlay() {
        val detector = FrameActivityDetector(
            changedPixelRatio = 0.10F,
            burstAnalyses = 1,
            safetyRefreshMs = 5_000L,
        )
        val original = IntArray(100) { -1 }.apply {
            for (index in 0 until 10) this[index] = 0x101010
        }
        val oneVisibleSampleChanged = original.copyOf().apply {
            this[0] = 0xF0F0F0
        }

        detector.analysisReason(original, 0L)

        assertNull(detector.analysisReason(oneVisibleSampleChanged, 100L))
    }
}
