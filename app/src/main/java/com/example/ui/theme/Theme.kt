package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DispacitoLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = NavyContainer,
    onPrimaryContainer = NavyPrimary,
    secondary = CalmOrange,
    onSecondary = Color.White,
    secondaryContainer = CalmOrangeContainer,
    onSecondaryContainer = CalmOrange,
    tertiary = NavySecondary,
    onTertiary = Color.White,
    error = UrgentRed,
    onError = Color.White,
    errorContainer = UrgentRedContainer,
    onErrorContainer = UrgentRed,
    background = LightBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = TextSecondary,
    outline = BorderHairline
)

private val DispacitoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun DispacitoTheme(
    isArabic: Boolean,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DispacitoLightColorScheme,
        typography = buildAppTypography(isArabic = isArabic),
        shapes = DispacitoShapes,
        content = content
    )
}
