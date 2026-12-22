package com.example.data

import com.example.model.ExpenseCategory
import com.example.model.TransactionItem
import com.example.model.TransactionType
import com.example.util.JalaliCalendar

object SeedData {
  const val DEFAULT_MONTHLY_BUDGET_TOMAN = 18_000_000L

  fun createDemoTransactions(): List<TransactionItem> {
    val today = JalaliCalendar.today()
    val y = today.year
    val m = today.month
    val (py, pm) = JalaliCalendar.previousMonth(y, m)
    val baseTime = System.currentTimeMillis()
    val dayCap = JalaliCalendar.daysInMonth(y, m)

    fun clampedDay(d: Int) = d.coerceIn(1, dayCap)

    return listOf(
      TransactionItem(
        title = "حقوق ماهانه",
        amountToman = 28_500_000L,
        type = TransactionType.INCOME,
        category = ExpenseCategory.INCOME,
        jalaliYear = y,
        jalaliMonth = m,
        jalaliDay = clampedDay(1),
        timeText = "10:15",
        note = "واریز حقوق شرکت",
        source = "sms",
        createdAtMillis = baseTime - 25L * 86_400_000L
      ),
      TransactionItem(
        title = "خرید ماهانه سوپرمارکت",
        amountToman = 2_840_000L,
        type = TransactionType.EXPENSE,
        category = ExpenseCategory.SHOPPING,
        jalaliYear = y,
        jalaliMonth = m,
        jalaliDay = clampedDay(3),
        timeText = "19:40",
        note = "خواربار و میوه",
        source = "manual",
        createdAtMillis = baseTime - 22L * 86_400_000L
      ),
      TransactionItem(
        title = "بسته اینترنت فیبر نوری",
        amountToman = 685_000L,
        type = TransactionType.EXPENSE,
        category = ExpenseCategory.SUBSCRIPTION,
        jalaliYear = y,
        jalaliMonth = m,
        jalaliDay = clampedDay(5),
        timeText = "11:20",
        note = "تمدید ماهانه",
        source = "sms",
        createdAtMillis = baseTime - 20L * 86_400_000L
      ),
      TransactionItem(
        title = "اسنپ رفت و برگشت",
        amountToman = 245_000L,
        type = TransactionType.EXPENSE,
        category = ExpenseCategory.TRANSPORT,
        jalaliYear = y,
        jalaliMonth = m,
        jalaliDay = clampedDay(7),
        timeText = "08:45",
        note = "مسیر خانه تا محل کار",
        source = "manual",
        createdAtMillis = baseTime - 18L * 86_400_000L
      ),
      TransactionItem(
        title = "ناهار و کافه با همکاران",
        amountToman = 790_000L,
        type = TransactionType.EXPENSE,
        category = ExpenseCategory.FOOD,
        jalaliYear = y,
        jalaliMonth = m,
        jalaliDay = clampedDay(9),
        timeText = "13:30",
        note = "رستوران مرکز شهر",
        source = "sms",
        createdAtMillis = baseTime - 16L * 86_400_000L
      ),
      TransactionItem(
        title = "قبض برق و گاز",
        amountToman = 940_000L,
        type = TransactionType.EXPENSE,
        category = ExpenseCategory.BILLS,
        jalaliYear = y,
        jalaliMonth = m,
        jalaliDay = clampedDay(12),
        timeText = "16:10",
        note = "قبوض ماهانه",
        source = "sms",
        createdAtMillis = baseTime - 13L * 86_400_000L
      ),
      TransactionItem(
        title = "تسویه دنگ سفر",
        amountToman = 1_650_000L,
        type = TransactionType.INCOME,
        category = ExpenseCategory.RECEIVABLE,
        jalaliYear = y,
        jalaliMonth = m,
        jalaliDay = clampedDay(14),
        timeText = "20:05",
        note = "بازپرداخت دوستان",
        source = "sms",
        createdAtMillis = baseTime - 11L * 86_400_000L
      ),
      TransactionItem(
        title = "داروخانه و ویتامین",
        amountToman = 1_120_000L,
        type = TransactionType.EXPENSE,
        category = ExpenseCategory.HEALTH,
        jalaliYear = y,
        jalaliMonth = m,
        jalaliDay = clampedDay(17),
        timeText = "17:50",
        note = "",
        source = "manual",
        createdAtMillis = baseTime - 8L * 86_400_000L
      ),
      TransactionItem(
        title = "هودی و کفش زمستانی",
        amountToman = 4_250_000L,
        type = TransactionType.EXPENSE,
        category = ExpenseCategory.SHOPPING,
        jalaliYear = y,
        jalaliMonth = m,
        jalaliDay = clampedDay(20),
        timeText = "21:10",
        note = "خرید فصلی",
        source = "manual",
        createdAtMillis = baseTime - 5L * 86_400_000L
      ),
      TransactionItem(
        title = "پروژه طراحی رابط کاربری",
        amountToman = 6_200_000L,
        type = TransactionType.INCOME,
        category = ExpenseCategory.INCOME,
        jalaliYear = y,
        jalaliMonth = m,
        jalaliDay = clampedDay(22),
        timeText = "14:20",
        note = "فریلنس",
        source = "sms",
        createdAtMillis = baseTime - 4L * 86_400_000L
      ),
      TransactionItem(
        title = "شام اسنپ‌فود",
        amountToman = 560_000L,
        type = TransactionType.EXPENSE,
        category = ExpenseCategory.FOOD,
        jalaliYear = y,
        jalaliMonth = m,
        jalaliDay = clampedDay(today.day - 4),
        timeText = "20:45",
        note = "آخر هفته",
        source = "manual",
        createdAtMillis = baseTime - 4L * 86_400_000L
      ),
      TransactionItem(
        title = "بنزین و کارواش",
        amountToman = 420_000L,
        type = TransactionType.EXPENSE,
        category = ExpenseCategory.TRANSPORT,
        jalaliYear = y,
        jalaliMonth = m,
        jalaliDay = clampedDay(today.day - 2),
        timeText = "18:15",
        note = "",
        source = "manual",
        createdAtMillis = baseTime - 2L * 86_400_000L
      ),
      TransactionItem(
        title = "اشتراک موسیقی و کلود",
        amountToman = 310_000L,
        type = TransactionType.EXPENSE,
        category = ExpenseCategory.SUBSCRIPTION,
        jalaliYear = y,
        jalaliMonth = m,
        jalaliDay = clampedDay(today.day - 1),
        timeText = "09:40",
        note = "تمدید خودکار",
        source = "sms",
        createdAtMillis = baseTime - 86_400_000L
      ),
      TransactionItem(
        title = "قهوه و کیک",
        amountToman = 295_000L,
        type = TransactionType.EXPENSE,
        category = ExpenseCategory.FOOD,
        jalaliYear = y,
        jalaliMonth = m,
        jalaliDay = clampedDay(today.day),
        timeText = "16:30",
        note = "کافه لمیز",
        source = "manual",
        createdAtMillis = baseTime - 1_800_000L
      ),
      // ماه گذشته
      TransactionItem(
        title = "حقوق ماهانه",
        amountToman = 27_000_000L,
        type = TransactionType.INCOME,
        category = ExpenseCategory.INCOME,
        jalaliYear = py,
        jalaliMonth = pm,
        jalaliDay = 1,
        timeText = "10:00",
        note = "حقوق ماه قبل",
        source = "sms",
        createdAtMillis = baseTime - 55L * 86_400_000L
      ),
      TransactionItem(
        title = "خرید سوپرمارکت",
        amountToman = 4_150_000L,
        type = TransactionType.EXPENSE,
        category = ExpenseCategory.SHOPPING,
        jalaliYear = py,
        jalaliMonth = pm,
        jalaliDay = 8,
        timeText = "19:00",
        note = "",
        source = "manual",
        createdAtMillis = baseTime - 48L * 86_400_000L
      ),
      TransactionItem(
        title = "رفت‌وآمد شهری",
        amountToman = 1_380_000L,
        type = TransactionType.EXPENSE,
        category = ExpenseCategory.TRANSPORT,
        jalaliYear = py,
        jalaliMonth = pm,
        jalaliDay = 14,
        timeText = "08:30",
        note = "",
        source = "manual",
        createdAtMillis = baseTime - 42L * 86_400_000L
      ),
      TransactionItem(
        title = "رستوران و کافه",
        amountToman = 2_490_000L,
        type = TransactionType.EXPENSE,
        category = ExpenseCategory.FOOD,
        jalaliYear = py,
        jalaliMonth = pm,
        jalaliDay = 19,
        timeText = "21:00",
        note = "",
        source = "sms",
        createdAtMillis = baseTime - 37L * 86_400_000L
      ),
      TransactionItem(
        title = "قبوض و شارژ ساختمان",
        amountToman = 1_750_000L,
        type = TransactionType.EXPENSE,
        category = ExpenseCategory.BILLS,
        jalaliYear = py,
        jalaliMonth = pm,
        jalaliDay = 25,
        timeText = "12:15",
        note = "",
        source = "sms",
        createdAtMillis = baseTime - 31L * 86_400_000L
      ),
      TransactionItem(
        title = "بازگشت قرض",
        amountToman = 2_000_000L,
        type = TransactionType.INCOME,
        category = ExpenseCategory.RECEIVABLE,
        jalaliYear = py,
        jalaliMonth = pm,
        jalaliDay = 27,
        timeText = "17:45",
        note = "",
        source = "sms",
        createdAtMillis = baseTime - 29L * 86_400_000L
      )
    )
  }
}
