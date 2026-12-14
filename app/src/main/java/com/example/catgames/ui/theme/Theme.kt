package com.example.catgames.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import com.example.catgames.SeasonalPalette
import com.example.catgames.SeasonalTheme
import com.example.catgames.seasonalPaletteFor

val LocalSeasonalTheme = compositionLocalOf { SeasonalTheme.SPRING }
val LocalSeasonalPalette = compositionLocalOf { seasonalPaletteFor(SeasonalTheme.SPRING) }

@Composable
fun CatGamesTheme(
    seasonalTheme: SeasonalTheme = SeasonalTheme.SPRING,
    content: @Composable () -> Unit
) {
    val target = seasonalPaletteFor(seasonalTheme)
    val animSpec = tween<Color>(durationMillis = 850)

    val background by animateColorAsState(target.background, animSpec, label = "seasonBg")
    val surface by animateColorAsState(target.surface, animSpec, label = "seasonSurface")
    val surfaceVariant by animateColorAsState(target.surfaceVariant, animSpec, label = "seasonSurfaceVar")
    val primary by animateColorAsState(target.primary, animSpec, label = "seasonPrimary")
    val primaryDark by animateColorAsState(target.primaryDark, animSpec, label = "seasonPrimaryDark")
    val secondary by animateColorAsState(target.secondary, animSpec, label = "seasonSecondary")
    val accentSoft by animateColorAsState(target.accentSoft, animSpec, label = "seasonAccentSoft")
    val border by animateColorAsState(target.border, animSpec, label = "seasonBorder")
    val badgeContainer by animateColorAsState(target.badgeContainer, animSpec, label = "seasonBadgeBg")
    val badgeContent by animateColorAsState(target.badgeContent, animSpec, label = "seasonBadgeFg")

    val animatedPalette = target.copy(
        background = background,
        surface = surface,
        surfaceVariant = surfaceVariant,
        primary = primary,
        primaryDark = primaryDark,
        secondary = secondary,
        accentSoft = accentSoft,
        border = border,
        badgeContainer = badgeContainer,
        badgeContent = badgeContent
    )

    val colorScheme = lightColorScheme(
        primary = primary,
        secondary = secondary,
        tertiary = GhibliGold,
        background = background,
        surface = surface,
        surfaceVariant = surfaceVariant,
        outline = WarmBorder,
        outlineVariant = WarmBorder,
        onPrimary = WarmElevatedSurface,
        onSecondary = WarmElevatedSurface,
        onBackground = WarmPrimaryText,
        onSurface = WarmPrimaryText,
        onSurfaceVariant = WarmSecondaryText
    )

    CompositionLocalProvider(
        LocalSeasonalTheme provides seasonalTheme,
        LocalSeasonalPalette provides animatedPalette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
