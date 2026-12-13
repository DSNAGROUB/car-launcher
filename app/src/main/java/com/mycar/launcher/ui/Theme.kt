package com.mycar.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object C {
    val Bg = Color(0xFF07090D)
    val Text = Color(0xFFF2EEE6)
    val Sub = Color(0xFFC9C2B5)
    val Muted = Color(0xFF9AA3B2)
    val Glass = Color(0x80141820)
    val Stroke = Color(0x17FFFFFF)
    val Ink = Color(0xFF14110B)
    val Blue = Color(0xFF3B4BD8)
    val Purple = Color(0xFF8B3FD9)
    val Sky = Color(0xFF7FA8FF)
}

/** Frosted-glass card: translucent fill, faint top sheen, hairline border. */
fun Modifier.glass(radius: Dp = 22.dp, tint: Color = C.Glass): Modifier {
    val shape = RoundedCornerShape(radius)
    return this
        .clip(shape)
        .background(tint, shape)
        .background(Brush.verticalGradient(listOf(Color(0x14FFFFFF), Color(0x03FFFFFF))), shape)
        .border(1.dp, C.Stroke, shape)
}

/**
 * Same look as [glass] but without clipping the content. Used around the YouTube WebView:
 * on some head-unit GPUs a WebView inside a clipped layer renders black.
 */
fun Modifier.glassNoClip(radius: Dp = 22.dp, tint: Color = C.Glass): Modifier {
    val shape = RoundedCornerShape(radius)
    return this
        .background(tint, shape)
        .background(Brush.verticalGradient(listOf(Color(0x14FFFFFF), Color(0x03FFFFFF))), shape)
        .border(1.dp, C.Stroke, shape)
}
