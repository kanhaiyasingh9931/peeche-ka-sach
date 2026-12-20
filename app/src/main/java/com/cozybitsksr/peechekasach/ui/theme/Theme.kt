package com.cozybitsksr.peechekasach.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val BrandForest = Color(0xFF14532D)
val BrandForestContainer = Color(0xFFDCFCE7)
val BrandAmber = Color(0xFFB45309)
val BrandAmberContainer = Color(0xFFFEF3C7)
val BrandRed = Color(0xFFB91C1C)
val BrandRedContainer = Color(0xFFFEE2E2)
val WarmBackground = Color(0xFFFAF8F4)
val WarmSurface = Color(0xFFFFFFFF)
val InkPrimary = Color(0xFF1C1917)
val InkSecondary = Color(0xFF57534E)
val BorderSubtle = Color(0xFFE7E2D8)

private val LightColors = lightColorScheme(
    primary = BrandForest,
    onPrimary = Color.White,
    primaryContainer = BrandForestContainer,
    onPrimaryContainer = BrandForest,
    secondary = BrandAmber,
    onSecondary = Color.White,
    secondaryContainer = BrandAmberContainer,
    onSecondaryContainer = BrandAmber,
    error = BrandRed,
    errorContainer = BrandRedContainer,
    background = WarmBackground,
    onBackground = InkPrimary,
    surface = WarmSurface,
    onSurface = InkPrimary,
    onSurfaceVariant = InkSecondary,
    outlineVariant = BorderSubtle,
)

private val AppTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        color = InkPrimary,
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = InkSecondary,
    ),
    labelLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
    ),
)

@Composable
fun PeecheKaSachTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        content = content,
    )
}
