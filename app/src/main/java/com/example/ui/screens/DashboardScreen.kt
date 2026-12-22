package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.example.model.DashboardRange
import com.example.model.ExpenseCategory
import com.example.model.TransactionItem
import com.example.model.TransactionType
import com.example.ui.components.BentoCard
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.DailyActivityBarCard
import com.example.ui.components.DashboardSkeletonContent
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandIndigoTint
import com.example.ui.theme.ExpenseRose
import com.example.ui.theme.ExpenseRoseTint
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.IncomeEmeraldTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrackNeutral
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.rememberResponsiveMetrics
import com.example.ui.theme.tabular
import com.example.util.CurrencyUtils
import com.example.util.JalaliCalendar
import com.example.viewmodel.DashboardSummary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
  summary: DashboardSummary,
  isLoading: Boolean,
  onOpenCalendarPicker: () -> Unit,
  onSelectRange: (DashboardRange) -> Unit,
  onViewAllTransactions: () -> Unit,
  onSelectCategory: (ExpenseCategory) -> Unit,
  onEditTransaction: (TransactionItem) -> Unit,
  onOpenSmsImport: () -> Unit,
  modifier: Modifier = Modifier
) {
  val monthTitle = remember(summary.selectedYear, summary.selectedMonth) {
    JalaliCalendar.formatMonthHeaderFa(summary.selectedYear, summary.selectedMonth)
  }
  val navBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

  val animatedBudgetProgress by animateFloatAsState(
    targetValue = summary.budgetProgress.coerceIn(0f, 1f),
    animationSpec = tween(420),
    label = "budgetProgressAnim"
  )
  val budgetPct = remember(summary.budgetProgress) {
    (summary.budgetProgress * 100f).coerceIn(0f, 999f)
  }
  val budgetBarColor = when {
    budgetPct > 100f -> ExpenseRose
    budgetPct > 80f -> WarningAmber
    else -> BrandIndigo
  }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val metrics = rememberResponsiveMetrics(maxWidth)
    val hPad = metrics.screenPadding
    val cPad = metrics.cardPadding
    val cGap = metrics.cardGap

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(
        top = 8.dp,
        bottom = metrics.bottomNavClearance + navBottomInset
      ),
      verticalArrangement = Arrangement.spacedBy(cGap)
    ) {
      // Header: app title + clickable Shamsi calendar pill (never squeezes on zoomed/narrow displays)
      item(key = "header") {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = hPad, vertical = 10.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
          ) {
            Text(
              text = "حسابیار",
              style = MaterialTheme.typography.headlineMedium,
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "مدیریت ساده دخل و خرج",
              style = MaterialTheme.typography.bodySmall,
              color = TextMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }

          Surface(
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("home_calendar_picker_pill"),
            shape = RoundedCornerShape(24.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, HairlineBorder),
            onClick = onOpenCalendarPicker
          ) {
            Row(
              modifier = Modifier.padding(
                horizontal = if (metrics.isCompact) 12.dp else 16.dp,
                vertical = 10.dp
              ),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = "انتخاب تاریخ",
                tint = BrandIndigo,
                modifier = Modifier.size(18.dp)
              )
              Text(
                text = monthTitle,
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = TextPrimary,
                maxLines = 1
              )
              Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }

      if (isLoading) {
        item(key = "skeleton") {
          DashboardSkeletonContent(
            horizontalPadding = hPad,
            cardPadding = cPad,
            cardGap = cGap
          )
        }
      } else {
        // 1. Hero Balance Card — true separate LazyColumn item for butter-smooth 120Hz scrolling
        item(key = "hero_balance") {
          BentoCard(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = hPad),
            shape = RoundedCornerShape(24.dp)
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(cPad)
            ) {
              Text(
                text = "تراز خالص این ماه",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = CurrencyUtils.formatToman(summary.netBalance),
                style = MaterialTheme.typography.displaySmall.tabular(),
                fontSize = metrics.balanceFontSize,
                color = if (summary.netBalance >= 0L) TextPrimary else ExpenseRose,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )

              Spacer(modifier = Modifier.height(18.dp))

              // Responsive Income & Expense Summary Pills: stack cleanly on compact/zoomed screens
              if (metrics.isCompact) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  BalanceFlowPill(
                    label = "مجموع واریز",
                    amountText = CurrencyUtils.formatToman(summary.totalIncome),
                    icon = Icons.Rounded.ArrowDownward,
                    accent = IncomeEmerald,
                    tint = IncomeEmeraldTint,
                    amountFontSize = metrics.pillAmountFontSize,
                    isRowLayout = true,
                    onClick = onViewAllTransactions,
                    modifier = Modifier.fillMaxWidth()
                  )
                  BalanceFlowPill(
                    label = "مجموع برداشت",
                    amountText = CurrencyUtils.formatToman(summary.totalExpense),
                    icon = Icons.Rounded.ArrowUpward,
                    accent = ExpenseRose,
                    tint = ExpenseRoseTint,
                    amountFontSize = metrics.pillAmountFontSize,
                    isRowLayout = true,
                    onClick = onViewAllTransactions,
                    modifier = Modifier.fillMaxWidth()
                  )
                }
              } else {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                  BalanceFlowPill(
                    label = "مجموع واریز",
                    amountText = CurrencyUtils.formatToman(summary.totalIncome),
                    icon = Icons.Rounded.ArrowDownward,
                    accent = IncomeEmerald,
                    tint = IncomeEmeraldTint,
                    amountFontSize = metrics.pillAmountFontSize,
                    isRowLayout = false,
                    onClick = onViewAllTransactions,
                    modifier = Modifier.weight(1f)
                  )
                  BalanceFlowPill(
                    label = "مجموع برداشت",
                    amountText = CurrencyUtils.formatToman(summary.totalExpense),
                    icon = Icons.Rounded.ArrowUpward,
                    accent = ExpenseRose,
                    tint = ExpenseRoseTint,
                    amountFontSize = metrics.pillAmountFontSize,
                    isRowLayout = false,
                    onClick = onViewAllTransactions,
                    modifier = Modifier.weight(1f)
                  )
                }
              }

              Spacer(modifier = Modifier.height(18.dp))

              FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                Text(
                  text = "بودجه ماهانه (${CurrencyUtils.formatCompactToman(summary.budgetToman)} ت)",
                  style = MaterialTheme.typography.bodySmall.tabular(),
                  color = TextSecondary,
                  maxLines = 1
                )
                Text(
                  text = "${CurrencyUtils.formatPercent(budgetPct)} مصرف‌شده",
                  style = MaterialTheme.typography.labelMedium.tabular(),
                  color = budgetBarColor,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1
                )
              }
              Spacer(modifier = Modifier.height(10.dp))
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(10.dp)
                  .clip(RoundedCornerShape(999.dp))
                  .background(TrackNeutral)
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth(animatedBudgetProgress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(budgetBarColor)
                )
              }
            }
          }
        }

        // 2. Top Categories Breakdown Card
        item(key = "categories") {
          BentoCard(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = hPad),
            shape = RoundedCornerShape(24.dp)
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(cPad)
            ) {
              FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                Text(
                  text = "بیشترین هزینه‌ها",
                  style = MaterialTheme.typography.titleMedium,
                  color = TextPrimary,
                  maxLines = 1
                )
                Text(
                  text = "میانگین روزانه ${CurrencyUtils.formatCompactToman(summary.dailyAvgExpense)} ت",
                  style = MaterialTheme.typography.bodySmall.tabular(),
                  color = TextMuted,
                  maxLines = 1
                )
              }

              Spacer(modifier = Modifier.height(16.dp))

              if (summary.categoryBreakdown.isEmpty()) {
                Text(
                  text = "در این بازه هنوز هزینه‌ای ثبت نشده است.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextSecondary
                )
              } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                  summary.categoryBreakdown.take(5).forEach { catItem ->
                    val frac = (catItem.percentage / 100f).coerceIn(0.04f, 1f)
                    Column(
                      modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectCategory(catItem.category) }
                        .padding(vertical = 4.dp)
                    ) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                      ) {
                        CategoryIconBadge(category = catItem.category, size = 38.dp, iconSize = 18.dp)
                        Text(
                          text = catItem.category.labelEn,
                          style = MaterialTheme.typography.titleSmall,
                          color = TextPrimary,
                          modifier = Modifier.weight(1f),
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis
                        )
                        Text(
                          text = CurrencyUtils.formatToman(catItem.amountToman),
                          style = MaterialTheme.typography.labelLarge.tabular(),
                          color = TextPrimary,
                          maxLines = 1
                        )
                      }
                      Spacer(modifier = Modifier.height(8.dp))
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                      ) {
                        Box(
                          modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(TrackNeutral)
                        ) {
                          Box(
                            modifier = Modifier
                              .fillMaxWidth(frac)
                              .fillMaxHeight()
                              .clip(RoundedCornerShape(999.dp))
                              .background(catItem.category.color)
                          )
                        }
                        Text(
                          text = CurrencyUtils.formatPercent(catItem.percentage),
                          style = MaterialTheme.typography.labelSmall.tabular(),
                          color = TextMuted,
                          maxLines = 1
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // 3. Recent Transactions Card
        item(key = "recent_txns") {
          BentoCard(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = hPad),
            shape = RoundedCornerShape(24.dp)
          ) {
            Column(modifier = Modifier.padding(vertical = 16.dp)) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = cPad),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "تراکنش‌های اخیر",
                  style = MaterialTheme.typography.titleMedium,
                  color = TextPrimary,
                  maxLines = 1,
                  modifier = Modifier.weight(1f)
                )
                Row(
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onViewAllTransactions)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("dashboard_view_all_button"),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text("مشاهده همه", style = MaterialTheme.typography.labelMedium, color = BrandIndigo, maxLines = 1)
                  Icon(
                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = BrandIndigo,
                    modifier = Modifier.size(16.dp)
                  )
                }
              }

              Spacer(modifier = Modifier.height(6.dp))

              if (summary.recentTransactions.isEmpty()) {
                Text(
                  text = "هنوز تراکنشی ثبت نشده است. با دکمه + شروع کنید.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextSecondary,
                  modifier = Modifier.padding(horizontal = cPad, vertical = 14.dp)
                )
              } else {
                val preview = summary.recentTransactions.take(5)
                preview.forEachIndexed { idx, txn ->
                  val isIncome = txn.type == TransactionType.INCOME
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .heightIn(min = 64.dp)
                      .clickable { onEditTransaction(txn) }
                      .padding(horizontal = cPad, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                  ) {
                    CategoryIconBadge(category = txn.category, size = 42.dp, iconSize = 20.dp)
                    Column(
                      modifier = Modifier.weight(1f),
                      verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                      Text(
                        text = txn.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                      )
                      Text(
                        text = "${txn.category.labelEn} · ${JalaliCalendar.formatDayShortFa(txn.jalaliYear, txn.jalaliMonth, txn.jalaliDay)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                      )
                    }
                    Text(
                      text = CurrencyUtils.formatSignedToman(txn.amountToman, isIncome, showUnit = true),
                      style = MaterialTheme.typography.labelLarge.tabular(),
                      color = if (isIncome) IncomeEmerald else TextPrimary,
                      maxLines = 1
                    )
                  }
                  if (idx < preview.lastIndex) {
                    HorizontalDivider(
                      color = HairlineBorder,
                      modifier = Modifier.padding(horizontal = cPad)
                    )
                  }
                }
              }
            }
          }
        }

        // 4. Daily Spending Trend Card
        item(key = "daily_chart") {
          DailyActivityBarCard(
            totalExpense = summary.totalExpense,
            budget = summary.budgetToman,
            dailyAvg = summary.dailyAvgExpense,
            points = summary.dailyActivityPoints,
            selectedRange = summary.selectedRange,
            onSelectRange = onSelectRange,
            cardPadding = cPad,
            modifier = Modifier.padding(horizontal = hPad)
          )
        }

        // 5. SMS Scanner Shortcut Card
        item(key = "sms_banner") {
          BentoCard(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = hPad)
              .testTag("dashboard_sms_banner"),
            shape = RoundedCornerShape(24.dp),
            onClick = onOpenSmsImport
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .padding(horizontal = cPad, vertical = 16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(44.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(BrandIndigoTint),
                contentAlignment = Alignment.Center
              ) {
                Icon(Icons.Rounded.Sms, contentDescription = null, tint = BrandIndigo, modifier = Modifier.size(22.dp))
              }
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
              ) {
                Text(
                  "اسکن پیامک‌های بانکی",
                  style = MaterialTheme.typography.titleSmall,
                  color = TextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  "خواندن پیامک‌ها و تبدیل خودکار ریال به ت",
                  style = MaterialTheme.typography.bodySmall,
                  color = TextSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
              Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(20.dp)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun BalanceFlowPill(
  label: String,
  amountText: String,
  icon: ImageVector,
  accent: Color,
  tint: Color,
  amountFontSize: TextUnit,
  isRowLayout: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier.heightIn(min = 52.dp),
    shape = RoundedCornerShape(18.dp),
    color = tint,
    onClick = onClick
  ) {
    if (isRowLayout) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
          Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = accent,
            maxLines = 1
          )
        }
        Text(
          text = amountText,
          style = MaterialTheme.typography.titleSmall.tabular(),
          fontSize = amountFontSize,
          fontWeight = FontWeight.Bold,
          color = TextPrimary,
          maxLines = 1
        )
      }
    } else {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
          Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        Text(
          text = amountText,
          style = MaterialTheme.typography.titleSmall.tabular(),
          fontSize = amountFontSize,
          fontWeight = FontWeight.Bold,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}
