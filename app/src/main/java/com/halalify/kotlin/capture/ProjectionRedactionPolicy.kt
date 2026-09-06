package com.halalify.kotlin.capture

import com.halalify.kotlin.model.Detection

/** Secure overlay redaction is flat black. App-only streams keep the original pixels. */
internal fun projectionContainsProtectedBlack(frame: RgbaFrame, regions: List<Detection>): Boolean =
    regions.any { region ->
        var black = 0
        val total = 36
        repeat(6) { row ->
            repeat(6) { column ->
                val x = ((region.x1 + (region.x2 - region.x1) * (column + 0.5F) / 6) * frame.width)
                    .toInt().coerceIn(0, frame.width - 1)
                val y = ((region.y1 + (region.y2 - region.y1) * (row + 0.5F) / 6) * frame.height)
                    .toInt().coerceIn(0, frame.height - 1)
                val offset = y * frame.rowStride + x * 4
                if ((frame.buffer.get(offset).toInt() and 255) <= 12 &&
                    (frame.buffer.get(offset + 1).toInt() and 255) <= 12 &&
                    (frame.buffer.get(offset + 2).toInt() and 255) <= 12) black++
            }
        }
        black.toFloat() / total >= 0.9F
    }
