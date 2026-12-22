package com.example.util

import com.example.model.ExpenseCategory
import com.example.model.ParsedSmsItem
import com.example.model.TransactionType
import java.util.UUID

/**
 * Pure client-side bank SMS parser enforcing STRICT Toman-only output.
 * Any Rial amount (explicit or inferred Iranian bank SMS) is automatically converted to Toman (÷ 10).
 */
object SmsParser {
  private val incomeKeywords = listOf(
    "واریز", "بستانکار", "دریافت", "سود سپرده", "حقوق", "برگشت", "انتقال به",
    "deposit", "deposited", "credited", "credit", "received", "salary", "refund", "transfer in"
  )
  private val expenseKeywords = listOf(
    "برداشت", "خرید", "پرداخت", "بدهکار", "کارت به کارت", "قبض", "شارژ", "انتقال از",
    "withdraw", "withdrawal", "debit", "debited", "purchase", "payment", "paid", "spent", "bill", "charge"
  )
  private val otpBlacklist = listOf("رمز پویا", "رمز یکبار", "کد تایید", "otp", "verification code", "one-time password")

  private val bankMap = listOf(
    "بلو" to "بلوبانک", "blubank" to "بلوبانک", "blu bank" to "بلوبانک",
    "ملّت" to "ملت", "ملت" to "ملت", "mellat" to "ملت",
    "ملی" to "ملی", "ملّی" to "ملی", "melli" to "ملی",
    "سامان" to "سامان", "saman" to "سامان",
    "پاسارگاد" to "پاسارگاد", "pasargad" to "پاسارگاد",
    "تجارت" to "تجارت", "tejarat" to "تجارت",
    "صادرات" to "صادرات", "saderat" to "صادرات",
    "سپه" to "سپه", "sepah" to "سپه",
    "پارسیان" to "پارسیان", "parsian" to "پارسیان",
    "آینده" to "آینده", "ayandeh" to "آینده",
    "رسالت" to "رسالت", "resalat" to "رسالت",
    "کشاورزی" to "کشاورزی", "رفاه" to "رفاه", "شهر" to "شهر",
    "مسکن" to "مسکن", "اقتصاد نوین" to "اقتصاد نوین"
  )

  private val amountPattern = Regex("""(?:مبلغ|amount|amt)\s*[:：]?\s*([0-9][0-9,\.]{2,})(?:\s*(ریال|تومان|ريال|rial|irr|toman|t))?""", RegexOption.IGNORE_CASE)
  private val labeledFlowPattern = Regex("""(برداشت|واریز|خرید|پرداخت|withdraw|withdrawal|deposit|purchase|payment|debit|credit)\s*[:：\-]?\s*([0-9][0-9,\.]{2,})(?:\s*(ریال|تومان|ريال|rial|irr|toman|t))?""", RegexOption.IGNORE_CASE)
  private val balancePattern = Regex("""(?:مانده|موجودی|balance|bal)\s*[:：]?\s*([0-9][0-9,\.]{2,})(?:\s*(ریال|تومان|ريال|rial|irr|toman|t))?""", RegexOption.IGNORE_CASE)
  private val currencyNumberPattern = Regex("""([0-9][0-9,\.]{2,})\s*(ریال|تومان|ريال|rial|irr|toman)""", RegexOption.IGNORE_CASE)
  private val datePattern = Regex("""(1[34][0-9]{2}|[0-9]{2})/([0-1]?[0-9])/([0-3]?[0-9])""")
  private val dashDatePattern = Regex("""(1[34][0-9]{2})-([0-1]?[0-9])-([0-3]?[0-9])""")
  private val timePattern = Regex("""([0-2]?[0-9]):([0-5][0-9])""")
  private val cardPattern = Regex("""(?:\*{2,}[0-9]{0,4}|[0-9]{4}[-–\*]{2,}[0-9\*]{2,})""")

  val sampleSmsBundle: String = """
بانک ملت
برداشت: 1,850,000 ریال
کارت: ****-4821
خرید اینترنتی اسنپ
1405/09/30 09:15
مانده: 142,500,000 ریال

بانک سامان
مبلغ 6,400,000 ریال به حساب **** واریز شد
تسویه دنگ سفر
1405/09/29 18:40
مانده: 144,350,000 ریال

بلوبانک
پرداخت 3,250,000 ریال
کافه لمیز ولیعصر
1405/09/28 16:22
مانده: 137,950,000 ریال

بانک ملی
برداشت مبلغ 9,700,000 ریال
پرداخت قبض برق و اینترنت
1405/09/27 11:05
مانده: 141,200,000 ریال
""".trimIndent()

