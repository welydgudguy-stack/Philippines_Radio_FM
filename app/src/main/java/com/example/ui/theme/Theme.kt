package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class RadioExtendedColors(
  val line: Color,
  val muted: Color,
  val infoBg: Color,
  val infoBorder: Color,
  val infoText: Color,
  val waveBg: Color,
  val isDark: Boolean,
)

private val LightExtendedColors = RadioExtendedColors(
  line = LightLine,
  muted = LightMuted,
  infoBg = LightInfoBg,
  infoBorder = LightInfoBorder,
  infoText = LightInfoText,
  waveBg = LightBackground,
  isDark = false,
)

private val DarkExtendedColors = RadioExtendedColors(
  line = DarkLine,
  muted = DarkMuted,
  infoBg = DarkInfoBg,
  infoBorder = DarkInfoBorder,
  infoText = DarkInfoText,
  waveBg = DarkWaveBg,
  isDark = true,
)

val LocalRadioColors = staticCompositionLocalOf { LightExtendedColors }

private val DarkColorScheme = darkColorScheme(
  primary = BrandNavActive,
  onPrimary = Color.White,
  secondary = BrandCyan,
  onSecondary = Color.White,
  tertiary = BrandGold,
  background = DarkBackground,
  onBackground = DarkInk,
  surface = DarkSurface,
  onSurface = DarkInk,
  surfaceVariant = DarkWaveBg,
  onSurfaceVariant = DarkMuted,
  outline = DarkLine,
  error = BrandRed,
)

private val LightColorScheme = lightColorScheme(
  primary = BrandBlue,
  onPrimary = Color.White,
  secondary = BrandBlueLight,
  onSecondary = Color.White,
  tertiary = BrandGold,
  background = LightBackground,
  onBackground = LightInk,
  surface = LightSurface,
  onSurface = LightInk,
  surfaceVariant = LightInfoBg,
  onSurfaceVariant = LightMuted,
  outline = LightLine,
  error = BrandRed,
)

private val RadioShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(25.dp),
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val extended = if (darkTheme) DarkExtendedColors else LightExtendedColors
  CompositionLocalProvider(LocalRadioColors provides extended) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = RadioShapes,
      content = content,
    )
  }
}

object RadioTheme {
  val colors: RadioExtendedColors
    @Composable
    @ReadOnlyComposable
    get() = LocalRadioColors.current
}
