package com.rpuretigh.doctorwhoguide.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Colors from the website's `scss/base/_colors.scss`. */
object GuideColors {
    val Background = Color(0xFF161616)
    val Card = Color(0xFF232323)
    val Raised = Color(0xFF303030)
    val Blue = Color(0xFF87C0FF)
    val Yellow = Color(0xFFFFD100)
    val Green = Color(0xFF8BFF78)
    val PaleYellow = Color(0xFFFFE76A)
    val Red = Color(0xFFFF7171)
    val Secondary = Color(0xFFA8A8A8)
}

@Composable
fun GuideTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = GuideColors.Blue,
            onPrimary = GuideColors.Background,
            secondaryContainer = Color(0xFF34465A),
            onSecondaryContainer = GuideColors.Blue,
            background = GuideColors.Background,
            onBackground = Color.White,
            surface = GuideColors.Background,
            onSurface = Color.White,
            onSurfaceVariant = GuideColors.Secondary,
            surfaceContainerLow = GuideColors.Card,
            surfaceContainer = GuideColors.Raised,
            surfaceContainerHigh = GuideColors.Raised,
            surfaceContainerHighest = GuideColors.Raised,
        ),
        content = content,
    )
}
