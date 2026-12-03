package com.sangrechy.devwidgets.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GoogleDarkColorScheme = darkColorScheme(
    primary = GoogleBluePrimary,
    onPrimary = GoogleOnPrimary,
    primaryContainer = GooglePrimaryContainer,
    onPrimaryContainer = GoogleOnPrimaryContainer,
    secondary = GoogleSecondary,
    onSecondary = GoogleOnSecondary,
    secondaryContainer = GoogleSecondaryContainer,
    onSecondaryContainer = GoogleOnSecondaryContainer,
    tertiary = GoogleTertiary,
    onTertiary = GoogleOnTertiary,
    tertiaryContainer = GoogleTertiaryContainer,
    onTertiaryContainer = GoogleOnTertiaryContainer,
    error = GoogleError,
    onError = GoogleOnError,
    errorContainer = GoogleErrorContainer,
    onErrorContainer = GoogleOnErrorContainer,
    background = GoogleSurface,
    onBackground = GoogleOnSurface,
    surface = GoogleSurface,
    onSurface = GoogleOnSurface,
    surfaceVariant = GoogleSurfaceHigh,
    onSurfaceVariant = GoogleOnSurfaceVariant,
    surfaceContainerLowest = GoogleSurfaceLowest,
    surfaceContainerLow = GoogleSurfaceLow,
    surfaceContainer = GoogleSurfaceContainer,
    surfaceContainerHigh = GoogleSurfaceHigh,
    surfaceContainerHighest = GoogleSurfaceHighest,
    outline = GoogleOutline,
    outlineVariant = GoogleOutlineVariant
)

private val GoogleShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DevWidgetsTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GoogleDarkColorScheme,
        typography = Typography,
        shapes = GoogleShapes,
        content = content
    )
}