  fun isLikelyBankTransaction(body: String, sender: String = ""): Boolean {
    val lower = CurrencyUtils.normalizeDigits(body).lowercase()
    if (otpBlacklist.any { lower.contains(it) }) return false
    val hasFlowKeyword = incomeKeywords.any { lower.contains(it) } || expenseKeywords.any { lower.contains(it) }
    val hasBankHint = bankMap.any { lower.contains(it.first) || sender.lowercase().contains(it.first) } ||
      lower.contains("بانک") || lower.contains("bank") || lower.contains("مانده") || lower.contains("balance") ||
      lower.contains("ریال") || lower.contains("تومان") || lower.contains("rial") || lower.contains("toman")
    return hasFlowKeyword && hasBankHint
  }

  /**
   * Parses multiple SMS messages and ALWAYS converts Rial amounts to Toman.
   */
  fun parseMultiple(rawInput: String): List<ParsedSmsItem> {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty()) return emptyList()
    return splitIntoMessages(trimmed).mapNotNull { parseSingleStrictToman(it) }
  }

  private fun splitIntoMessages(input: String): List<String> {
    val byBlankLines = input.split(Regex("""\n\s*\n+""")).map { it.trim() }.filter { it.isNotEmpty() }
    if (byBlankLines.size > 1) return byBlankLines
    val bySep = input.split(Regex("""\n-{3,}\n""")).map { it.trim() }.filter { it.isNotEmpty() }
    return if (bySep.size > 1) bySep else listOf(input)
  }

  fun parseSingleStrictToman(raw: String): ParsedSmsItem? {
    val normalized = CurrencyUtils.normalizeDigits(raw)
    val lower = normalized.lowercase()

    val hasIncome = incomeKeywords.any { lower.contains(it) }
    val hasExpense = expenseKeywords.any { lower.contains(it) }
    val type = when {
      hasIncome && !hasExpense -> TransactionType.INCOME
      hasExpense && !hasIncome -> TransactionType.EXPENSE
      lower.contains("واریز شد") || lower.contains("deposited") || lower.contains("credited") -> TransactionType.INCOME
      else -> TransactionType.EXPENSE
    }

    val balanceMatch = balancePattern.find(normalized)
    val balanceUnit = balanceMatch?.groupValues?.getOrNull(2).orEmpty().lowercase()
    val balanceRaw = balanceMatch?.groupValues?.getOrNull(1)?.replace(",", "")?.substringBefore('.')?.toLongOrNull()
    val withoutBalance = balanceMatch?.let { normalized.replace(it.value, " ") } ?: normalized

    var rawAmount: Long? = null
    var explicitUnit = ""

    val amountLabeled = amountPattern.find(withoutBalance)
    val labeled = labeledFlowPattern.find(withoutBalance)
    val currencyMatch = currencyNumberPattern.find(withoutBalance)

    when {
      amountLabeled != null -> {
        rawAmount = amountLabeled.groupValues[1].replace(",", "").substringBefore('.').toLongOrNull()
        explicitUnit = amountLabeled.groupValues.getOrNull(2).orEmpty().lowercase()
      }
      labeled != null -> {
        rawAmount = labeled.groupValues[2].replace(",", "").substringBefore('.').toLongOrNull()
        explicitUnit = labeled.groupValues.getOrNull(3).orEmpty().lowercase()
      }
      currencyMatch != null -> {
        rawAmount = currencyMatch.groupValues[1].replace(",", "").substringBefore('.').toLongOrNull()
        explicitUnit = currencyMatch.groupValues.getOrNull(2).orEmpty().lowercase()
      }
      else -> {
        rawAmount = Regex("""[0-9]{1,3}(?:,[0-9]{3})+|[0-9]{5,12}""")
          .findAll(withoutBalance)
          .mapNotNull { it.value.replace(",", "").toLongOrNull() }
          .firstOrNull { it >= 1_000L }
      }
    }

    if (rawAmount == null || rawAmount <= 0L) return null

    // STRICT Toman-only rule: ALWAYS convert Rial / IRR / unlabeled Iranian bank SMS amounts to Toman (÷ 10).
    val mentionsRial = explicitUnit.contains("ریال") || explicitUnit.contains("ريال") ||
      explicitUnit.contains("rial") || explicitUnit.contains("irr") ||
      (explicitUnit.isEmpty() && (lower.contains("ریال") || lower.contains("ريال") || lower.contains("rial") || lower.contains("irr")))
    val mentionsToman = explicitUnit.contains("تومان") || explicitUnit.contains("toman") || explicitUnit == "t"
    val looksLikeUnlabeledBankRial = !mentionsToman && !mentionsRial && rawAmount >= 100_000L && rawAmount % 10L == 0L &&
      (bankMap.any { lower.contains(it.first) } || lower.contains("مانده") || lower.contains("بانک") || lower.contains("bank"))

    val convertToToman = !mentionsToman && (mentionsRial || looksLikeUnlabeledBankRial)
    val amountToman = if (convertToToman) (rawAmount / 10L).coerceAtLeast(1L) else rawAmount

    val balanceToman = balanceRaw?.let {
      val balIsRial = !balanceUnit.contains("تومان") && !balanceUnit.contains("toman") &&
        (balanceUnit.contains("ریال") || balanceUnit.contains("rial") || balanceUnit.contains("irr") || mentionsRial || convertToToman)
      if (balIsRial) it / 10L else it
    }

    val today = JalaliCalendar.today()
    val dateMatch = datePattern.find(normalized) ?: dashDatePattern.find(normalized)
    val (jy, jm, jd) = if (dateMatch != null) {
      val rawY = dateMatch.groupValues[1].toIntOrNull() ?: today.year
      val y = if (rawY < 100) 1400 + rawY else rawY
      val m = (dateMatch.groupValues[2].toIntOrNull() ?: today.month).coerceIn(1, 12)
      val maxDay = JalaliCalendar.daysInMonth(y, m)
      val d = (dateMatch.groupValues[3].toIntOrNull() ?: today.day).coerceIn(1, maxDay)
      Triple(y, m, d)
    } else {
      Triple(today.year, today.month, today.day)
    }

    val timeText = timePattern.find(normalized)?.value ?: JalaliCalendar.currentTimeFormatted()
    val bank = bankMap.firstOrNull { lower.contains(it.first) }?.second ?: "پیامک بانکی"
    val card = cardPattern.find(normalized)?.value?.take(12) ?: "****"
    val (suggestedCategory, suggestedTitle) = suggestCategoryAndTitle(lower, type)

    return ParsedSmsItem(
      localId = UUID.randomUUID().toString(),
      rawSms = raw,
      type = type,
      amountToman = amountToman,
      originalAmount = rawAmount,
      wasConvertedFromRial = convertToToman,
      detectedBank = bank,
      maskedCard = card,
      balanceAfterToman = balanceToman,
      jalaliYear = jy,
      jalaliMonth = jm,
      jalaliDay = jd,
      timeText = timeText,
      title = suggestedTitle,
      category = suggestedCategory
    )
  }

  private fun suggestCategoryAndTitle(text: String, type: TransactionType): Pair<ExpenseCategory, String> = when {
    type == TransactionType.INCOME && (text.contains("حقوق") || text.contains("salary") || text.contains("payroll")) ->
      ExpenseCategory.INCOME to "حقوق ماهانه"
    type == TransactionType.INCOME && (text.contains("طلب") || text.contains("دنگ") || text.contains("split") || text.contains("reimb") || text.contains("settlement") || text.contains("قرض") || text.contains("تسویه")) ->
      ExpenseCategory.RECEIVABLE to "تسویه دنگ"
    type == TransactionType.INCOME ->
      ExpenseCategory.INCOME to "واریز به حساب"
    text.contains("اسنپ‌فود") || text.contains("snappfood") || text.contains("کافه") || text.contains("cafe") || text.contains("رستوران") || text.contains("coffee") || text.contains("lunch") ->
      ExpenseCategory.FOOD to if (text.contains("lamiz") || text.contains("لمیز")) "کافه لمیز" else "خوراک و کافه"
    text.contains("اسنپ") || text.contains("snapp") || text.contains("tapsi") || text.contains("تپسی") || text.contains("metro") || text.contains("fuel") ->
      ExpenseCategory.TRANSPORT to "اسنپ"
    text.contains("قبض") || text.contains("bill") || text.contains("برق") || text.contains("electric") || text.contains("water") || text.contains("gas") ->
      ExpenseCategory.BILLS to "پرداخت قبض"
    text.contains("اینترنت") || text.contains("internet") || text.contains("ایرانسل") || text.contains("همراه اول") || text.contains("subscription") ->
      ExpenseCategory.SUBSCRIPTION to "اینترنت و اشتراک"
    text.contains("دارو") || text.contains("pharmacy") || text.contains("doctor") || text.contains("health") || text.contains("gym") ->
      ExpenseCategory.HEALTH to "هزینه سلامت"
    text.contains("سوپر") || text.contains("market") || text.contains("grocery") || text.contains("shop") || text.contains("خرید") || text.contains("purchase") ->
      ExpenseCategory.SHOPPING to "خرید"
    else ->
      ExpenseCategory.MISC to ""
  }
}
