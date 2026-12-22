package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Container-aware responsive metrics tuned for Android phones from compact/zoomed
 * 320–360dp widths through Samsung Galaxy A52s 5G (411×914dp, 120Hz) and wider foldables/tablets.
 */
@Immutable
data class ResponsiveMetrics(
  val isCompact: Boolean,
  val isWide: Boolean,
  val screenPadding: Dp,
  val cardPadding: Dp,
  val cardGap: Dp,
  val chipGap: Dp,
  val balanceFontSize: TextUnit,
  val pillAmountFontSize: TextUnit,
  val contentMaxWidth: Dp,
  val dialogMaxWidth: Dp,
  val bottomNavClearance: Dp,
  val stickyBarClearance: Dp
)

@Composable
fun rememberResponsiveMetrics(maxWidth: Dp): ResponsiveMetrics {
  val fontScale = LocalDensity.current.fontScale
  return remember(maxWidth, fontScale) {
    val isCompact = maxWidth < 368.dp || fontScale >= 1.2f
    val isWide = maxWidth >= 460.dp
    ResponsiveMetrics(
      isCompact = isCompact,
      isWide = isWide,
      screenPadding = when {
        maxWidth < 350.dp -> 12.dp
        maxWidth < 380.dp -> 16.dp
        isWide -> 24.dp
        else -> 18.dp
      },
      cardPadding = when {
        isCompact -> 16.dp
        isWide -> 24.dp
        else -> 20.dp
      },
      cardGap = when {
        isCompact -> 14.dp
        isWide -> 20.dp
        else -> 16.dp
      },
      chipGap = if (isCompact) 8.dp else 10.dp,
      balanceFontSize = when {
        isCompact -> 25.sp
        isWide -> 32.sp
        else -> 29.sp
      },
      pillAmountFontSize = if (isCompact) 13.sp else 14.sp,
      contentMaxWidth = 560.dp,
      dialogMaxWidth = 420.dp,
      bottomNavClearance = 128.dp,
      stickyBarClearance = 104.dp
    )
  }
}
