package com.muhammadridha.fjalar.ui.components

import androidx.compose.ui.graphics.Color
import com.muhammadridha.fjalar.ui.theme.DarkLiquidGlassColors
import com.muhammadridha.fjalar.ui.theme.LightLiquidGlassColors
import com.muhammadridha.fjalar.ui.theme.ReducedTransparencyDarkLiquidGlassColors
import com.muhammadridha.fjalar.ui.theme.ReducedTransparencyLightLiquidGlassColors
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FullScreenIntentBannerTest {

    @Test
    fun settingsActionColorMeetsWcagAaContrastAndPreservesDarkModePrimary() {
        assertEquals(DarkLiquidGlassColors.primary, fullScreenIntentActionTextColor(DarkLiquidGlassColors))
        assertEquals(
            ReducedTransparencyDarkLiquidGlassColors.primary,
            fullScreenIntentActionTextColor(ReducedTransparencyDarkLiquidGlassColors),
        )

        val palettes = listOf(
            LightLiquidGlassColors,
            DarkLiquidGlassColors,
            ReducedTransparencyLightLiquidGlassColors,
            ReducedTransparencyDarkLiquidGlassColors,
        )
        for (palette in palettes) {
            val singlePillBg = compositeOver(palette.glassPill, palette.canvas)
            val nestedPillBg = compositeOver(palette.glassPill, singlePillBg)
            val actionColor = fullScreenIntentActionTextColor(palette)

            val singleRatio = contrastRatio(actionColor, singlePillBg)
            val nestedRatio = contrastRatio(actionColor, nestedPillBg)
            assertTrue(
                singleRatio >= 4.5 && nestedRatio >= 4.5,
                "FSI action contrast ($singleRatio / $nestedRatio) below 4.5 for isDark=${palette.isDark} reduced=${palette.isReducedTransparency}",
            )
        }
    }

    private fun compositeOver(foreground: Color, background: Color): Color {
        val alpha = foreground.alpha
        val invAlpha = 1f - alpha
        return Color(
            red = foreground.red * alpha + background.red * invAlpha,
            green = foreground.green * alpha + background.green * invAlpha,
            blue = foreground.blue * alpha + background.blue * invAlpha,
            alpha = 1f,
        )
    }

    private fun contrastRatio(foreground: Color, background: Color): Double {
        val l1 = relativeLuminance(foreground)
        val l2 = relativeLuminance(background)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(color: Color): Double {
        fun channelLuminance(c: Float): Double {
            val d = c.toDouble()
            return if (d <= 0.04045) d / 12.92 else ((d + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channelLuminance(color.red) +
            0.7152 * channelLuminance(color.green) +
            0.0722 * channelLuminance(color.blue)
    }
}
