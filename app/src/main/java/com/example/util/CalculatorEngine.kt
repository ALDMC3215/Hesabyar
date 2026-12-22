package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

data class CalculatorResult(
  val value: Double?,
  val displayText: String,
  val isError: Boolean = false,
  val asciiDisplayText: String = "0"
)

/**
 * Safe recursive-descent arithmetic parser supporting +, -, ×, ÷, decimals,
 * and strict digit normalization for RTL/LTR Persian calculator UX.
 */
object CalculatorEngine {
  private val operators = setOf('+', '-', '×', '÷', '*', '/')
  private val numberFmt = DecimalFormat("#,###.##", DecimalFormatSymbols(Locale.US))

  fun isOperator(ch: Char): Boolean = ch in operators

  fun normalizeOperators(expr: String): String = expr
    .replace('×', '*')
    .replace('÷', '/')
    .replace('−', '-')
    .replace(",", "")
    .replace(" ", "")

  fun appendToken(currentRaw: String, tokenRaw: String): String {
    val current = CurrencyUtils.normalizeDigits(currentRaw)
    val token = CurrencyUtils.normalizeDigits(tokenRaw)
    if (token.isEmpty()) return current
    val ch = token[0]
    if (token.length == 1 && isOperator(ch)) {
      if (current.isEmpty()) {
        return if (ch == '-') "-" else ""
      }
      val last = current.last()
      return if (isOperator(last)) {
        current.dropLast(1) + token
      } else {
        current + token
      }
    }
    if (token == ".") {
      val lastSegment = current.takeLastWhile { !isOperator(it) }
      if (lastSegment.contains('.')) return current
      return if (lastSegment.isEmpty()) current + "0." else current + "."
    }
    // Numeric token (including multi-zero presets like 00, 000)
    if (current == "0" && token != ".") {
      val trimmed = token.trimStart('0')
      return trimmed.ifEmpty { "0" }
    }
    return current + token
  }

  fun backspace(current: String): String = if (current.isNotEmpty()) current.dropLast(1) else ""

  fun formatDisplayExpression(exprRaw: String): String {
    val expr = CurrencyUtils.normalizeDigits(exprRaw)
    if (expr.isEmpty()) return CurrencyUtils.toPersianDigits("0")
    val sb = StringBuilder()
    var numBuffer = StringBuilder()

    fun flushNumber() {
      if (numBuffer.isNotEmpty()) {
        val raw = numBuffer.toString()
        val parts = raw.split('.')
        val intPart = parts[0].toLongOrNull()
        if (intPart != null) {
          sb.append(CurrencyUtils.formatNumber(intPart))
        } else {
          sb.append(CurrencyUtils.toPersianDigits(parts[0]))
        }
        if (parts.size > 1) {
          sb.append('.').append(CurrencyUtils.toPersianDigits(parts[1]))
        } else if (raw.endsWith('.')) {
          sb.append('.')
        }
        numBuffer = StringBuilder()
      }
    }

    for (ch in expr) {
      if (ch.isDigit() || ch == '.') {
        numBuffer.append(ch)
      } else {
        flushNumber()
        val prettyOp = when (ch) {
          '*' -> '×'
          '/' -> '÷'
          else -> ch
        }
        sb.append(' ').append(prettyOp).append(' ')
      }
    }
    flushNumber()
    return sb.toString().trim()
  }

  fun hasOperator(expr: String): Boolean {
    val clean = normalizeOperators(CurrencyUtils.normalizeDigits(expr))
    if (clean.isEmpty()) return false
    val body = if (clean.startsWith('-')) clean.drop(1) else clean
    return body.any { it == '+' || it == '-' || it == '*' || it == '/' }
  }

  fun evaluate(expr: String): CalculatorResult {
    var clean = normalizeOperators(CurrencyUtils.normalizeDigits(expr))
    if (clean.isEmpty()) return CalculatorResult(0.0, "۰", asciiDisplayText = "0")
    // Strip trailing operator for smooth live preview
    while (clean.isNotEmpty() && isOperator(clean.last())) {
      clean = clean.dropLast(1)
    }
    if (clean.isEmpty()) return CalculatorResult(0.0, "۰", asciiDisplayText = "0")

    return try {
      val parser = ExprParser(clean)
      val value = parser.parseExpression()
      if (!value.isFinite() || value.isNaN()) {
        CalculatorResult(null, "خطا", isError = true, asciiDisplayText = "")
      } else {
        val isInt = abs(value - value.roundToLong()) < 1e-6
        val asciiFormatted = if (isInt) {
          val asLong = value.roundToLong()
          (if (asLong < 0) "-" else "") + CurrencyUtils.formatNumberAscii(asLong)
        } else {
          numberFmt.format(value)
        }
        val persianFormatted = CurrencyUtils.toPersianDigits(asciiFormatted)
        val rawAscii = asciiFormatted.replace(",", "")
        CalculatorResult(value, persianFormatted, asciiDisplayText = rawAscii)
      }
    } catch (_: Exception) {
      CalculatorResult(null, "خطا", isError = true, asciiDisplayText = "")
    }
  }

  fun evaluateToPositiveToman(expr: String): Long? {
    val res = evaluate(expr)
    val value = res.value ?: return null
    if (res.isError) return null
    val rounded = value.roundToLong()
    return if (rounded > 0L) rounded else null
  }

  private class ExprParser(private val input: String) {
    private var pos = 0

    private fun peek(): Char? = if (pos < input.length) input[pos] else null

    fun parseExpression(): Double {
      var result = parseTerm()
      while (pos < input.length) {
        val op = peek()
        if (op == '+' || op == '-') {
          pos++
          val right = parseTerm()
          result = if (op == '+') result + right else result - right
        } else {
          break
        }
      }
      return result
    }

    private fun parseTerm(): Double {
      var result = parseFactor()
      while (pos < input.length) {
        val op = peek()
        if (op == '*' || op == '/') {
          pos++
          val right = parseFactor()
          if (op == '/') {
            if (right == 0.0) throw ArithmeticException("Divide by zero")
            result /= right
          } else {
            result *= right
          }
        } else {
          break
        }
      }
      return result
    }

    private fun parseFactor(): Double {
      val ch = peek() ?: return 0.0
      if (ch == '+') {
        pos++
        return parseFactor()
      }
      if (ch == '-') {
        pos++
        return -parseFactor()
      }
      val start = pos
      while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) {
        pos++
      }
      if (start == pos) return 0.0
      return input.substring(start, pos).toDouble()
    }
  }
}
