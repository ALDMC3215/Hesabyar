package com.example.util

import java.util.Calendar
import java.util.GregorianCalendar

data class GregorianDate(
  val year: Int,
  val month: Int,
  val day: Int
) {
  fun formatShortEn(): String = "${JalaliCalendar.gregorianMonthShort(month)} $day"
  fun formatFullEn(): String = "${JalaliCalendar.gregorianMonthShort(month)} $day, $year"
}

data class JalaliDate(
  val year: Int,
  val month: Int,
  val day: Int
) {
  val monthKey: String get() = "%04d-%02d".format(year, month)
  val dateKey: String get() = "%04d/%02d/%02d".format(year, month, day)

  fun toGregorian(): GregorianDate = JalaliCalendar.jalaliToGregorian(year, month, day)

  fun formatMonthYearFa(): String = "${JalaliCalendar.monthNameFa(month)} ${CurrencyUtils.toPersianDigits(year.toString())}"

  fun formatDayFullFa(): String = JalaliCalendar.formatDayFullFa(year, month, day)

  fun formatDayShortFa(): String = JalaliCalendar.formatDayShortFa(year, month, day)

  fun formatMonthYearEn(): String {
    val g = JalaliCalendar.jalaliToGregorian(year, month, 15.coerceAtMost(JalaliCalendar.daysInMonth(year, month)))
    return "${JalaliCalendar.gregorianMonthFull(g.month)} ${g.year}"
  }

  fun formatMonthYearShamsiEn(): String = "${JalaliCalendar.monthNameEn(month)} $year SH"

  fun formatShortEn(): String = toGregorian().formatShortEn()

  fun formatFullEn(): String = toGregorian().formatFullEn()

  fun formatShamsiTag(): String = CurrencyUtils.toPersianDigits("%04d/%02d/%02d".format(year, month, day))
}

/**
 * Pure Kotlin Gregorian <-> Jalali (Shamsi) converter with full Persian Shamsi display helpers.
 */
object JalaliCalendar {
  private val shamsiMonthsFa = listOf(
    "فروردین", "اردیبهشت", "خرداد",
    "تیر", "مرداد", "شهریور",
    "مهر", "آبان", "آذر",
    "دی", "بهمن", "اسفند"
  )

  private val shamsiMonthsEn = listOf(
    "Farvardin", "Ordibehesht", "Khordad",
    "Tir", "Mordad", "Shahrivar",
    "Mehr", "Aban", "Azar",
    "Dey", "Bahman", "Esfand"
  )

