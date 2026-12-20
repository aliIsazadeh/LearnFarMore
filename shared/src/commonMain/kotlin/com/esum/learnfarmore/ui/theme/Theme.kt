package com.esum.learnfarmore.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import com.esum.learnfarmore.data.AppLanguage
import com.esum.learnfarmore.data.NormalAccentColor
import com.esum.learnfarmore.data.ThemeStyle

@Composable
fun LearnFarMoreTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontScale: Float = 1f,
    themeStyle: ThemeStyle = ThemeStyle.NORMAL,
    normalAccentColor: NormalAccentColor = NormalAccentColor.ROASTED_PECAN,
    language: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit,
) {
    val fontFamily = if (language == AppLanguage.PERSIAN) {
        vazirmatnFontFamily()
    } else {
        FontFamily.Default
    }
    MaterialTheme(
        colorScheme = learnFarMoreColorScheme(
            style = themeStyle,
            darkTheme = darkTheme,
            normalAccent = normalAccentColor,
        ),
        shapes = learnFarMoreShapes(themeStyle),
        typography = learnFarMoreTypography(
            fontScale = fontScale,
            style = themeStyle,
            fontFamily = fontFamily,
        ),
        content = content,
    )
}
