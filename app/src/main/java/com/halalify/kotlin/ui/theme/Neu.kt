package com.halalify.kotlin.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The three tones a neumorphic surface needs: the shared [base] (same colour as
 * the page behind it), a [light] highlight and a [dark] shadow.
 */
data class NeuShadow(
    val base: Color,
    val light: Color,
    val dark: Color,
)

val LocalNeuShadow = staticCompositionLocalOf {
    NeuShadow(
        base = Color(0xFFE7EDE9),
        light = Color(0xFFFFFFFF),
        dark = Color(0xFFC5D1CB),
    )
}

/**
 * Extruded look: a soft light shadow to the top-left and a soft dark shadow to
 * the bottom-right, so the element appears to rise out of the page. Draw your
 * own opaque `background(base, shape)` right after this so the covered centre
 * stays clean and only the halo shows.
 */
fun Modifier.neuRaised(
    cornerRadius: Dp,
    shadow: NeuShadow,
    elevation: Dp = 9.dp,
    intensity: Float = 1f,
): Modifier = drawBehind {
    val r = cornerRadius.toPx()
    val e = elevation.toPx()
    val off = e * 0.72f
    drawIntoCanvas { canvas ->
        val fw = Paint().asFrameworkPaint().apply {
            isAntiAlias = true
            color = shadow.base.toArgb()
        }
        fw.setShadowLayer(e, off, off, applyAlpha(shadow.dark, 0.8f * intensity))
        canvas.nativeCanvas.drawRoundRect(0f, 0f, size.width, size.height, r, r, fw)
        fw.setShadowLayer(e, -off, -off, applyAlpha(shadow.light, 0.78f * intensity))
        canvas.nativeCanvas.drawRoundRect(0f, 0f, size.width, size.height, r, r, fw)
        fw.clearShadowLayer()
    }
}

/**
 * Recessed look: a diagonal light-to-dark wash over the content so the element
 * appears pressed into the page. Use for pressed / selected / "on" states.
 * Draw your own `clip(shape).background(base)` before this.
 */
fun Modifier.neuInset(
    shadow: NeuShadow,
    intensity: Float = 1f,
): Modifier = drawWithContent {
    drawContent()
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(
                shadow.dark.copy(alpha = 0.55f * intensity),
                Color.Transparent,
                shadow.light.copy(alpha = 0.40f * intensity),
            ),
            start = Offset.Zero,
            end = Offset(size.width, size.height),
        ),
    )
}

/**
 * Soft coloured bloom behind an element — used to make emerald accents glow on
 * the dark theme. Place before your own `clip(shape).background(...)`.
 */
fun Modifier.glow(
    glowColor: Color,
    cornerRadius: Dp,
    radius: Dp = 22.dp,
    alpha: Float = 0.6f,
): Modifier = drawBehind {
    val r = cornerRadius.toPx()
    drawIntoCanvas { canvas ->
        val fw = Paint().asFrameworkPaint()
        fw.isAntiAlias = true
        fw.color = glowColor.toArgb()
        fw.setShadowLayer(radius.toPx(), 0f, 0f, applyAlpha(glowColor, alpha))
        canvas.nativeCanvas.drawRoundRect(0f, 0f, size.width, size.height, r, r, fw)
        fw.clearShadowLayer()
    }
}

private fun applyAlpha(c: Color, a: Float): Int = c.copy(alpha = a).toArgb()
