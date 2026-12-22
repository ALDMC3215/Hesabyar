package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val HesabyarLightScheme = lightColorScheme(
  primary = BrandIndigo,
  onPrimary = Color.White,
  primaryContainer = BrandIndigoTint,
  onPrimaryContainer = BrandIndigoDark,
  secondary = IncomeEmerald,
  onSecondary = Color.White,
  secondaryContainer = IncomeEmeraldTint,
  onSecondaryContainer = IncomeEmeraldDark,
  tertiary = WarningAmber,
  onTertiary = Color.White,
  tertiaryContainer = WarningAmberTint,
  onTertiaryContainer = WarningAmberDark,
  error = ExpenseRose,
  onError = Color.White,
  errorContainer = ExpenseRoseTint,
  onErrorContainer = ExpenseRoseDark,
  background = AppCanvas,
  onBackground = TextPrimary,
  surface = SurfaceWhite,
  onSurface = TextPrimary,
  surfaceVariant = SurfaceSubtle,
  onSurfaceVariant = TextSecondary,
  outline = HairlineBorder,
  outlineVariant = BorderStrong
)

private val HesabyarShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HesabyarTheme(content: @Composable () -> Unit) {
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    MaterialTheme(
      colorScheme = HesabyarLightScheme,
      typography = HesabyarTypography,
      shapes = HesabyarShapes,
      content = content
    )
  }
}

@Composable
fun MyApplicationTheme(
  @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = false,
  @Suppress("UNUSED_PARAMETER") dynamicColor: Boolean = false,
  content: @Composable () -> Unit
) {
  HesabyarTheme(content = content)
}
