package com.halalify.kotlin.capture

import org.junit.Assert.assertArrayEquals
import org.junit.Test

class WindowFrameMappingTest {
    @Test fun `window below status bar retains its display offset`() {
        assertArrayEquals(floatArrayOf(0F, 24F, 400F, 840F),
            mapWindowToCapture(0, 60, 1000, 2100, 0, 0, 1000, 2200, 400, 880), 0.001F)
    }
    @Test fun `split screen window preserves size and position`() {
        assertArrayEquals(floatArrayOf(200F, 40F, 400F, 400F),
            mapWindowToCapture(600, 300, 1100, 1200, 100, 200, 1000, 2000, 400, 800), 0.001F)
    }
}
