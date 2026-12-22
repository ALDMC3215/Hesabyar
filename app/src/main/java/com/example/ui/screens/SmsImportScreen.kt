package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ExpenseCategory
import com.example.model.ParsedSmsItem
import com.example.model.TransactionType
import com.example.ui.components.BentoCard
import com.example.ui.components.EditorialTopBar
import com.example.ui.components.SmsScanSkeletonCards
import com.example.ui.theme.BrandIndigoDark
import com.example.ui.theme.BrandIndigoTint
import com.example.ui.theme.ExpenseRoseDark
import com.example.ui.theme.ExpenseRoseTint
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IncomeEmeraldDark
import com.example.ui.theme.IncomeEmeraldTint
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmberDark
import com.example.ui.theme.WarningAmberTint
import com.example.ui.theme.rememberResponsiveMetrics
import com.example.ui.theme.tabular
import com.example.util.CurrencyUtils
import com.example.util.JalaliCalendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmsImportScreen(
  smsInput: String,
  hasSmsPermission: Boolean,
  isScanning: Boolean,
  lastScanStats: String?,
  queue: List<ParsedSmsItem>,
  bottomOverlayClearance: Dp = 88.dp,
  onBack: () -> Unit,
  onRequestSmsPermission: () -> Unit,
  onScanInbox: () -> Unit,
  onSmsInputChange: (String) -> Unit,
  onInsertSample: () -> Unit,
  onParseClick: () -> Unit,
  onUpdateItem: (String, (ParsedSmsItem) -> ParsedSmsItem) -> Unit,
  onDismissItem: (String) -> Unit,
  onSaveSingle: (String) -> Unit,
  onSaveAll: () -> Unit,
  modifier: Modifier = Modifier
) {
  val navBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
  val effectiveBottomPadding = if (bottomOverlayClearance > 0.dp) bottomOverlayClearance + 16.dp else navBottomInset + 20.dp

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val metrics = rememberResponsiveMetrics(maxWidth)
    val hPad = metrics.screenPadding
    val cPad = metrics.cardPadding

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .imePadding(),
      contentPadding = PaddingValues(bottom = effectiveBottomPadding),
      verticalArrangement = Arrangement.spacedBy(metrics.cardGap)
    ) {
      item(key = "header") {
        EditorialTopBar(
          title = "پیامک بانکی",
          startIcon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
          startContentDescription = stringResource(R.string.cd_back),
          onStartClick = onBack
        )
      }

      // Live Google Messages / SMS Inbox Reader Card with plain Persian permission rationale
      item(key = "reader") {
        BentoCard(modifier = Modifier.padding(horizontal = hPad), shape = RoundedCornerShape(24.dp)) {
          Column(modifier = Modifier.padding(cPad), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(44.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(if (hasSmsPermission) IncomeEmeraldTint else BrandIndigoTint),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Rounded.Sms,
                  contentDescription = null,
                  tint = if (hasSmsPermission) IncomeEmeraldDark else BrandIndigoDark,
                  modifier = Modifier.size(22.dp)
                )
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("خواندن پیامک‌های بانکی", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(
                  text = if (hasSmsPermission) {
                    lastScanStats ?: "آماده اسکن پیامک‌های واریز و برداشت"
                  } else {
                    "حسابیار فقط پیامک‌های بانکی را روی گوشی شما بررسی می‌کند تا مبالغ واریز و برداشت را شناسایی کند و هیچ پیامکی به بیرون ارسال نمی‌شود."
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = TextSecondary
                )
              }
            }

            Button(
              onClick = { if (hasSmsPermission) onScanInbox() else onRequestSmsPermission() },
              enabled = !isScanning,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("sms_scan_inbox_button"),
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = if (hasSmsPermission) Obsidian else BrandIndigoDark
              )
            ) {
              if (isScanning) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("در حال بررسی پیامک‌ها...", style = MaterialTheme.typography.labelLarge, maxLines = 1)
              } else {
                Icon(
                  imageVector = if (hasSmsPermission) Icons.Rounded.Refresh else Icons.Rounded.Sms,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = if (hasSmsPermission) "اسکن صندوق پیامک" else "دادن مجوز پیامک و اسکن",
                  style = MaterialTheme.typography.labelLarge,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
          }
        }
      }

      if (isScanning) {
        item(key = "scanning_skeleton") {
          SmsScanSkeletonCards(count = 3, horizontalPadding = hPad)
        }
      }

      if (!isScanning && queue.isNotEmpty()) {
        item(key = "queue_header") {
          FlowRow(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = hPad),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            itemVerticalAlignment = Alignment.CenterVertically
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                "پیامک‌های شناسایی‌شده (${CurrencyUtils.toPersianDigits(queue.size.toString())})",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
              )
              Text(
                "همه مبالغ به صورت خودکار به تومان تبدیل شده‌اند",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
              )
            }
            Button(
              onClick = onSaveAll,
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = IncomeEmeraldDark),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("sms_save_all_button")
            ) {
              Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(17.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("ثبت همه", style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
          }
        }

        items(queue, key = { it.localId }) { item ->
          SmsReviewCard(
            item = item,
            cardPadding = cPad,
            onUpdate = { transform -> onUpdateItem(item.localId, transform) },
            onDismiss = { onDismissItem(item.localId) },
            onSave = { onSaveSingle(item.localId) },
            modifier = Modifier.padding(horizontal = hPad)
          )
        }
      }

      // Manual Paste Fallback Card
      item(key = "manual_paste") {
        BentoCard(modifier = Modifier.padding(horizontal = hPad), shape = RoundedCornerShape(24.dp)) {
          Column(modifier = Modifier.padding(cPad)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(38.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(SurfaceSubtle),
                contentAlignment = Alignment.Center
              ) {
                Icon(Icons.Rounded.ContentPaste, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
              }
              Text(
                "یا جای‌گذاری دستی پیامک",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                modifier = Modifier.weight(1f),
                maxLines = 2
              )
              OutlinedButton(
                onClick = onInsertSample,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("sms_insert_sample_button")
              ) {
                Text("نمونه", style = MaterialTheme.typography.labelMedium, color = TextPrimary, maxLines = 1)
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
              value = smsInput,
              onValueChange = onSmsInputChange,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp, max = 190.dp)
                .testTag("sms_input_field"),
              placeholder = {
                Text(
                  "متن پیامک‌های بانکی را اینجا جای‌گذاری کنید (بین هر پیامک یک خط خالی بگذارید).",
                  style = MaterialTheme.typography.bodySmall,
                  color = TextSecondary
                )
              },
              shape = RoundedCornerShape(14.dp),
              colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceSubtle.copy(alpha = 0.55f),
                unfocusedContainerColor = SurfaceSubtle.copy(alpha = 0.55f),
                focusedBorderColor = Obsidian,
                unfocusedBorderColor = HairlineBorder
              )
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
              onClick = onParseClick,
              enabled = !isScanning,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("sms_parse_button"),
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(containerColor = Obsidian)
            ) {
              Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("تحلیل پیامک‌های واردشده", style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
          }
        }
      }

      // Strict Toman & Privacy Notice
      item(key = "privacy_note") {
        BentoCard(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = hPad),
          containerColor = WarningAmberTint,
          borderColor = WarningAmberDark.copy(alpha = 0.35f),
          borderWidth = 1.dp,
          shape = RoundedCornerShape(22.dp)
        ) {
          Row(
            modifier = Modifier.padding(cPad),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Icon(Icons.Rounded.Security, contentDescription = null, tint = WarningAmberDark, modifier = Modifier.size(22.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
              Text("تبدیل قطعی ریال به تومان", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
              Text(
                text = "تمام مبالغ ریالی پیامک‌های بانکی به صورت خودکار بر ۱۰ تقسیم و به تومان ذخیره می‌شوند. اسکن پیامک روی حافظه گوشی انجام می‌شود و پیام‌های رمزنگاری‌شده RCS در دسترس اندروید نیستند.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                lineHeight = 21.sp
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SmsReviewCard(
  item: ParsedSmsItem,
  cardPadding: Dp,
  onUpdate: ((ParsedSmsItem) -> ParsedSmsItem) -> Unit,
  onDismiss: () -> Unit,
  onSave: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isIncome = item.type == TransactionType.INCOME
  val accentColor = if (isIncome) IncomeEmeraldDark else ExpenseRoseDark
  val accentTint = if (isIncome) IncomeEmeraldTint else ExpenseRoseTint
  val needsReview = item.category == ExpenseCategory.MISC ||
    item.title.isBlank() ||
    (!item.wasConvertedFromRial && item.amountToman < 10_000L)

  BentoCard(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
    Column(modifier = Modifier.padding(cardPadding), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          modifier = Modifier.heightIn(min = 48.dp),
          shape = RoundedCornerShape(10.dp),
          color = accentTint,
          onClick = {
            onUpdate { cur ->
              cur.copy(type = if (cur.type == TransactionType.EXPENSE) TransactionType.INCOME else TransactionType.EXPENSE)
            }
          }
        ) {
          Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
          ) {
            Text(
              item.type.labelEn,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = accentColor,
              maxLines = 1
            )
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            "بانک ${item.detectedBank} · کارت ${item.maskedCard}",
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            "${JalaliCalendar.formatDayShortFa(item.jalaliYear, item.jalaliMonth, item.jalaliDay)} · ${CurrencyUtils.toPersianDigits(item.timeText)}",
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = TextSecondary,
            maxLines = 1
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_delete), tint = TextSecondary, modifier = Modifier.size(18.dp))
        }
      }

      if (needsReview) {
        Surface(
          modifier = Modifier.testTag("sms_needs_review_${item.localId}"),
          shape = RoundedCornerShape(10.dp),
          color = WarningAmberTint,
          border = BorderStroke(1.dp, WarningAmberDark.copy(alpha = 0.3f))
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = WarningAmberDark, modifier = Modifier.size(16.dp))
            Text(
              text = "نیاز به بررسی: دسته‌بندی یا عنوان پیامک را کنترل کنید",
              style = MaterialTheme.typography.labelSmall,
              color = WarningAmberDark,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = SurfaceSubtle.copy(alpha = 0.75f)
      ) {
        FlowRow(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalArrangement = Arrangement.spacedBy(8.dp),
          itemVerticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            CurrencyUtils.formatSignedToman(item.amountToman, isIncome, showUnit = true),
            style = MaterialTheme.typography.titleMedium.tabular(),
            color = accentColor,
            maxLines = 1
          )
          if (item.wasConvertedFromRial) {
            Surface(shape = RoundedCornerShape(8.dp), color = BrandIndigoTint) {
              Text(
                "${CurrencyUtils.formatNumber(item.originalAmount)} ریال ← تومان",
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = BrandIndigoDark,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
              )
            }
          }
        }
      }

      Text("این تراکنش بابت چه بوده است؟", style = MaterialTheme.typography.labelLarge, color = TextPrimary)

      OutlinedTextField(
        value = item.title,
        onValueChange = { newTitle -> onUpdate { it.copy(title = newTitle) } },
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("یک عنوان کوتاه وارد کنید...", style = MaterialTheme.typography.bodySmall) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = Obsidian,
          unfocusedBorderColor = HairlineBorder,
          focusedContainerColor = SurfaceWhite,
          unfocusedContainerColor = SurfaceWhite
        )
      )

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        item.category.suggestions.forEach { hint ->
          Surface(
            modifier = Modifier.heightIn(min = 48.dp),
            shape = RoundedCornerShape(10.dp),
            color = item.category.tint,
            onClick = { onUpdate { it.copy(title = hint) } }
          ) {
            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
              Text(hint, style = MaterialTheme.typography.labelSmall, color = item.category.textColor, fontWeight = FontWeight.Bold, maxLines = 1)
            }
          }
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        ExpenseCategory.entries.forEach { cat ->
          val selected = item.category == cat
          Surface(
            modifier = Modifier.heightIn(min = 48.dp),
            shape = RoundedCornerShape(12.dp),
            color = if (selected) Obsidian else SurfaceSubtle,
            onClick = { onUpdate { it.copy(category = cat) } }
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(cat.icon, contentDescription = null, tint = if (selected) Color.White else cat.textColor, modifier = Modifier.size(16.dp))
              Text(cat.labelEn, style = MaterialTheme.typography.labelSmall, color = if (selected) Color.White else TextSecondary, maxLines = 1)
            }
          }
        }
      }

      Button(
        onClick = onSave,
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 50.dp)
          .testTag("sms_save_single_${item.localId}"),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Obsidian)
      ) {
        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("تأیید و ثبت", style = MaterialTheme.typography.labelLarge, maxLines = 1)
      }
    }
  }
}
