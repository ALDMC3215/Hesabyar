package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserPreferences
import com.example.ui.components.BentoCard
import com.example.ui.components.EditorialTopBar
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandIndigoTint
import com.example.ui.theme.ExpenseRose
import com.example.ui.theme.ExpenseRoseTint
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.IncomeEmeraldTint
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmberDark
import com.example.ui.theme.WarningAmberTint
import com.example.ui.theme.rememberResponsiveMetrics
import com.example.ui.theme.tabular
import com.example.util.CurrencyUtils

@Composable
fun SettingsScreen(
  preferences: UserPreferences,
  totalTransactionsCount: Int,
  isDriveUploading: Boolean,
  onBack: () -> Unit,
  onSaveBudget: (Long) -> Unit,
  onOpenCalculator: () -> Unit,
  onUploadAiReportToDrive: () -> Unit,
  onUploadCsvToDrive: () -> Unit,
  onSaveViaFilePicker: () -> Unit,
  onDisconnectDrive: () -> Unit,
  onShareAiReport: () -> Unit,
  onExportCsv: () -> Unit,
  onExportJson: () -> Unit,
  onImportJson: () -> Unit,
  onResetDemoData: () -> Unit,
  modifier: Modifier = Modifier
) {
  val navBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
  var budgetInput by remember(preferences.monthlyBudgetToman) {
    mutableStateOf(preferences.monthlyBudgetToman.toString())
  }
  var showResetConfirm by remember { mutableStateOf(false) }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val metrics = rememberResponsiveMetrics(maxWidth)
    val hPad = metrics.screenPadding
    val cPad = metrics.cardPadding

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .imePadding(),
      contentPadding = PaddingValues(bottom = metrics.bottomNavClearance + navBottomInset),
      verticalArrangement = Arrangement.spacedBy(metrics.cardGap)
    ) {
      item(key = "header") {
        EditorialTopBar(
          title = "تنظیمات",
          leftIcon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
          leftContentDescription = stringResource(R.string.cd_back),
          onLeftClick = onBack
        )
      }

      // Monthly Budget Target
      item(key = "budget") {
        BentoCard(modifier = Modifier.padding(horizontal = hPad), shape = RoundedCornerShape(24.dp)) {
          Column(modifier = Modifier.padding(cPad)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(42.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(WarningAmberTint),
                contentAlignment = Alignment.Center
              ) {
                Icon(Icons.Rounded.Savings, contentDescription = null, tint = WarningAmberDark, modifier = Modifier.size(21.dp))
              }
              Column(modifier = Modifier.weight(1f)) {
                Text("سقف بودجه ماهانه", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(
                  "مقدار فعلی: ${CurrencyUtils.formatToman(preferences.monthlyBudgetToman)}",
                  style = MaterialTheme.typography.bodySmall.tabular(),
                  color = TextSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
              value = budgetInput,
              onValueChange = { raw -> budgetInput = CurrencyUtils.normalizeDigits(raw).filter { it.isDigit() } },
              modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_budget_input"),
              label = { Text("مبلغ بودجه (ت)") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              shape = RoundedCornerShape(14.dp),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Obsidian,
                unfocusedBorderColor = HairlineBorder,
                focusedContainerColor = SurfaceSubtle.copy(alpha = 0.45f),
                unfocusedContainerColor = SurfaceSubtle.copy(alpha = 0.45f)
              )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              listOf(12_000_000L to "۱۲ م ت", 18_000_000L to "۱۸ م ت", 25_000_000L to "۲۵ م ت").forEach { (valToman, label) ->
                Surface(
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                  shape = RoundedCornerShape(12.dp),
                  color = if (preferences.monthlyBudgetToman == valToman) Obsidian else SurfaceSubtle,
                  onClick = { budgetInput = valToman.toString(); onSaveBudget(valToman) }
                ) {
                  Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text(
                      label,
                      style = MaterialTheme.typography.labelMedium.tabular(),
                      color = if (preferences.monthlyBudgetToman == valToman) Color.White else TextPrimary,
                      maxLines = 1
                    )
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
              onClick = {
                val parsed = budgetInput.toLongOrNull()
                if (parsed != null && parsed >= 100_000L) onSaveBudget(parsed)
              },
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("settings_save_budget_button"),
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(containerColor = Obsidian)
            ) {
              Text("ذخیره بودجه ماهانه", style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
          }
        }
      }

      // Google Drive & AI Agents Card
      item(key = "drive") {
        BentoCard(modifier = Modifier.padding(horizontal = hPad), shape = RoundedCornerShape(24.dp)) {
          Column(modifier = Modifier.padding(vertical = 6.dp)) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = cPad, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Text(
                text = "گوگل درایو و هوش مصنوعی",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (preferences.driveConnected) IncomeEmeraldTint else SurfaceSubtle
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                  if (preferences.driveConnected) {
                    Icon(
                      Icons.Rounded.CheckCircle,
                      contentDescription = null,
                      tint = IncomeEmerald,
                      modifier = Modifier.size(13.dp)
                    )
                  }
                  Text(
                    text = if (preferences.driveConnected) "متصل" else "متصل نیست",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (preferences.driveConnected) IncomeEmerald else TextSecondary,
                    maxLines = 1
                  )
                }
              }
            }

            if (preferences.lastDriveFileName.isNotBlank()) {
              Text(
                text = "آخرین فایل آپلودشده: ${preferences.lastDriveFileName}",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = cPad).padding(bottom = 8.dp)
              )
            }

            SettingsActionRow(
              horizontalPadding = cPad,
              icon = if (preferences.driveConnected) Icons.Rounded.CloudDone else Icons.Rounded.AutoAwesome,
              iconTint = BrandIndigo,
              iconBg = BrandIndigoTint,
              title = if (preferences.driveConnected) {
                "آپلود گزارش هوش مصنوعی در درایو (.md)"
              } else {
                "اتصال به گوگل درایو و آپلود"
              },
              subtitle = "ذخیره خلاصه ماهانه برای بررسی در Gemini و Dots",
              isLoading = isDriveUploading,
              enabled = !isDriveUploading,
              onClick = onUploadAiReportToDrive,
              testTag = "settings_connect_drive"
            )
            HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(horizontal = cPad))

            SettingsActionRow(
              horizontalPadding = cPad,
              icon = Icons.Rounded.TableChart,
              iconTint = WarningAmberDark,
              iconBg = WarningAmberTint,
              title = "آپلود فایل CSV در درایو",
              subtitle = "ذخیره مستقیم جدول تراکنش‌ها در گوگل درایو",
              enabled = !isDriveUploading,
              onClick = onUploadCsvToDrive,
              testTag = "settings_upload_csv_drive"
            )
            HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(horizontal = cPad))

            SettingsActionRow(
              horizontalPadding = cPad,
              icon = Icons.Rounded.FolderOpen,
              iconTint = TextPrimary,
              iconBg = SurfaceSubtle,
              title = "ذخیره دستی در درایو یا گوشی",
              subtitle = "انتخاب محل ذخیره از طریق مرورگر فایل اندروید",
              onClick = onSaveViaFilePicker,
              testTag = "settings_save_picker_drive"
            )
            HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(horizontal = cPad))

            SettingsActionRow(
              horizontalPadding = cPad,
              icon = Icons.Rounded.Share,
              iconTint = IncomeEmerald,
              iconBg = IncomeEmeraldTint,
              title = "اشتراک‌گذاری گزارش (Gemini / Dots)",
              subtitle = "ارسال خلاصه ماهانه به تومان از طریق منوی اشتراک",
              onClick = onShareAiReport,
              testTag = "settings_share_ai_report"
            )

            if (preferences.driveConnected) {
              HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(horizontal = cPad))
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 4.dp),
                contentAlignment = Alignment.CenterEnd
              ) {
                TextButton(
                  onClick = onDisconnectDrive,
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("settings_disconnect_drive")
                ) {
                  Text(
                    "قطع اتصال گوگل درایو",
                    style = MaterialTheme.typography.labelMedium,
                    color = ExpenseRose
                  )
                }
              }
            }
          }
        }
      }

      // Tools Card
      item(key = "tools") {
        BentoCard(modifier = Modifier.padding(horizontal = hPad), shape = RoundedCornerShape(24.dp)) {
          SettingsActionRow(
            horizontalPadding = cPad,
            icon = Icons.Rounded.Calculate,
            iconTint = BrandIndigo,
            iconBg = BrandIndigoTint,
            title = "ماشین‌حساب سریع",
            subtitle = "محاسبه مبلغ و انتقال مستقیم به ثبت تراکنش",
            onClick = onOpenCalculator,
            testTag = "settings_open_calculator"
          )
        }
      }

      // Data Management Card
      item(key = "data") {
        BentoCard(modifier = Modifier.padding(horizontal = hPad), shape = RoundedCornerShape(24.dp)) {
          Column(modifier = Modifier.padding(vertical = 6.dp)) {
            Text(
              text = "مدیریت داده‌ها · ${CurrencyUtils.toPersianDigits(totalTransactionsCount.toString())} رکورد",
              style = MaterialTheme.typography.labelMedium.tabular(),
              color = TextSecondary,
              modifier = Modifier.padding(horizontal = cPad, vertical = 12.dp)
            )

            SettingsActionRow(
              horizontalPadding = cPad,
              icon = Icons.Rounded.Description,
              iconTint = IncomeEmerald,
              iconBg = IncomeEmeraldTint,
              title = "خروجی اکسل (CSV)",
              subtitle = "سازگار با فارسی (UTF-8 BOM) · همه مبالغ به ت",
              onClick = onExportCsv,
              testTag = "settings_export_csv"
            )
            HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(horizontal = cPad))

            SettingsActionRow(
              horizontalPadding = cPad,
              icon = Icons.Rounded.Download,
              iconTint = BrandIndigo,
              iconBg = BrandIndigoTint,
              title = "پشتیبان‌گیری JSON",
              subtitle = "ذخیره کامل تراکنش‌ها و بودجه ماهانه",
              onClick = onExportJson,
              testTag = "settings_export_json"
            )
            HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(horizontal = cPad))

            SettingsActionRow(
              horizontalPadding = cPad,
              icon = Icons.Rounded.CloudUpload,
              iconTint = WarningAmberDark,
              iconBg = WarningAmberTint,
              title = "بازیابی فایل JSON",
              subtitle = "جایگزینی داده‌ها از فایل پشتیبان قبلی",
              onClick = onImportJson,
              testTag = "settings_import_json"
            )
            HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(horizontal = cPad))

            SettingsActionRow(
              horizontalPadding = cPad,
              icon = Icons.Rounded.RestartAlt,
              iconTint = ExpenseRose,
              iconBg = ExpenseRoseTint,
              title = "بازنشانی به داده‌های نمونه",
              subtitle = "پاک‌سازی دفتر و بارگذاری تراکنش‌های نمونه فارسی",
              onClick = { showResetConfirm = true },
              testTag = "settings_reset_demo"
            )
          }
        }
      }

      item(key = "about") {
        BentoCard(modifier = Modifier.padding(horizontal = hPad), shape = RoundedCornerShape(24.dp)) {
          Row(
            modifier = Modifier.padding(cPad),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(IncomeEmeraldTint),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Rounded.Security, contentDescription = null, tint = IncomeEmerald, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
              Text("حسابیار · نسخه ۱.۲", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
              Text("فونت ایران‌یکان · تمام مبالغ فقط به تومان (ت).", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
          }
        }
      }
    }
  }

  if (showResetConfirm) {
    AlertDialog(
      onDismissRequest = { showResetConfirm = false },
      containerColor = SurfaceWhite,
      shape = RoundedCornerShape(24.dp),
      title = { Text("بازنشانی به داده‌های نمونه؟", style = MaterialTheme.typography.titleMedium, color = TextPrimary) },
      text = { Text("این کار تمام تراکنش‌های فعلی را با داده‌های نمونه جایگزین می‌کند. مطمئن هستید؟", style = MaterialTheme.typography.bodyMedium, color = TextSecondary) },
      confirmButton = {
        Button(
          onClick = { showResetConfirm = false; onResetDemoData() },
          colors = ButtonDefaults.buttonColors(containerColor = ExpenseRose),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.heightIn(min = 48.dp)
        ) {
          Text("بازنشانی")
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetConfirm = false }, modifier = Modifier.heightIn(min = 48.dp)) {
          Text("انصراف", color = TextSecondary)
        }
      }
    )
  }
}

@Composable
private fun SettingsActionRow(
  horizontalPadding: Dp,
  icon: ImageVector,
  iconTint: Color,
  iconBg: Color,
  title: String,
  subtitle: String,
  isLoading: Boolean = false,
  enabled: Boolean = true,
  onClick: () -> Unit,
  testTag: String
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 66.dp)
      .testTag(testTag),
    color = Color.Transparent,
    enabled = enabled,
    onClick = onClick
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = horizontalPadding, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(iconBg),
        contentAlignment = Alignment.Center
      ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = if (enabled) TextPrimary else TextSecondary)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
      }
      if (isLoading) {
        CircularProgressIndicator(
          modifier = Modifier.size(20.dp),
          strokeWidth = 2.dp,
          color = BrandIndigo
        )
      } else {
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
      }
    }
  }
}
