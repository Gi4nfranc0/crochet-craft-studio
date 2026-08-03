package com.example.util

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun Modifier.dashedBorder(
    width: Dp,
    color: Color,
    shape: Shape = RectangleShape,
    on: Dp = 4.dp,
    off: Dp = 4.dp
): Modifier = this.drawWithCache {
    val onPx = on.toPx()
    val offPx = off.toPx()
    val widthPx = width.toPx()
    val stroke = Stroke(
        width = widthPx,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(onPx, offPx), 0f)
    )
    val outline = shape.createOutline(size, layoutDirection, this)
    onDrawWithContent {
        drawContent()
        drawOutline(outline, color, style = stroke)
    }
}
