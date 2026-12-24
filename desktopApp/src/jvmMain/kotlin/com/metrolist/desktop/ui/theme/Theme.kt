/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.desktop.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.metrolist.desktop.state.app.UiState
import com.metrolist.desktop.utils.DesktopFontManager
import com.metrolist.desktop.utils.MatugenColors
import com.metrolist.shared.settings.FontOption
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.MetrolistTypography
import com.metrolist.shared.ui.theme.currentAppLocaleList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.metrolist.shared.ui.theme.MetrolistTheme as SharedMetrolistTheme

@Composable
private fun appFontFamily(
    systemFamily: FontFamily,
    languageTag: String,
): FontFamily {
    val option = Settings.shared.appFont
    val revision = DesktopFontManager.revision
    val family by produceState(systemFamily, option, revision, systemFamily to languageTag) {
        value = systemFamily
        if (option != FontOption.SYSTEM) {
            value =
                withContext(Dispatchers.IO) {
                    // Compose does not pass TextStyle locales to Skia; keep the locale-matched system font as the fallback.
                    DesktopFontManager
                        .loadFontFamily(option)
                        ?.takeIf { DesktopFontManager.supportsLanguage(option, languageTag) }
                        ?: systemFamily
                }
        }
    }
    return family
}

@Composable
fun AppTypography(): Typography {
    val localeList = currentAppLocaleList()
    val sharedTypography = MetrolistTypography(localeList)
    val systemFamily = sharedTypography.bodyLarge.fontFamily ?: FontFamily.Default
    val family = appFontFamily(systemFamily, localeList[0].toLanguageTag())
    return Typography(
        fontFamily = family,
        displayLarge = sharedTypography.displayLarge.copy(fontFamily = family),
        displayMedium = sharedTypography.displayMedium.copy(fontFamily = family),
        displaySmall = sharedTypography.displaySmall.copy(fontFamily = family),
        headlineLarge = sharedTypography.headlineLarge.copy(fontFamily = family),
        headlineMedium = sharedTypography.headlineMedium.copy(fontFamily = family),
        headlineSmall = sharedTypography.headlineSmall.copy(fontFamily = family),
        titleLarge = sharedTypography.titleLarge.copy(fontFamily = family),
        titleMedium = sharedTypography.titleMedium.copy(fontFamily = family),
        titleSmall = sharedTypography.titleSmall.copy(fontFamily = family),
        bodyLarge = sharedTypography.bodyLarge.copy(fontFamily = family),
        bodyMedium = sharedTypography.bodyMedium.copy(fontFamily = family),
        bodySmall = sharedTypography.bodySmall.copy(fontFamily = family),
        labelLarge = sharedTypography.labelLarge.copy(fontFamily = family),
        labelMedium = sharedTypography.labelMedium.copy(fontFamily = family),
        labelSmall = sharedTypography.labelSmall.copy(fontFamily = family),
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MetrolistTheme(
    seedColor: Color = UiState.seedColor,
    pureBlack: Boolean = Settings.shared.isPureBlackTheme(),
    content: @Composable () -> Unit,
) {
    val isDark = Settings.shared.getCurrentThemeIsDark()
    val matugen = MatugenColors.palette

    SharedMetrolistTheme(
        seedColor = seedColor,
        darkTheme = isDark,
        pureBlack = if (isDark) true else pureBlack,
        seedFromArtwork = UiState.seedFromArtwork,
        colorScheme = matugen?.let { if (isDark) it.dark else it.light },
        playerDarkColorScheme = matugen?.dark,
    ) {
        val baseScheme = MaterialTheme.colorScheme
        val kanyonScheme = if (isDark) baseScheme.toKanyonMonochromeDark() else baseScheme
        MaterialExpressiveTheme(
            colorScheme = kanyonScheme,
            shapes = MaterialTheme.shapes,
            typography = AppTypography(),
            motionScheme = MotionScheme.expressive(),
            content = content,
        )
    }
}

private fun ColorScheme.toKanyonMonochromeDark(): ColorScheme =
    copy(
        primary = Color.White,
        onPrimary = Color.Black,
        primaryContainer = Color(0xFF222222),
        onPrimaryContainer = Color.White,
        secondary = Color(0xFFE5E5E5),
        onSecondary = Color.Black,
        secondaryContainer = Color(0xFF1F1F1F),
        onSecondaryContainer = Color.White,
        tertiary = Color(0xFFD4D4D4),
        onTertiary = Color.Black,
        tertiaryContainer = Color(0xFF1C1C1C),
        onTertiaryContainer = Color.White,
        background = Color.Black,
        onBackground = Color.White,
        surface = Color.Black,
        onSurface = Color.White,
        surfaceVariant = Color(0xFF141414),
        onSurfaceVariant = Color(0xFF9E9E9E),
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = Color(0xFF0A0A0A),
        surfaceContainer = Color(0xFF111111),
        surfaceContainerHigh = Color(0xFF171717),
        surfaceContainerHighest = Color(0xFF202020),
        outline = Color(0xFF333333),
        outlineVariant = Color(0xFF1F1F1F),
        inverseSurface = Color.White,
        inverseOnSurface = Color.Black,
        inversePrimary = Color.Black,
        surfaceTint = Color.Transparent,
    )
