package com.esum.learnfarmore.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.esum.learnfarmore.data.ThemeStyle
import com.esum.learnfarmore.shared.resources.Res
import com.esum.learnfarmore.shared.resources.vazirmatn_bold
import com.esum.learnfarmore.shared.resources.vazirmatn_medium
import com.esum.learnfarmore.shared.resources.vazirmatn_regular
import com.esum.learnfarmore.shared.resources.vazirmatn_semibold
import org.jetbrains.compose.resources.Font

@Composable
fun vazirmatnFontFamily(): FontFamily {
    val regular = Font(Res.font.vazirmatn_regular, weight = FontWeight.Normal)
    val medium = Font(Res.font.vazirmatn_medium, weight = FontWeight.Medium)
    val semiBold = Font(Res.font.vazirmatn_semibold, weight = FontWeight.SemiBold)
    val bold = Font(Res.font.vazirmatn_bold, weight = FontWeight.Bold)
    return remember(regular, medium, semiBold, bold) {
        FontFamily(regular, medium, semiBold, bold)
    }
}

fun learnFarMoreTypography(
    fontScale: Float = 1f,
    style: ThemeStyle = ThemeStyle.NORMAL,
    fontFamily: FontFamily = FontFamily.Default,
): Typography {
    val labelFont = when {
        fontFamily != FontFamily.Default -> fontFamily
        style == ThemeStyle.SCI_FI -> FontFamily.Monospace
        else -> FontFamily.Default
    }
    val headlineWeight = if (style == ThemeStyle.HIGH_CONTRAST) FontWeight.Bold else FontWeight.SemiBold
    val bodyWeight = if (style == ThemeStyle.HIGH_CONTRAST) FontWeight.Medium else FontWeight.Normal
    val labelWeight = if (style == ThemeStyle.HIGH_CONTRAST) FontWeight.Bold else FontWeight.SemiBold
    val bodyLineScale = if (style == ThemeStyle.FOCUS) 1.08f else 1f
    val defaults = Typography()
    return Typography(
        displayLarge = defaults.displayLarge.copy(fontFamily = fontFamily),
        displayMedium = defaults.displayMedium.copy(fontFamily = fontFamily),
        displaySmall = defaults.displaySmall.copy(fontFamily = fontFamily),
        headlineLarge = defaults.headlineLarge.copy(fontFamily = fontFamily),
        headlineMedium = defaults.headlineMedium.copy(fontFamily = fontFamily),
        headlineSmall = TextStyle(
            fontSize = (20f * fontScale).sp,
            lineHeight = (26f * fontScale).sp,
            fontWeight = headlineWeight,
            fontFamily = fontFamily,
        ),
        titleLarge = defaults.titleLarge.copy(fontFamily = fontFamily),
        titleMedium = TextStyle(
            fontSize = (16f * fontScale).sp,
            lineHeight = (22f * fontScale).sp,
            fontWeight = headlineWeight,
            fontFamily = fontFamily,
        ),
        titleSmall = TextStyle(
            fontSize = (14f * fontScale).sp,
            lineHeight = (20f * fontScale).sp,
            fontWeight = headlineWeight,
            fontFamily = fontFamily,
        ),
        bodyLarge = TextStyle(
            fontSize = (15f * fontScale).sp,
            lineHeight = (22f * fontScale * bodyLineScale).sp,
            fontWeight = bodyWeight,
            fontFamily = fontFamily,
        ),
        bodyMedium = TextStyle(
            fontSize = (14f * fontScale).sp,
            lineHeight = (20f * fontScale * bodyLineScale).sp,
            fontWeight = bodyWeight,
            fontFamily = fontFamily,
        ),
        bodySmall = TextStyle(
            fontSize = (12f * fontScale).sp,
            lineHeight = (18f * fontScale * bodyLineScale).sp,
            fontWeight = bodyWeight,
            fontFamily = fontFamily,
        ),
        labelLarge = TextStyle(
            fontSize = (14f * fontScale).sp,
            lineHeight = (18f * fontScale).sp,
            fontWeight = labelWeight,
            fontFamily = labelFont,
        ),
        labelMedium = TextStyle(
            fontSize = (12f * fontScale).sp,
            lineHeight = (16f * fontScale).sp,
            fontWeight = if (style == ThemeStyle.HIGH_CONTRAST) FontWeight.Bold else FontWeight.Medium,
            fontFamily = labelFont,
        ),
        labelSmall = TextStyle(
            fontSize = (11f * fontScale).sp,
            lineHeight = (14f * fontScale).sp,
            fontWeight = labelWeight,
            fontFamily = labelFont,
        ),
    )
}

val LearnFarMoreTypography = learnFarMoreTypography(1f)
