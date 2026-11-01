package com.example.catgames.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = CatOrange,
    secondary = CatOrangeDark,
    background = CatCream,
    surface = CatSurface,
    onPrimary = CatCream,
    onBackground = CatBrownText,
    onSurface = CatBrownText
)

@Composable
fun CatGamesTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
