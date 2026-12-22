package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * Bundled IRANYekan static font family mapped strictly to distinct font weights present in res/font/.
 * Note: IRANYekan does not include a separate SemiBold TTF or OpenType `tnum` table.
 */
val IranYekanFamily = FontFamily(
  Font(R.font.iranyekan_thin, FontWeight.Thin),
  Font(R.font.iranyekan_light, FontWeight.Light),
  Font(R.font.iranyekan_regular, FontWeight.Normal),
  Font(R.font.iranyekan_medium, FontWeight.Medium),
  Font(R.font.iranyekan_bold, FontWeight.Bold),
  Font(R.font.iranyekan_extra_bold, FontWeight.ExtraBold),
  Font(R.font.iranyekan_black, FontWeight.Black)
)

// Backwards-compatible aliases
val DisplayFontFamily = IranYekanFamily
val BodyFontFamily = IranYekanFamily

// Generous line heights and ZERO letter-spacing so connected Persian script renders cleanly
val HesabyarTypography = Typography(
  // Hero financial value
  displaySmall = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 30.sp,
    lineHeight = 44.sp,
    letterSpacing = 0.sp,
    color = TextPrimary
  ),
  // Primary page titles
  headlineMedium = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 22.sp,
    lineHeight = 32.sp,
    letterSpacing = 0.sp,
    color = TextPrimary
  ),
  // Sheet & modal titles
  headlineSmall = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 18.sp,
    lineHeight = 28.sp,
    letterSpacing = 0.sp,
    color = TextPrimary
  ),
  // Secondary prominent financial figures
  titleLarge = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 19.sp,
    lineHeight = 29.sp,
    letterSpacing = 0.sp,
    color = TextPrimary
  ),
  // Card & section titles
  titleMedium = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 16.sp,
    lineHeight = 25.sp,
    letterSpacing = 0.sp,
    color = TextPrimary
  ),
  // Row titles & card sub-headers
  titleSmall = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 14.sp,
    lineHeight = 22.sp,
    letterSpacing = 0.sp,
    color = TextPrimary
  ),
  bodyLarge = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 15.sp,
    lineHeight = 24.sp,
    letterSpacing = 0.sp,
    color = TextPrimary
  ),
  bodyMedium = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 22.sp,
    letterSpacing = 0.sp,
    color = TextSecondary
  ),
  // Captions & secondary helper text
  bodySmall = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 12.sp,
    lineHeight = 19.sp,
    letterSpacing = 0.sp,
    color = TextSecondary
  ),
  labelLarge = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 13.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.sp
  ),
  labelMedium = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
    lineHeight = 18.sp,
    letterSpacing = 0.sp
  ),
  labelSmall = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 11.sp,
    lineHeight = 16.sp,
    letterSpacing = 0.sp
  )
)

/**
 * Ensures clean Persian/numeric rendering with zero letter spacing (without assuming unsupported OpenType `tnum`).
 */
fun TextStyle.tabular(): TextStyle = copy(letterSpacing = 0.sp)
