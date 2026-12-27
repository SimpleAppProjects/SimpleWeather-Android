package com.thewizrd.simpleweather.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.protolayout.types.LayoutColor

internal val wearColorScheme: ColorScheme = ColorScheme(
    primary = Color(0xFFA2C9FD),
    primaryContainer = Color(0xFF1C4975),
    primaryDim = Color(0xFFA2C9FD),
    onPrimary = Color(0xFF00325A),
    onPrimaryContainer = Color(0xFFD2E4FF),

    secondary = Color(0xFF95CDF7),
    secondaryContainer = Color(0xFF004B6F),
    secondaryDim = Color(0xFF95CDF7),
    onSecondary = Color(0xFF00344E),
    onSecondaryContainer = Color(0xFFC9E6FF),

    tertiary = Color(0xFFA9C7FF),
    tertiaryContainer = Color(0xFF264777),
    tertiaryDim = Color(0xFFA9C7FF),
    onTertiary = Color(0xFF07305F),
    onTertiaryContainer = Color(0xFFD6E3FF),

    surfaceContainer = Color(0xFF1D2024),
    surfaceContainerLow = Color(0xFF191C20),
    surfaceContainerHigh = Color(0xFF272A2F),
    onSurface = Color(0xFFE1E2E8),
    onSurfaceVariant = Color(0xFFC3C6CF),

    error = Color(0xFFFFB4AB),
    errorDim = Color(0xFFBA1B1B),
    errorContainer = Color(0xFF93000A),
    onError = Color(0xFF690005),
    onErrorContainer = Color(0xFFFFDAD6),

    //background = Color(0xFF111418),
    //onBackground = Color(0xFFE1E2E8),

    outline = Color(0xFF8D9199),
    outlineVariant = Color(0xFF43474E),
)

internal val premiumColorScheme: ColorScheme = ColorScheme(
    primary = Color(0xFFFFEC9D),
    primaryContainer = Color(0xFFFFDD00),
    primaryDim = Color(0xFFFFDD00),
    onPrimary = Color(0xFF655700),
    onPrimaryContainer = Color(0xFF5C4F00),

    secondary = Color(0xFFAE9E53),
    secondaryContainer = Color(0xFF554903),
    secondaryDim = Color(0xFFE7D583),
    onSecondary = Color(0xFF262000),
    onSecondaryContainer = Color(0xFFE7D483),

    tertiary = Color(0xFFFFEC9D),
    tertiaryContainer = Color(0xFFF8DE5C),
    tertiaryDim = Color(0xFFEAD050),
    onTertiary = Color(0xFF655700),
    onTertiaryContainer = Color(0xFF5C4F00),

    surfaceContainer = Color(0xFF1F1901),
    surfaceContainerLow = Color(0xFF181300),
    surfaceContainerHigh = Color(0xFF251F02),
    onSurface = Color(0xFFF4E6AF),
    onSurfaceVariant = Color(0xFFB7AB79),

    error = Color(0xFFFF7351),
    errorDim = Color(0xFFBA1B1B),
    errorContainer = Color(0xFF932408),
    onError = Color(0xFF450900),
    onErrorContainer = Color(0xFFFFD1C7),

    //background = Color(0xFF111418),
    //onBackground = Color(0xFFE1E2E8),

    outline = Color(0xFF807548),
    outlineVariant = Color(0xFF51481F),
)

val wearTileColorScheme = androidx.wear.protolayout.material3.ColorScheme(
    primary = LayoutColor(wearColorScheme.primary.toArgb()),
    onPrimary = LayoutColor(wearColorScheme.onPrimary.toArgb()),
    primaryContainer = LayoutColor(wearColorScheme.primaryContainer.toArgb()),
    onPrimaryContainer = LayoutColor(wearColorScheme.onPrimaryContainer.toArgb()),
    primaryDim = LayoutColor(wearColorScheme.primaryDim.toArgb()),

    secondary = LayoutColor(wearColorScheme.secondary.toArgb()),
    onSecondary = LayoutColor(wearColorScheme.onSecondary.toArgb()),
    secondaryContainer = LayoutColor(wearColorScheme.secondaryContainer.toArgb()),
    onSecondaryContainer = LayoutColor(wearColorScheme.onSecondaryContainer.toArgb()),
    secondaryDim = LayoutColor(wearColorScheme.secondaryDim.toArgb()),

    tertiary = LayoutColor(wearColorScheme.tertiary.toArgb()),
    onTertiary = LayoutColor(wearColorScheme.onTertiary.toArgb()),
    tertiaryContainer = LayoutColor(wearColorScheme.tertiaryContainer.toArgb()),
    onTertiaryContainer = LayoutColor(wearColorScheme.onTertiaryContainer.toArgb()),
    tertiaryDim = LayoutColor(wearColorScheme.tertiaryDim.toArgb()),

    surfaceContainer = LayoutColor(wearColorScheme.surfaceContainer.toArgb()),
    surfaceContainerHigh = LayoutColor(wearColorScheme.surfaceContainerHigh.toArgb()),
    surfaceContainerLow = LayoutColor(wearColorScheme.surfaceContainerLow.toArgb()),
    onSurface = LayoutColor(wearColorScheme.onSurface.toArgb()),
    onSurfaceVariant = LayoutColor(wearColorScheme.onSurfaceVariant.toArgb()),

    outline = LayoutColor(wearColorScheme.outline.toArgb()),
    outlineVariant = LayoutColor(wearColorScheme.outlineVariant.toArgb()),

    error = LayoutColor(wearColorScheme.error.toArgb()),
    onError = LayoutColor(wearColorScheme.onError.toArgb()),
    errorContainer = LayoutColor(wearColorScheme.errorContainer.toArgb()),
    onErrorContainer = LayoutColor(wearColorScheme.onErrorContainer.toArgb()),

    errorDim = LayoutColor(wearColorScheme.errorDim.toArgb()),
)