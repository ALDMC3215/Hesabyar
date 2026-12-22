package com.example.util

import com.example.model.ExpenseCategory
import com.example.model.TransactionItem
import com.example.model.TransactionType
import org.json.JSONArray
import org.json.JSONObject

object BackupExporter {
  private const val UTF8_BOM = "\uFEFF"

  fun toCsvWithBom(items: List<TransactionItem>): String {
    val sb = StringBuilder(UTF8_BOM)
    sb.appendLine("شناسه,تاریخ شمسی,ساعت,نوع,عنوان,دسته‌بندی,مبلغ (ت),منبع,یادداشت")
    for (item in items) {
      sb.append(item.id).append(',')
      sb.append(csvEscape(item.dateKey)).append(',')
      sb.append(csvEscape(item.timeText)).append(',')
      sb.append(csvEscape(item.type.labelEn)).append(',')
      sb.append(csvEscape(item.title)).append(',')
      sb.append(csvEscape(item.category.labelEn)).append(',')
      sb.append(if (item.type == TransactionType.EXPENSE) -item.amountToman else item.amountToman).append(',')
      sb.append(csvEscape(if (item.source == "sms") "پیامک بانکی" else "دستی")).append(',')
      sb.append(csvEscape(item.note))
      sb.appendLine()
    }
    return sb.toString()
  }

  /**
   * Generates a structured Markdown monthly spending report in Persian (Toman / ت)
   * ideal for Google Drive upload and sharing with Gemini or Dots.
   */
  fun toAiMonthlyReportMarkdown(
    items: List<TransactionItem>,
    year: Int,
    month: Int,
    budgetToman: Long
  ): String {
    val monthItems = items.filter { it.jalaliYear == year && it.jalaliMonth == month }
    val income = monthItems.filter { it.type == TransactionType.INCOME }.sumOf { it.amountToman }
    val expense = monthItems.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountToman }
    val net = income - expense
    val monthLabel = JalaliCalendar.formatMonthHeaderFa(year, month)

    val byCategory = monthItems
      .filter { it.type == TransactionType.EXPENSE }
      .groupBy { it.category }
      .mapValues { (_, list) -> list.sumOf { it.amountToman } }
      .toList()
      .sortedByDescending { it.second }

    val sb = StringBuilder()
    sb.appendLine("# گزارش ماهانه حسابیار — $monthLabel")
    sb.appendLine("واحد پول: **تومان (ت)** — تمامی مبالغ ریالی به تومان تبدیل شده‌اند.")
    sb.appendLine()
    sb.appendLine("## خلاصه ماه")
    sb.appendLine("- **مجموع واریز:** ${CurrencyUtils.formatToman(income)}")
    sb.appendLine("- **مجموع برداشت:** ${CurrencyUtils.formatToman(expense)}")
    sb.appendLine("- **تراز خالص:** ${CurrencyUtils.formatToman(net)}")
    sb.appendLine("- **بودجه ماهانه:** ${CurrencyUtils.formatToman(budgetToman)}")
    val pct = if (budgetToman > 0) (expense * 100 / budgetToman) else 0
    sb.appendLine("- **درصد مصرف بودجه:** ${CurrencyUtils.toPersianDigits(pct.toString())}٪")
    sb.appendLine()
    sb.appendLine("## هزینه‌ها بر اساس دسته‌بندی")
    if (byCategory.isEmpty()) {
      sb.appendLine("- هزینه‌ای در این ماه ثبت نشده است.")
    } else {
      byCategory.forEach { (cat, sum) ->
        sb.appendLine("- **${cat.labelEn}:** ${CurrencyUtils.formatToman(sum)}")
      }
    }
    sb.appendLine()
    sb.appendLine("## تراکنش‌ها (${CurrencyUtils.toPersianDigits(monthItems.size.toString())})")
    monthItems.forEach { txn ->
      val date = JalaliCalendar.formatDayShortFa(txn.jalaliYear, txn.jalaliMonth, txn.jalaliDay)
      val sign = if (txn.type == TransactionType.INCOME) "+" else "-"
      sb.appendLine("- $date | ${txn.title} (${txn.category.labelEn}) | $sign${CurrencyUtils.formatToman(txn.amountToman)}")
    }
    sb.appendLine()
    sb.appendLine("---")
    sb.appendLine("پیشنهاد دستور برای Gemini / Dots: «مخارج $monthLabel من را تحلیل کن، هزینه‌های غیرمعمول را مشخص کن و ۳ پیشنهاد واقعی برای مدیریت بهتر بودجه به تومان ارائه بده.»")
    return sb.toString()
  }

  private fun csvEscape(value: String): String {
    val safe = value.replace("\"", "\"\"").replace("\n", " ")
    return "\"$safe\""
  }

  fun toJson(items: List<TransactionItem>, monthlyBudgetToman: Long): String {
    val root = JSONObject()
    root.put("app", "hesabyar")
    root.put("currency", "Toman (ت)")
    root.put("version", 1)
    root.put("exportedAt", System.currentTimeMillis())
    root.put("monthlyBudgetToman", monthlyBudgetToman)

    val array = JSONArray()
    for (item in items) {
      val obj = JSONObject()
      obj.put("title", item.title)
      obj.put("amountToman", item.amountToman)
      obj.put("type", item.type.name)
      obj.put("category", item.category.id)
      obj.put("jalaliYear", item.jalaliYear)
      obj.put("jalaliMonth", item.jalaliMonth)
      obj.put("jalaliDay", item.jalaliDay)
      obj.put("timeText", item.timeText)
      obj.put("note", item.note)
      obj.put("source", item.source)
      obj.put("createdAtMillis", item.createdAtMillis)
      array.put(obj)
    }
    root.put("transactions", array)
    return root.toString(2)
  }

  data class ImportResult(
    val transactions: List<TransactionItem>,
    val monthlyBudgetToman: Long?
  )

  fun fromJson(rawJson: String): ImportResult {
    val clean = rawJson.removePrefix(UTF8_BOM).trim()
    val root = JSONObject(clean)
    val budget = if (root.has("monthlyBudgetToman")) {
      root.optLong("monthlyBudgetToman", 0L).takeIf { it > 0L }
    } else null

    val array = root.optJSONArray("transactions") ?: JSONArray()
    val items = mutableListOf<TransactionItem>()
    for (i in 0 until array.length()) {
      val obj = array.optJSONObject(i) ?: continue
      val amount = obj.optLong("amountToman", 0L)
      if (amount <= 0L) continue
      val typeStr = obj.optString("type", TransactionType.EXPENSE.name)
      val type = runCatching { TransactionType.valueOf(typeStr) }.getOrDefault(TransactionType.EXPENSE)
      val category = ExpenseCategory.fromId(obj.optString("category", "misc"))
      val today = JalaliCalendar.today()
      val jy = obj.optInt("jalaliYear", today.year)
      val jm = obj.optInt("jalaliMonth", today.month).coerceIn(1, 12)
      val jd = obj.optInt("jalaliDay", today.day).coerceIn(1, JalaliCalendar.daysInMonth(jy, jm))
      items.add(
        TransactionItem(
          title = obj.optString("title", category.labelEn).ifBlank { category.labelEn },
          amountToman = amount,
          type = type,
          category = category,
          jalaliYear = jy,
          jalaliMonth = jm,
          jalaliDay = jd,
          timeText = obj.optString("timeText", ""),
          note = obj.optString("note", ""),
          source = obj.optString("source", "backup"),
          createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis())
        )
      )
    }
    return ImportResult(items, budget)
  }
}
