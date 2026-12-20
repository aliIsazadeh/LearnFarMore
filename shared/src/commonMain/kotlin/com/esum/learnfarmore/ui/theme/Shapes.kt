package com.esum.learnfarmore.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.data.ThemeStyle

val LearnFarMoreShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(50),
)

private val SciFiShapes = Shapes(
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(50),
)

private val HighContrastShapes = Shapes(
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(50),
)

private val FocusShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(50),
)

fun learnFarMoreShapes(style: ThemeStyle): Shapes = when (style) {
    ThemeStyle.NORMAL, ThemeStyle.DIGITAL_ART -> LearnFarMoreShapes
    ThemeStyle.SCI_FI -> SciFiShapes
    ThemeStyle.HIGH_CONTRAST -> HighContrastShapes
    ThemeStyle.FOCUS -> FocusShapes
}
