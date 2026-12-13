package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = BrandNavy,
    onPrimary = BrandWhite,
    primaryContainer = BrandNavyContainer,
    onPrimaryContainer = BrandOnNavyContainer,
    secondary = BrandGoldRich,
    onSecondary = BrandWhite,
    secondaryContainer = BrandGoldContainer,
    onSecondaryContainer = BrandOnGoldContainer,
    tertiary = BrandGold,
    onTertiary = BrandNavyDeep,
    tertiaryContainer = BrandGoldContainer,
    onTertiaryContainer = BrandOnGoldContainer,
    background = BrandIvory,
    onBackground = BrandNavyDeep,
    surface = BrandSurfaceCard,
    onSurface = BrandNavyDeep,
    surfaceVariant = BrandSurfaceLow,
    onSurfaceVariant = Color(0xFF435069),
    surfaceContainerLowest = BrandWhite,
    surfaceContainerLow = BrandSurfaceLow,
    surfaceContainer = Color(0xFFECEFF6),
    surfaceContainerHigh = BrandSurfaceHighest,
    outline = BrandOutline,
    outlineVariant = BrandOutlineVariant,
    error = ErrorCrimson,
    onError = BrandWhite,
    errorContainer = ErrorCrimsonContainer,
    onErrorContainer = Color(0xFF410002),
)

private val DarkColorScheme = darkColorScheme(
    primary = BrandGold,
    onPrimary = BrandNavyDeep,
    primaryContainer = Color(0xFF1B3A73),
    onPrimaryContainer = Color(0xFFDCE7FF),
    secondary = Color(0xFFE4C97D),
    onSecondary = BrandNavyDeep,
    secondaryContainer = Color(0xFF47370A),
    onSecondaryContainer = Color(0xFFFDF0CA),
    tertiary = Color(0xFF8BB3F5),
    onTertiary = BrandNavyDeep,
    background = DarkBackground,
    onBackground = Color(0xFFF1F5FC),
    surface = DarkSurface,
    onSurface = Color(0xFFF1F5FC),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFB5C2DA),
    surfaceContainerLowest = Color(0xFF070E1A),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    outlineVariant = Color(0xFF263654),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AmuGuideTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content,
    )
}
