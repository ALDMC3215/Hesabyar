package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.BrandIndigoDark
import com.example.ui.theme.CategoryFoodText
import com.example.ui.theme.CategoryMiscText
import com.example.ui.theme.CategoryReceivableText
import com.example.ui.theme.CategorySubscriptionText
import com.example.ui.theme.ExpenseRoseDark
import com.example.ui.theme.IncomeEmeraldDark
import com.example.ui.theme.WarningAmberDark

enum class TransactionType(val labelEn: String) {
  EXPENSE("برداشت"),
  INCOME("واریز")
}

enum class ExpenseCategory(
  val id: String,
  val labelEn: String,
  val shortLabel: String,
  val icon: ImageVector,
  val color: Color,
  val textColor: Color,
  val tint: Color,
  val defaultType: TransactionType,
  val suggestions: List<String>
) {
  TRANSPORT(
    id = "transport",
    labelEn = "حمل‌ونقل",
    shortLabel = "رفت‌وآمد",
    icon = Icons.Rounded.DirectionsCar,
    color = Color(0xFF6D6BF7),
    textColor = BrandIndigoDark,
    tint = Color(0xFFEFEEFE),
    defaultType = TransactionType.EXPENSE,
    suggestions = listOf("اسنپ", "رفت‌وآمد", "مترو", "بنزین", "تاکسی")
  ),
  FOOD(
    id = "food",
    labelEn = "خوراک و کافه",
    shortLabel = "خوراک",
    icon = Icons.Rounded.Restaurant,
    color = Color(0xFFE85CA9),
    textColor = CategoryFoodText,
    tint = Color(0xFFFDF2F8),
    defaultType = TransactionType.EXPENSE,
    suggestions = listOf("ناهار", "قهوه", "اسنپ‌فود", "شام", "صبحانه")
  ),
  SHOPPING(
    id = "shopping",
    labelEn = "خرید روزمره",
    shortLabel = "خرید",
    icon = Icons.Rounded.ShoppingBag,
    color = Color(0xFFEA4C5E),
    textColor = ExpenseRoseDark,
    tint = Color(0xFFFEF0F1),
    defaultType = TransactionType.EXPENSE,
    suggestions = listOf("سوپرمارکت", "لوازم منزل", "پوشاک", "میوه و سبزی", "خرید اینترنتی")
  ),
  SUBSCRIPTION(
    id = "subscription",
    labelEn = "اینترنت و اشتراک",
    shortLabel = "اشتراک",
    icon = Icons.Rounded.Wifi,
    color = Color(0xFF3B82F6),
    textColor = CategorySubscriptionText,
    tint = Color(0xFFEFF6FF),
    defaultType = TransactionType.EXPENSE,
    suggestions = listOf("بسته اینترنت", "شارژ موبایل", "اشتراک موسیقی", "فضای ابری")
  ),
  HEALTH(
    id = "health",
    labelEn = "سلامت",
    shortLabel = "سلامت",
    icon = Icons.Rounded.MedicalServices,
    color = Color(0xFF0D9F8B),
    textColor = IncomeEmeraldDark,
    tint = Color(0xFFE8F7F4),
    defaultType = TransactionType.EXPENSE,
    suggestions = listOf("داروخانه", "ویزیت پزشک", "آزمایشگاه", "باشگاه")
  ),
  BILLS(
    id = "bills",
    labelEn = "قبوض",
    shortLabel = "قبض",
    icon = Icons.Rounded.ReceiptLong,
    color = Color(0xFFF28B20),
    textColor = WarningAmberDark,
    tint = Color(0xFFFFF4E8),
    defaultType = TransactionType.EXPENSE,
    suggestions = listOf("قبض برق", "قبض آب", "قبض گاز", "شارژ ساختمان", "قبض تلفن")
  ),
  INCOME(
    id = "income",
    labelEn = "حقوق و درآمد",
    shortLabel = "درآمد",
    icon = Icons.Rounded.AccountBalanceWallet,
    color = Color(0xFF0D9F8B),
    textColor = IncomeEmeraldDark,
    tint = Color(0xFFE8F7F4),
    defaultType = TransactionType.INCOME,
    suggestions = listOf("حقوق ماهانه", "پروژه آزاد", "پاداش", "سود سپرده")
  ),
  RECEIVABLE(
    id = "receivable",
    labelEn = "طلب و دنگ",
    shortLabel = "طلب",
    icon = Icons.Rounded.Handshake,
    color = Color(0xFFF59E0B),
    textColor = CategoryReceivableText,
    tint = Color(0xFFFFFBEB),
    defaultType = TransactionType.INCOME,
    suggestions = listOf("تسویه دنگ", "بازگشت قرض", "بازپرداخت", "واریز دوست")
  ),
  MISC(
    id = "misc",
    labelEn = "متفرقه",
    shortLabel = "متفرقه",
    icon = Icons.Rounded.Category,
    color = Color(0xFF6B7280),
    textColor = CategoryMiscText,
    tint = Color(0xFFF0F1F4),
    defaultType = TransactionType.EXPENSE,
    suggestions = listOf("هدیه", "تعمیرات", "کارمزد بانکی", "سایر")
  );

  companion object {
    fun fromId(id: String): ExpenseCategory = entries.firstOrNull { it.id == id } ?: MISC
  }
}

