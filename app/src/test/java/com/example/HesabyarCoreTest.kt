package com.example

import com.example.model.ExpenseCategory
import com.example.model.TransactionType
import com.example.util.BackupExporter
import com.example.util.CalculatorEngine
import com.example.util.CurrencyUtils
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate
import com.example.util.SmsParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HesabyarCoreTest {
  @Test
  fun jalaliAndPersianShamsiFormattingMatch() {
    val date = JalaliCalendar.gregorianToJalali(2026, 12, 21)
    assertEquals(1405, date.year)
    assertEquals(9, date.month)
    assertEquals(30, date.day)
    val greg = date.toGregorian()
    assertEquals(2026, greg.year)
    assertEquals(12, greg.month)
    assertEquals(21, greg.day)
    assertEquals("آذر ۱۴۰۵", JalaliCalendar.formatMonthHeaderFa(1405, 9))
    assertEquals("۳۰ آذر ۱۴۰۵", date.formatDayFullFa())
  }

  @Test
  fun jalaliLeapYearsAndWeekdayGridAlignmentAreAccurate() {
    // 1403 is a Jalali leap year (Esfand has 30 days); 1404 and 1405 are common years (Esfand = 29)
    assertTrue(JalaliCalendar.isLeapJalaliYear(1403))
    assertEquals(30, JalaliCalendar.daysInMonth(1403, 12))
    assertFalse(JalaliCalendar.isLeapJalaliYear(1404))
    assertEquals(29, JalaliCalendar.daysInMonth(1404, 12))
    assertFalse(JalaliCalendar.isLeapJalaliYear(1405))
    assertEquals(29, JalaliCalendar.daysInMonth(1405, 12))
    assertEquals(31, JalaliCalendar.daysInMonth(1405, 1))
    assertEquals(30, JalaliCalendar.daysInMonth(1405, 7))

    // 1 Farvardin 1405 = March 21, 2026 = Saturday => index 0 ("ش")
    assertEquals(0, JalaliCalendar.firstDayOfWeekIndex(1405, 1))
    // 1 Azar 1405 = Nov 22, 2026 = Sunday => index 1 ("ی")
    assertEquals(1, JalaliCalendar.firstDayOfWeekIndex(1405, 9))

    val grid = JalaliCalendar.buildMonthGrid(1405, 9)
    assertTrue(grid.all { it.size == 7 })
    assertNull(grid.first()[0])
    assertEquals(1, grid.first()[1])
    val nonNullDays = grid.flatten().filterNotNull()
    assertEquals((1..30).toList(), nonNullDays)

    assertTrue(JalaliCalendar.isAfter(JalaliDate(1405, 9, 15), JalaliDate(1405, 9, 14)))
    assertFalse(JalaliCalendar.isAfter(JalaliDate(1405, 9, 14), JalaliDate(1405, 9, 14)))
  }

  @Test
  fun currencyFormattingUsesPersianDigitsAndCompactT() {
    assertEquals("۱,۹۰۵,۰۰۰ ت", CurrencyUtils.formatToman(1_905_000L))
    assertEquals("\u200E+۶۴۰,۰۰۰ ت", CurrencyUtils.formatSignedToman(640_000L, isIncome = true, showUnit = true))
    assertEquals("۱.۹ م", CurrencyUtils.formatCompactToman(1_905_000L))
    assertEquals("1234567890", CurrencyUtils.normalizeDigits("۱۲۳۴۵۶۷۸۹۰"))
  }

  @Test
  fun calculatorPrecedencePersianDigitsAndAsciiRoundtrip() {
    val expr = CalculatorEngine.evaluate("۲+۳×۴")
    assertEquals(14.0, expr.value!!, 0.001)
    assertEquals("14", expr.asciiDisplayText)
    assertEquals("۱۴", expr.displayText)

    val dec = CalculatorEngine.evaluate("5÷2")
    assertEquals(2.5, dec.value!!, 0.001)
    assertEquals("2.5", dec.asciiDisplayText)
    assertEquals("۲.۵", dec.displayText)

    assertEquals(150000L, CalculatorEngine.evaluateToPositiveToman("300000÷2"))
    assertTrue(CalculatorEngine.evaluate("500÷0").isError)
    assertEquals("خطا", CalculatorEngine.evaluate("500÷0").displayText)
    assertNull(CalculatorEngine.evaluateToPositiveToman("0"))
  }

  @Test
  fun smsParserStrictlyConvertsRialToTomanInPersian() {
    val parsed = SmsParser.parseMultiple(SmsParser.sampleSmsBundle)
    assertEquals(4, parsed.size)

    assertEquals(185_000L, parsed[0].amountToman)
    assertTrue(parsed[0].wasConvertedFromRial)
    assertEquals(ExpenseCategory.TRANSPORT, parsed[0].category)

    assertEquals(640_000L, parsed[1].amountToman)
    assertEquals(TransactionType.INCOME, parsed[1].type)

    assertEquals(325_000L, parsed[2].amountToman)
    assertEquals(ExpenseCategory.FOOD, parsed[2].category)

    assertEquals(970_000L, parsed[3].amountToman)
    assertEquals(ExpenseCategory.BILLS, parsed[3].category)
    assertEquals("ملی", parsed[3].detectedBank)

    // Unlabeled Iranian bank SMS must also convert to Toman
    val unlabeled = SmsParser.parseSingleStrictToman("بانک ملت\nبرداشت: 5,000,000\nمانده: 100,000,000")
    assertNotNull(unlabeled)
    assertEquals(500_000L, unlabeled!!.amountToman)
    assertTrue(unlabeled.wasConvertedFromRial)

    // OTP codes must be filtered out of bank inbox scanning
    assertTrue(!SmsParser.isLikelyBankTransaction("رمز پویا: 482910 بانک ملت"))
    assertTrue(SmsParser.isLikelyBankTransaction("بانک ملت برداشت 1,500,000 ریال مانده 12,000,000 ریال"))
  }

  @Test
  fun csvAndAiReportUsePersianAndTUnit() {
    val csv = BackupExporter.toCsvWithBom(emptyList())
    assertTrue(csv.startsWith("\uFEFF"))
    assertTrue(csv.contains("مبلغ (ت)"))
    val report = BackupExporter.toAiMonthlyReportMarkdown(emptyList(), 1405, 9, 18_000_000L)
    assertTrue(report.contains("تومان (ت)"))
    assertTrue(report.contains("Gemini"))
  }
}
