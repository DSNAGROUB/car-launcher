package com.mycar.launcher.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Live wallpaper: drifting light orbs, light streaks and rising particles.
 * Loops every 60 s. When [animated] is off it draws one still frame (saves battery/CPU).
 */
@Composable
fun AnimatedBackground(accent: Color, animated: Boolean, modifier: Modifier = Modifier) {
    val t: Float = if (animated) {
        val transition = rememberInfiniteTransition(label = "bg")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(60_000, easing = LinearEasing), RepeatMode.Restart),
            label = "t"
        ).value
    } else {
        0.3f
    }

    Canvas(modifier.fillMaxSize()) {
        drawRect(C.Bg)
        val w = size.width
        val h = size.height
        val p = t * 2f * PI.toFloat()

        orb(Offset(w * 0.40f + w * 0.15f * sin(p * 3), -h * 0.05f + h * 0.2f * sin(p * 2 + 1)), h * 0.9f, accent, 0.30f)
        orb(Offset(w * 0.90f + w * 0.12f * cos(p * 2), h * 1.0f + h * 0.15f * sin(p * 3)), h * 1.0f, C.Blue, 0.28f)
        orb(Offset(w * 0.05f + w * 0.08f * sin(p * 4), h * 0.55f + h * 0.2f * cos(p * 2)), h * 0.75f, C.Purple, 0.18f)

        // light streaks, like passing road lights
        val streaks = listOf(
            Triple(0.30f, 6f, accent),
            Triple(0.65f, 10f, C.Sky),
            Triple(0.13f, 12f, C.Text)
        )
        streaks.forEachIndexed { i, (yFrac, period, color) ->
            val f = ((t * 60f / period) + i * 0.37f) % 1f
            val x = -0.3f * w + f * 1.6f * w
            val y = h * yFrac
            val len = w * 0.22f
            val fade = if (f < 0.15f) f / 0.15f else if (f > 0.85f) (1f - f) / 0.15f else 1f
            rotate(-12f, Offset(x, y)) {
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, color.copy(alpha = 0.8f * fade), Color.Transparent),
                        startX = x - len / 2,
                        endX = x + len / 2
                    ),
                    start = Offset(x - len / 2, y),
                    end = Offset(x + len / 2, y),
                    strokeWidth = 2f * density
                )
            }
        }

        // particles rising from the bottom
        val durations = listOf(10f, 12f, 15f, 20f)
        for (i in 0 until 16) {
            val dur = durations[i % 4]
            val f = ((t * 60f / dur) + i * 0.137f) % 1f
            val x = w * (((i * 83 + 37) % 1260) / 1260f)
            val y = h * (1.02f - f * 1.1f)
            val alpha = (if (f < 0.2f) f / 0.2f else 1f - (f - 0.2f) / 0.8f) * 0.8f
            val color = when (i % 3) {
                0 -> accent
                1 -> C.Sky
                else -> C.Text
            }
            val r = (1.5f + (i % 3) * 0.6f) * density
            drawCircle(color.copy(alpha = alpha * 0.25f), radius = r * 4f, center = Offset(x, y))
            drawCircle(color.copy(alpha = alpha), radius = r, center = Offset(x, y))
        }
    }
}

private fun DrawScope.orb(center: Offset, radius: Float, color: Color, alpha: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = alpha), color.copy(alpha = alpha * 0.35f), Color.Transparent),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

