package com.esum.learnfarmore.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.data.NormalAccentColor
import com.esum.learnfarmore.data.ThemeStyle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class ThemeTokensTest {

    @Test
    fun verifyLightAndDarkColors() {
        assertNotEquals(LearnFarMoreLightColors.background, LearnFarMoreLightColors.surface)
        assertNotEquals(LearnFarMoreDarkColors.background, LearnFarMoreDarkColors.surface)

        assertNotEquals(Color.Transparent, LearnFarMoreLightColors.primary)
        assertNotEquals(Color.Transparent, LearnFarMoreLightColors.tertiary)
        assertNotEquals(Color.Transparent, LearnFarMoreLightColors.error)

        assertNotEquals(Color.Transparent, LearnFarMoreDarkColors.primary)
        assertNotEquals(Color.Transparent, LearnFarMoreDarkColors.tertiary)
        assertNotEquals(Color.Transparent, LearnFarMoreDarkColors.error)

        assertNotEquals(LearnFarMoreLightColors.primary, LearnFarMoreLightColors.onPrimary)
        assertNotEquals(LearnFarMoreLightColors.surface, LearnFarMoreLightColors.onSurface)

        assertNotEquals(LearnFarMoreDarkColors.primary, LearnFarMoreDarkColors.onPrimary)
        assertNotEquals(LearnFarMoreDarkColors.surface, LearnFarMoreDarkColors.onSurface)
    }

    @Test
    fun verifyShapes() {
        assertEquals(RoundedCornerShape(16.dp), LearnFarMoreShapes.medium)
    }

    @Test
    fun verifyTypography() {
        assertEquals(15f, LearnFarMoreTypography.bodyLarge.fontSize.value)
        assertEquals(14f, LearnFarMoreTypography.bodyMedium.fontSize.value)
        assertEquals(12f, LearnFarMoreTypography.bodySmall.fontSize.value)
        assertTrue(learnFarMoreTypography(1.15f).bodyMedium.fontSize.value > LearnFarMoreTypography.bodyMedium.fontSize.value)
        assertTrue(learnFarMoreTypography(0.9f).bodyMedium.fontSize.value < LearnFarMoreTypography.bodyMedium.fontSize.value)
        assertEquals(FontFamily.Monospace, learnFarMoreTypography(style = ThemeStyle.SCI_FI).labelLarge.fontFamily)
        assertEquals(FontWeight.Bold, learnFarMoreTypography(style = ThemeStyle.HIGH_CONTRAST).titleSmall.fontWeight)
    }

    @Test
    fun verifyAllThemeStylesHaveValidLightAndDarkSchemes() {
        for (style in ThemeStyle.entries) {
            val light = learnFarMoreColorScheme(style = style, darkTheme = false)
            val dark = learnFarMoreColorScheme(style = style, darkTheme = true)

            assertNotEquals(light.primary, light.onPrimary, "Light primary == onPrimary for $style")
            assertNotEquals(light.surface, light.onSurface, "Light surface == onSurface for $style")
            assertNotEquals(dark.primary, dark.onPrimary, "Dark primary == onPrimary for $style")
            assertNotEquals(dark.surface, dark.onSurface, "Dark surface == onSurface for $style")
            assertNotEquals(light.background, dark.background, "Light and dark background match for $style")
        }
    }

    @Test
    fun verifyNormalAccentColorsProduceDistinctSchemes() {
        assertEquals(LearnFarMoreLightColors, normalLightColorScheme(NormalAccentColor.ROASTED_PECAN))
        assertEquals(LearnFarMoreDarkColors, normalDarkColorScheme(NormalAccentColor.ROASTED_PECAN))

        val lightPrimaries = NormalAccentColor.entries.map { normalLightColorScheme(it).primary }.toSet()
        assertEquals(NormalAccentColor.entries.size, lightPrimaries.size)
    }

    @Test
    fun verifyShapesAdaptPerThemeStyle() {
        assertEquals(RoundedCornerShape(8.dp), learnFarMoreShapes(ThemeStyle.SCI_FI).medium)
        assertEquals(RoundedCornerShape(8.dp), learnFarMoreShapes(ThemeStyle.HIGH_CONTRAST).medium)
        assertEquals(RoundedCornerShape(16.dp), learnFarMoreShapes(ThemeStyle.NORMAL).medium)
    }
}
