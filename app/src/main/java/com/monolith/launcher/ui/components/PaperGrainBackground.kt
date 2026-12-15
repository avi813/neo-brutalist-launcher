package com.monolith.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import com.monolith.launcher.ui.theme.MonolithTheme
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor

/**
 * Generates a static, tileable 128x128 grain texture once per theme polarity
 * and tiles it via ImageShader in drawBehind for zero-overhead 60/120fps rendering.
 */
@Composable
fun PaperGrainBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = MonolithTheme.colors
    val grainBrush = remember(colors.isDark) {
        val bitmap = buildGrainTile(isDark = colors.isDark)
        ShaderBrush(ImageShader(bitmap, TileMode.Repeated, TileMode.Repeated))
    }

    Box(
        modifier = modifier
            .background(colors.paper)
            .drawBehind {
                drawRect(brush = grainBrush)
            },
        content = content
    )
}

private fun buildGrainTile(isDark: Boolean): ImageBitmap {
    val size = 128
    val pixels = IntArray(size * size)
    var seed = if (isDark) 0x51A7F3C1 else 0x29E4B107
    val baseRgb = if (isDark) 0xFFFFFF else 0x111111

    for (i in pixels.indices) {
        // Fast deterministic xorshift32 PRNG
        seed = seed xor (seed shl 13)
        seed = seed xor (seed ushr 17)
        seed = seed xor (seed shl 5)
        val n = seed and 0xFF
        val alpha = when {
            n < 18 -> 16
            n < 44 -> 9
            n < 78 -> 4
            else -> 0
        }
        pixels[i] = if (alpha == 0) {
            AndroidColor.TRANSPARENT
        } else {
            (alpha shl 24) or baseRgb
        }
    }

    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    bmp.setPixels(pixels, 0, size, 0, 0, size, size)
    return bmp.asImageBitmap()
}
