package com.mycar.launcher.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val MAX_SPEED = 220f

/** Glass gauge: thin gradient arc, ticks, a white marker and a frosted disc with the number. */
@Composable
fun Speedometer(speed: Float, accent: Color, modifier: Modifier = Modifier) {
    val value by animateFloatAsState(speed.coerceIn(0f, MAX_SPEED), tween(600), label = "speed")

    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val side = min(maxWidth, maxHeight)
        Box(Modifier.size(side), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = size.minDimension * 0.04f
                val r = size.minDimension / 2f - stroke * 1.6f
                val c = center
                fun ring(radius: Float) = Pair(Offset(c.x - radius, c.y - radius), Size(radius * 2, radius * 2))

                // glass track + hairlines
                val (tl, sz) = ring(r)
                drawArc(Color(0x10FFFFFF), 135f, 270f, false, tl, sz, style = Stroke(stroke * 1.7f, cap = StrokeCap.Round))
                val (otl, osz) = ring(r + stroke * 1.3f)
                drawArc(Color(0x24FFFFFF), 135f, 270f, false, otl, osz, style = Stroke(density))
                val (itl, isz) = ring(r - stroke * 1.3f)
                drawArc(Color(0x14FFFFFF), 135f, 270f, false, itl, isz, style = Stroke(density))

                // value arc: faint at 0, full colour at the tip
                val sweep = 270f * value / MAX_SPEED
                if (sweep > 0.5f) {
                    val brush = Brush.sweepGradient(
                        0f to accent.copy(alpha = 0.87f),
                        0.125f to accent,
                        0.375f to accent.copy(alpha = 0.25f),
                        1f to accent.copy(alpha = 0.87f),
                        center = c
                    )
                    drawArc(brush, 135f, sweep, false, tl, sz, style = Stroke(stroke, cap = StrokeCap.Round))
                }

                // ticks every 20 km/h
                for (i in 0..11) {
                    val a = Math.toRadians((135.0 + 270.0 * i / 11.0))
                    val big = i % 2 == 0
                    val r1 = r - stroke * (if (big) 2.6f else 2.2f)
                    val r2 = r - stroke * 1.6f
                    drawLine(
                        color = if (big) Color(0x73FFFFFF) else Color(0x33FFFFFF),
                        start = Offset(c.x + r1 * cos(a).toFloat(), c.y + r1 * sin(a).toFloat()),
                        end = Offset(c.x + r2 * cos(a).toFloat(), c.y + r2 * sin(a).toFloat()),
                        strokeWidth = if (big) 2f * density else 1.5f * density,
                        cap = StrokeCap.Round
                    )
                }

                // marker at the tip
                val tip = Math.toRadians(135.0 + sweep)
                val tipPos = Offset(c.x + r * cos(tip).toFloat(), c.y + r * sin(tip).toFloat())
                drawCircle(Color.White, stroke * 0.8f, tipPos)
                drawCircle(accent, stroke * 0.8f, tipPos, style = Stroke(stroke * 0.3f))

                // frosted disc
                val discR = r * 0.64f
                drawCircle(
                    Brush.linearGradient(
                        listOf(Color(0x24FFFFFF), Color(0x08FFFFFF), Color(0x12FFFFFF)),
                        start = Offset(c.x - discR, c.y - discR),
                        end = Offset(c.x + discR, c.y + discR)
                    ),
                    discR, c
                )
                drawCircle(Color(0x2EFFFFFF), discR, c, style = Stroke(density))
                val (dtl, dsz) = ring(discR - density)
                drawArc(Color(0x59FFFFFF), 210f, 120f, false, dtl, dsz, style = Stroke(1.5f * density, cap = StrokeCap.Round))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    value.roundToInt().toString(),
                    fontSize = (side.value * 0.2f).sp,
                    fontWeight = FontWeight.Bold,
                    color = C.Text
                )
                Text("كم/س", fontSize = (side.value * 0.05f).sp, color = C.Sub)
            }
        }
    }
}
