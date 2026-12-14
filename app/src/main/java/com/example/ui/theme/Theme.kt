package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.example.data.DarkThemeMode

@Immutable
data class UrbanEaseExtendedColors(
  val success: Color,
  val successContainer: Color,
  val offerAccent: Color,
  val offerContainer: Color,
  val primaryLight: Color,
  val mutedText: Color,
  val isDark: Boolean,
)

private val LightExtendedColors =
  UrbanEaseExtendedColors(
    success = SuccessGreen,
    successContainer = SuccessBg,
    offerAccent = WarningAmber,
    offerContainer = OfferBg,
    primaryLight = BrandPurpleLight,
    mutedText = MutedText,
    isDark = false,
  )

private val DarkExtendedColors =
  UrbanEaseExtendedColors(
    success = DarkSuccess,
    successContainer = DarkSuccessBg,
    offerAccent = DarkWarning,
    offerContainer = DarkOfferBg,
    primaryLight = DarkPurpleContainer,
    mutedText = DarkTextSecondary,
    isDark = true,
  )

val LocalUrbanEaseColors = staticCompositionLocalOf { LightExtendedColors }

object UrbanEaseTokens {
  val extended: UrbanEaseExtendedColors
    @Composable get() = LocalUrbanEaseColors.current
}

fun parseHexColorOrNull(hex: String): Color? {
  val clean = hex.trim()
  if (!Regex("^#[0-9A-Fa-f]{6}$").matches(clean)) return null
  return runCatching {
    val rgb = clean.substring(1).toLong(16)
    Color(0xFF000000L or rgb)
  }.getOrNull()
}

private fun lightSchemeFor(primary: Color, container: Color) =
  lightColorScheme(
    primary = primary,
    onPrimary = PureWhite,
    primaryContainer = container,
    onPrimaryContainer = primary,
    secondary = lerp(primary, Color.Black, 0.16f),
    onSecondary = PureWhite,
    secondaryContainer = LightGreySurface,
    onSecondaryContainer = PrimaryText,
    tertiary = SuccessGreen,
    onTertiary = PureWhite,
    tertiaryContainer = SuccessBg,
    onTertiaryContainer = SuccessGreen,
    background = PureWhite,
    onBackground = PrimaryText,
    surface = PureWhite,
    onSurface = PrimaryText,
    surfaceVariant = LightGreySurface,
    onSurfaceVariant = SecondaryText,
    outline = BorderGrey,
    outlineVariant = BorderGrey,
    error = ErrorRed,
    onError = PureWhite,
    errorContainer = ErrorBg,
    onErrorContainer = ErrorRed,
  )

private fun darkSchemeFor(primary: Color, container: Color) =
  darkColorScheme(
    primary = lerp(primary, PureWhite, 0.35f),
    onPrimary = DarkBackground,
    primaryContainer = container,
    onPrimaryContainer = DarkTextPrimary,
    secondary = primary,
    onSecondary = PureWhite,
    secondaryContainer = DarkSurfaceSecondary,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = DarkSuccess,
    onTertiary = DarkBackground,
    tertiaryContainer = DarkSuccessBg,
    onTertiaryContainer = DarkSuccess,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceSecondary,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = ErrorRed,
    onError = PureWhite,
  )

val UrbanEaseShapes =
  Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
  )

@Composable
fun UrbanEaseTheme(
  themeMode: DarkThemeMode = DarkThemeMode.LIGHT,
  primaryColorHex: String = "#6E42C1",
  content: @Composable () -> Unit,
) {
  val useDark =
    when (themeMode) {
      DarkThemeMode.SYSTEM -> isSystemInDarkTheme()
      DarkThemeMode.LIGHT -> false
      DarkThemeMode.DARK -> true
    }

  val parsedPrimary = remember(primaryColorHex) { parseHexColorOrNull(primaryColorHex) ?: BrandPurple }
  val lightContainer = remember(parsedPrimary) { lerp(parsedPrimary, PureWhite, 0.88f) }
  val darkContainer = remember(parsedPrimary) { lerp(parsedPrimary, DarkBackground, 0.65f) }

  val colorScheme =
    remember(useDark, parsedPrimary, lightContainer, darkContainer) {
      if (useDark) darkSchemeFor(parsedPrimary, darkContainer)
      else lightSchemeFor(parsedPrimary, lightContainer)
    }

  val extended =
    remember(useDark, lightContainer, darkContainer) {
      if (useDark) DarkExtendedColors.copy(primaryLight = darkContainer)
      else LightExtendedColors.copy(primaryLight = lightContainer)
    }

  CompositionLocalProvider(LocalUrbanEaseColors provides extended) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = UrbanEaseShapes,
      content = content,
    )
  }
}
