package com.halalify.kotlin.capture

import com.halalify.kotlin.model.Detection
import java.nio.ByteBuffer
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectionRedactionPolicyTest {
    private val region = Detection(0.25F, 0.25F, 0.75F, 0.75F, 0.9F, 0, true)
    @Test fun `black secure region switches to unobscured window capture`() {
        assertTrue(projectionContainsProtectedBlack(RgbaFrame(ByteBuffer.allocate(16*16*4),16,16,64,0), listOf(region)))
    }
    @Test fun `colored app stream does not switch capture source`() {
        val buffer = ByteBuffer.wrap(ByteArray(16*16*4) { 80.toByte() })
        assertFalse(projectionContainsProtectedBlack(RgbaFrame(buffer,16,16,64,0), listOf(region)))
    }
    @Test fun `black background without protected subjects is not feedback`() {
        assertFalse(projectionContainsProtectedBlack(RgbaFrame(ByteBuffer.allocate(16*16*4),16,16,64,0), emptyList()))
    }
}
