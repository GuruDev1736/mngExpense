package com.guruprasad.mngexpense.ui.screens.onboarding

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/** The colours of the app icon, used for the rings. */
internal object Brand {
    val Navy = Color(0xFF1F3263)
    val Ink = Color(0xFF17264D)
    val Sky = Color(0xFFD9E2FF)
    val Green = Color(0xFF1BAF7A)
    val Amber = Color(0xFFEDA100)
    val Orange = Color(0xFFEB6834)
    val Pink = Color(0xFFE87BA4)
    val Blue = Color(0xFF9EC5FF)
}

/** One welcome page's colours. The background and the buttons blend into the next page's on a swipe. */
@Immutable
internal data class PagePalette(
    val background: Color,
    val text: Color,
    val softText: Color,
    val button: Color,
    val onButton: Color,
    val card: Color,
    val onCard: Color
) {
    val lightBackground: Boolean get() = background.luminance() > 0.5f

    fun blend(next: PagePalette, fraction: Float) = PagePalette(
        background = lerp(background, next.background, fraction),
        text = lerp(text, next.text, fraction),
        softText = lerp(softText, next.softText, fraction),
        button = lerp(button, next.button, fraction),
        onButton = lerp(onButton, next.onButton, fraction),
        card = lerp(card, next.card, fraction),
        onCard = lerp(onCard, next.onCard, fraction)
    )
}

private fun onDark(background: Color, card: Color, soft: Color) = PagePalette(
    background = background, text = Color.White, softText = soft,
    button = Brand.Sky, onButton = Brand.Ink, card = card, onCard = Color.White
)

private fun onLight(background: Color, text: Color, soft: Color) = PagePalette(
    background = background, text = text, softText = soft,
    button = text, onButton = Color.White, card = Color.White, onCard = text
)

private val Welcome = onDark(Brand.Navy, card = Color(0xFF2E4480), soft = Brand.Sky)

internal val LightPages = listOf(
    Welcome,
    onLight(Brand.Sky, Brand.Ink, Color(0xFF3B4A75)),
    onLight(Color(0xFFCFE5D3), Color(0xFF12351A), Color(0xFF2F5238)),
    onLight(Color(0xFFF7F8FF), Brand.Ink, Color(0xFF4A557A))
)

internal val DarkPages = listOf(
    Welcome,
    onDark(Color(0xFF141E3C), card = Color(0xFF24325C), soft = Color(0xFFBECBF2)),
    onDark(Color(0xFF10291A), card = Color(0xFF1F4029), soft = Color(0xFFB9D8C1)),
    onDark(Color(0xFF12151F), card = Color(0xFF222737), soft = Color(0xFFBCC3DA))
)

/** Text fields, switches and dialogs in the brand colours, whatever the phone's wallpaper colours. */
@Composable
internal fun OnboardingTheme(content: @Composable () -> Unit) {
    val scheme = if (isSystemInDarkTheme()) {
        darkColorScheme(
            primary = Color(0xFFB3C5FF), onPrimary = Brand.Ink,
            primaryContainer = Color(0xFF2E4480), onPrimaryContainer = Brand.Sky,
            secondaryContainer = Color(0xFF2E4480), onSecondaryContainer = Brand.Sky
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF38508F), onPrimary = Color.White,
            primaryContainer = Brand.Sky, onPrimaryContainer = Brand.Ink,
            secondaryContainer = Brand.Sky, onSecondaryContainer = Brand.Ink
        )
    }
    MaterialTheme(colorScheme = scheme, typography = MaterialTheme.typography, content = content)
}
