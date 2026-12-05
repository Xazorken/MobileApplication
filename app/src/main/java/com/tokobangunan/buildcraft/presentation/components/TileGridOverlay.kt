package com.tokobangunan.buildcraft.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

/** Garis nat sederhana untuk swatch keramik. */
@Composable
fun TileGridOverlay(modifier: Modifier = Modifier, cells: Int = 3, color: Color = Color.White.copy(alpha = 0.6f)) {
    Canvas(modifier) {
        val stroke = 1.5f
        for (i in 1 until cells) {
            val x = size.width * i / cells
            val y = size.height * i / cells
            drawLine(color, Offset(x, 0f), Offset(x, size.height), stroke)
            drawLine(color, Offset(0f, y), Offset(size.width, y), stroke)
        }
    }
}
