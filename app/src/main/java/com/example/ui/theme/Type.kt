package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val IranYekanFamily = FontFamily(
  Font(R.font.iranyekan_thin, FontWeight.Thin),
  Font(R.font.iranyekan_light, FontWeight.Light),
  Font(R.font.iranyekan_regular, FontWeight.Normal),
  Font(R.font.iranyekan_medium, FontWeight.Medium),
  Font(R.font.iranyekan_bold, FontWeight.SemiBold),
  Font(R.font.iranyekan_bold, FontWeight.Bold),
  Font(R.font.iranyekan_extra_bold, FontWeight.ExtraBold),
  Font(R.font.iranyekan_black, FontWeight.Black)
)

// Backwards-compatible aliases
val DisplayFontFamily = IranYekanFamily
val BodyFontFamily = IranYekanFamily

// Generous line heights and ZERO letter-spacing so Persian glyphs stay connected and airy
val HesabyarTypography = Typography(
  displaySmall = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 32.sp,
    lineHeight = 46.sp,
    letterSpacing = 0.sp,
    color = TextPrimary,
    fontFeatureSettings = "tnum"
  ),
  headlineMedium = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 23.sp,
    lineHeight = 34.sp,
    letterSpacing = 0.sp,
    color = TextPrimary
  ),
  headlineSmall = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 18.sp,
    lineHeight = 28.sp,
    letterSpacing = 0.sp,
    color = TextPrimary
  ),
  titleLarge = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 20.sp,
    lineHeight = 30.sp,
    letterSpacing = 0.sp,
    color = TextPrimary
  ),
  titleMedium = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 16.sp,
    lineHeight = 26.sp,
    letterSpacing = 0.sp,
    color = TextPrimary
  ),
  titleSmall = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 14.sp,
    lineHeight = 23.sp,
    letterSpacing = 0.sp,
    color = TextPrimary
  ),
  bodyLarge = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 15.sp,
    lineHeight = 25.sp,
    letterSpacing = 0.sp,
    color = TextPrimary
  ),
  bodyMedium = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 23.sp,
    letterSpacing = 0.sp,
    color = TextSecondary
  ),
  bodySmall = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 12.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.sp,
    color = TextSecondary
  ),
  labelLarge = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 13.sp,
    lineHeight = 21.sp,
    letterSpacing = 0.sp
  ),
  labelMedium = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
    lineHeight = 19.sp,
    letterSpacing = 0.sp
  ),
  labelSmall = TextStyle(
    fontFamily = IranYekanFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 11.sp,
    lineHeight = 17.sp,
    letterSpacing = 0.sp
  )
)

fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum", letterSpacing = 0.sp)