@Immutable
data class TransactionItem(
  val id: Long = 0L,
  val title: String,
  val amountToman: Long,
  val type: TransactionType,
  val category: ExpenseCategory,
  val jalaliYear: Int,
  val jalaliMonth: Int,
  val jalaliDay: Int,
  val timeText: String = "",
  val note: String = "",
  val source: String = "manual",
  val createdAtMillis: Long = System.currentTimeMillis()
) {
  val monthKey: String get() = "%04d-%02d".format(jalaliYear, jalaliMonth)
  val dateKey: String get() = "%04d/%02d/%02d".format(jalaliYear, jalaliMonth, jalaliDay)
}

@Immutable
data class ParsedSmsItem(
  val localId: String,
  val rawSms: String,
  val type: TransactionType,
  val amountToman: Long,
  val originalAmount: Long,
  val wasConvertedFromRial: Boolean,
  val detectedBank: String,
  val maskedCard: String,
  val balanceAfterToman: Long?,
  val jalaliYear: Int,
  val jalaliMonth: Int,
  val jalaliDay: Int,
  val timeText: String,
  val title: String,
  val category: ExpenseCategory
)

enum class AppTab(val route: String, val labelEn: String) {
  DASHBOARD("dashboard", "خانه"),
  TRANSACTIONS("transactions", "تراکنش‌ها"),
  SMS_IMPORT("sms_import", "پیامک"),
  SETTINGS("settings", "تنظیمات")
}

enum class TypeFilter(val labelEn: String) {
  ALL("همه"),
  INCOME("واریز"),
  EXPENSE("برداشت")
}

enum class DashboardRange(val labelEn: String) {
  WEEK("۷ روز"),
  MONTH("۱ ماه"),
  QUARTER("۳ ماه"),
  ALL("همه")
}

enum class LedgerViewMode {
  LIST,
  TABLE
}

@Immutable
data class CategoryBreakdownItem(
  val category: ExpenseCategory,
  val amountToman: Long,
  val percentage: Float,
  val count: Int
)

@Immutable
data class DailySpendPoint(
  val day: Int,
  val label: String,
  val expenseToman: Long,
  val incomeToman: Long
)

@Immutable
data class DayPaceStatus(
  val day: Int,
  val label: String,
  val spendToman: Long,
  val state: PaceState
)

enum class PaceState {
  UNDER_BUDGET,
  NO_SPEND,
  NEAR_LIMIT,
  OVER_BUDGET
}

@Immutable
data class CategoryHealthSignal(
  val category: ExpenseCategory,
  val spentToman: Long,
  val targetToman: Long,
  val statusColor: Color,
  val inRange: Boolean
)
