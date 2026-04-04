package com.codetech.finoradashboard.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun Modifier.softShadow(
    color: Color = Color(0xFF1A3A6B).copy(alpha = 0.10f),
    cornerRadius: Dp = 20.dp,
    blurRadius: Dp      = 24.dp,
    offsetY: Dp         = 8.dp,
    offsetX: Dp         = 0.dp,
): Modifier = this.drawBehind {
    drawIntoCanvas { canvas ->
        val paint = Paint()
        paint.asFrameworkPaint().apply {
            isAntiAlias = true
            this.color = android.graphics.Color.TRANSPARENT
            setShadowLayer(
                blurRadius.toPx(),
                offsetX.toPx(),
                offsetY.toPx(),
                color.toArgb()
            )
        }
        canvas.nativeCanvas.drawRoundRect(
            android.graphics.RectF(0f, 0f, size.width, size.height),
            cornerRadius.toPx(),
            cornerRadius.toPx(),
            paint.asFrameworkPaint()
        )
    }
}