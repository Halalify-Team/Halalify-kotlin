package com.halalify.kotlin.capture

import com.halalify.kotlin.model.Detection
import kotlin.math.max
import kotlin.math.min

/** Evidence that is safe to use when ageing unmatched protected regions. */
internal data class ProtectionAgingDecision(
    val contentChanged: Boolean,
    val safetyRefresh: Boolean,
)

/**
 * MediaProjection replaces Halalify's trusted overlay pixels with black, so
 * an empty periodic inference cannot prove that the protected subject left.
 * Unobscured window captures can age missing tracks without another target.
 * Legacy masked captures still require a positive observation elsewhere.
 * This avoids interpreting our own black overlay as proof of disappearance.
 */
internal fun decideProtectionAging(
    contentChanged: Boolean,
    reason: FrameAnalysisReason,
    hasProtectedObservation: Boolean,
    hasUnobscuredFrame: Boolean = false,
): ProtectionAgingDecision = ProtectionAgingDecision(
    contentChanged = contentChanged && (hasUnobscuredFrame || hasProtectedObservation),
    safetyRefresh =
        reason == FrameAnalysisReason.SAFETY_REFRESH &&
            (hasUnobscuredFrame || hasProtectedObservation),
)

/**
 * A browser compositor can expose the previous page to MediaProjection for a
 * few frames after accessibility has already reported the new page. Ignore
 * only boxes that spatially match the protection just discarded; genuinely
 * new people elsewhere remain eligible for immediate protection.
 */
internal fun filterRecentlyDiscardedDetections(
    detections: List<Detection>,
    discardedDetections: List<Detection>,
    suppressionActive: Boolean,
): List<Detection> {
    if (!suppressionActive || discardedDetections.isEmpty()) return detections
    return detections.filterNot { detection ->
        detection.shouldBlur && discardedDetections.any { discarded ->
            overlapOverSmallerArea(discarded, detection) >=
                RECENTLY_DISCARDED_OVERLAP
        }
    }
}

private fun overlapOverSmallerArea(first: Detection, second: Detection): Float {
    val intersectionWidth =
        (min(first.x2, second.x2) - max(first.x1, second.x1)).coerceAtLeast(0F)
    val intersectionHeight =
        (min(first.y2, second.y2) - max(first.y1, second.y1)).coerceAtLeast(0F)
    val firstArea =
        (first.x2 - first.x1).coerceAtLeast(0F) *
            (first.y2 - first.y1).coerceAtLeast(0F)
    val secondArea =
        (second.x2 - second.x1).coerceAtLeast(0F) *
            (second.y2 - second.y1).coerceAtLeast(0F)
    val smallerArea = min(firstArea, secondArea)
    return if (smallerArea > 0F) {
        intersectionWidth * intersectionHeight / smallerArea
    } else {
        0F
    }
}

private const val RECENTLY_DISCARDED_OVERLAP = 0.65F