  private val gregMonthsFull = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
  )

  private val gregMonthsShort = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
  )

  val weekDaysShortFa = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")

  fun monthNameFa(month: Int): String = shamsiMonthsFa.getOrElse(month - 1) { "ماه" }
  fun monthNameEn(month: Int): String = shamsiMonthsEn.getOrElse(month - 1) { "Month" }
  fun gregorianMonthFull(month: Int): String = gregMonthsFull.getOrElse(month - 1) { "Month" }
  fun gregorianMonthShort(month: Int): String = gregMonthsShort.getOrElse(month - 1) { "Mon" }

  fun isLeapJalaliYear(jy: Int): Boolean {
    val breaks = intArrayOf(
      -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181,
      1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
    )
    val bl = breaks.size
    var jp = breaks[0]
    var jm: Int
    var jump = 0
    for (i in 1 until bl) {
      jm = breaks[i]
      jump = jm - jp
      if (jy < jm) break
      jp = jm
    }
    var n = jy - jp
    if (jump - n < 6) n = n - jump + ((jump + 4) / 33) * 33
    var leap = (((n + 1) % 33) - 1) % 4
    if (leap == -1) leap = 4
    return leap == 0
  }

  fun daysInMonth(year: Int, month: Int): Int = when {
    month in 1..6 -> 31
    month in 7..11 -> 30
    isLeapJalaliYear(year) -> 30
    else -> 29
  }

  fun today(): JalaliDate {
    val cal = Calendar.getInstance()
    return gregorianToJalali(
      cal.get(Calendar.YEAR),
      cal.get(Calendar.MONTH) + 1,
      cal.get(Calendar.DAY_OF_MONTH)
    )
  }

  fun currentTimeFormatted(): String {
    val cal = Calendar.getInstance()
    return "%02d:%02d".format(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
  }

  fun previousMonth(year: Int, month: Int): Pair<Int, Int> =
    if (month <= 1) (year - 1) to 12 else year to (month - 1)

  fun nextMonth(year: Int, month: Int): Pair<Int, Int> =
    if (month >= 12) (year + 1) to 1 else year to (month + 1)

  /**
   * Returns the Persian weekday index (0 = شنبه / ش .. 6 = جمعه / ج) for the 1st day of the given Jalali month.
   */
  fun firstDayOfWeekIndex(year: Int, month: Int): Int {
    val g = jalaliToGregorian(year, month, 1)
    val cal = GregorianCalendar(g.year, g.month - 1, g.day)
    return cal.get(Calendar.DAY_OF_WEEK) % 7
  }

  /**
   * Builds a 7-column RTL-ready Jalali month matrix padded with leading and trailing nulls.
   */
  fun buildMonthGrid(year: Int, month: Int): List<List<Int?>> {
    val leading = firstDayOfWeekIndex(year, month)
    val totalDays = daysInMonth(year, month)
    val cells = buildList<Int?> {
      repeat(leading) { add(null) }
      for (d in 1..totalDays) add(d)
      val remainder = size % 7
      if (remainder != 0) repeat(7 - remainder) { add(null) }
    }
    return cells.chunked(7)
  }

  fun isAfter(a: JalaliDate, b: JalaliDate): Boolean =
    a.year > b.year ||
      (a.year == b.year && a.month > b.month) ||
      (a.year == b.year && a.month == b.month && a.day > b.day)

  fun formatMonthHeaderFa(year: Int, month: Int): String =
    "${monthNameFa(month)} ${CurrencyUtils.toPersianDigits(year.toString())}"

  fun formatDayFullFa(year: Int, month: Int, day: Int): String =
    "${CurrencyUtils.toPersianDigits(day.toString())} ${monthNameFa(month)} ${CurrencyUtils.toPersianDigits(year.toString())}"

  fun formatDayShortFa(year: Int, month: Int, day: Int): String =
    "${CurrencyUtils.toPersianDigits(day.toString())} ${monthNameFa(month)}"

  fun formatMonthHeaderEn(year: Int, month: Int): String {
    val g = jalaliToGregorian(year, month, 15.coerceAtMost(daysInMonth(year, month)))
    return "${gregorianMonthFull(g.month)} ${g.year}"
  }

  fun formatMonthShortEn(year: Int, month: Int): String {
    val g = jalaliToGregorian(year, month, 15.coerceAtMost(daysInMonth(year, month)))
    return "${gregorianMonthShort(g.month)} ${g.year}"
  }

  fun formatDayFullEn(year: Int, month: Int, day: Int): String =
    jalaliToGregorian(year, month, day).formatFullEn()

  fun formatDayShortEn(year: Int, month: Int, day: Int): String =
    jalaliToGregorian(year, month, day).formatShortEn()

  fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
    val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
    val gy2 = if (gm > 2) gy + 1 else gy
    var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
    var jy = -1595 + (33 * (days / 12053))
    days %= 12053
    jy += 4 * (days / 1461)
    days %= 1461
    if (days > 365) {
      jy += (days - 1) / 365
      days = (days - 1) % 365
    }
    val jm: Int
    val jd: Int
    if (days < 186) {
      jm = 1 + (days / 31)
      jd = 1 + (days % 31)
    } else {
      jm = 7 + ((days - 186) / 30)
      jd = 1 + ((days - 186) % 30)
    }
    return JalaliDate(jy, jm, jd)
  }

  fun jalaliToGregorian(jyInput: Int, jm: Int, jd: Int): GregorianDate {
    val jy = jyInput + 1595
    var days = -355668 + (365 * jy) + ((jy / 33) * 8) + (((jy % 33) + 3) / 4) + jd +
      if (jm < 7) (jm - 1) * 31 else ((jm - 7) * 30) + 186
    var gy = 400 * (days / 146097)
    days %= 146097
    if (days > 36524) {
      gy += 100 * (--days / 36524)
      days %= 36524
      if (days >= 365) days++
    }
    gy += 4 * (days / 1461)
    days %= 1461
    if (days > 365) {
      gy += (days - 1) / 365
      days = (days - 1) % 365
    }
    var gd = days + 1
    val salA = intArrayOf(
      0, 31, if ((gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0)) 29 else 28,
      31, 30, 31, 30, 31, 31, 30, 31, 30, 31
    )
    var gm = 0
    while (gm < 13 && gd > salA[gm]) {
      gd -= salA[gm]
      gm++
    }
    return GregorianDate(gy, gm, gd)
  }
}
