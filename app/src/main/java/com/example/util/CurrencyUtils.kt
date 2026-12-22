package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

object CurrencyUtils {
  private val decimalFormat = DecimalFormat("#,###", DecimalFormatSymbols(Locale.US))

  private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
  private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

  fun normalizeDigits(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
      val pIdx = persianDigits.indexOf(ch)
      val aIdx = arabicDigits.indexOf(ch)
      when {
        pIdx >= 0 -> sb.append(('0' + pIdx))
        aIdx >= 0 -> sb.append(('0' + aIdx))
        ch == '٬' -> sb.append(',')
        ch == '٫' -> sb.append('.')
        else -> sb.append(ch)
      }
    }
    return sb.toString()
  }

  fun toPersianDigits(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
      if (ch in '0'..'9') {
        sb.append(persianDigits[ch - '0'])
      } else {
        sb.append(ch)
      }
    }
    return sb.toString()
  }

  fun formatNumber(amount: Long): String = toPersianDigits(decimalFormat.format(abs(amount)))

  fun formatNumberAscii(amount: Long): String = decimalFormat.format(abs(amount))

  fun formatToman(amount: Long, showUnit: Boolean = true): String {
    val sign = if (amount < 0) "\u200E−" else ""
    val formatted = "$sign${formatNumber(amount)}"
    return if (showUnit) "$formatted ت" else formatted
  }

  fun formatSignedToman(amount: Long, isIncome: Boolean, showUnit: Boolean = false): String {
    val prefix = if (isIncome) "\u200E+" else "\u200E−"
    val unit = if (showUnit) " ت" else ""
    return "$prefix${formatNumber(amount)}$unit"
  }

  fun formatCompactToman(amount: Long): String {
    val absAmount = abs(amount)
    val sign = if (amount < 0) "\u200E−" else ""
    return when {
      absAmount >= 1_000_000L -> {
        val millions = absAmount / 1_000_000.0
        val text = if (absAmount % 1_000_000L == 0L) {
          "${absAmount / 1_000_000L}"
        } else {
          String.format(Locale.US, "%.1f", millions)
        }
        "$sign${toPersianDigits(text)} م"
      }
      absAmount >= 1_000L -> {
        val thousands = absAmount / 1_000L
        "$sign${toPersianDigits(thousands.toString())} ه"
      }
      else -> "$sign${toPersianDigits(absAmount.toString())}"
    }
  }

  fun formatPercent(value: Float): String = "${toPersianDigits(value.coerceIn(0f, 999f).toInt().toString())}٪"
}
