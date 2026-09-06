package com.halalify.kotlin.capture

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnalysisCyclePolicyTest {
    @Test
    fun `continuous video yields briefly after completed inference`() {
        assertTrue(
            shouldThrottleContinuousAnalysis(
                reason = FrameAnalysisReason.CONTENT_CHANGED,
                previousReason = FrameAnalysisReason.CONTENT_CHANGED,
                externallyInvalidated = false,
                nowMs = 1_050L,
                lastInferenceFinishedAtMs = 1_000L,
                minimumIdleMs = 80L,
            ),
        )
    }

    @Test
    fun `first or externally invalidated change is never throttled`() {
        assertFalse(
            shouldThrottleContinuousAnalysis(
                reason = FrameAnalysisReason.CONTENT_CHANGED,
                previousReason = FrameAnalysisReason.STABILIZATION,
                externallyInvalidated = false,
                nowMs = 1_010L,
                lastInferenceFinishedAtMs = 1_000L,
                minimumIdleMs = 80L,
            ),
        )
        assertFalse(
            shouldThrottleContinuousAnalysis(
                reason = FrameAnalysisReason.CONTENT_CHANGED,
                previousReason = FrameAnalysisReason.CONTENT_CHANGED,
                externallyInvalidated = true,
                nowMs = 1_010L,
                lastInferenceFinishedAtMs = 1_000L,
                minimumIdleMs = 80L,
            ),
        )
    }

    @Test
    fun `first moving frame restarts the fast focus probe`() {
        assertTrue(
            shouldRestartAnalysisCycle(
                reason = FrameAnalysisReason.CONTENT_CHANGED,
                previousReason = FrameAnalysisReason.STABILIZATION,
                externallyInvalidated = false,
            ),
        )
    }

    @Test
    fun `continuous video frames advance through detail tiles`() {
        assertFalse(
            shouldRestartAnalysisCycle(
                reason = FrameAnalysisReason.CONTENT_CHANGED,
                previousReason = FrameAnalysisReason.CONTENT_CHANGED,
                externallyInvalidated = false,
            ),
        )
    }

    @Test
    fun `external navigation always restarts the fast focus probe`() {
        assertTrue(
            shouldRestartAnalysisCycle(
                reason = FrameAnalysisReason.CONTENT_CHANGED,
                previousReason = FrameAnalysisReason.CONTENT_CHANGED,
                externallyInvalidated = true,
            ),
        )
    }

    @Test
    fun `initial and safety passes restart the fast focus probe`() {
        assertTrue(
            shouldRestartAnalysisCycle(
                reason = FrameAnalysisReason.INITIAL,
                previousReason = null,
                externallyInvalidated = false,
            ),
        )
        assertTrue(
            shouldRestartAnalysisCycle(
                reason = FrameAnalysisReason.SAFETY_REFRESH,
                previousReason = FrameAnalysisReason.STABILIZATION,
                externallyInvalidated = false,
            ),
        )
    }
}
