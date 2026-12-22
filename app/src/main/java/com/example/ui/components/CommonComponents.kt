package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.AppTab
import com.example.model.ExpenseCategory
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandIndigoDark
import com.example.ui.theme.BrandIndigoTint
import com.example.ui.theme.ExpenseRose
import com.example.ui.theme.ExpenseRoseTint
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tabular
import com.example.util.CalculatorEngine

@Composable
fun CategoryIconBadge(
  category: ExpenseCategory,
  modifier: Modifier = Modifier,
  size: Dp = 40.dp,
  iconSize: Dp = 20.dp
) {
  Box(
    modifier = modifier
      .size(size)
      .clip(RoundedCornerShape(12.dp))
      .background(category.tint),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = category.icon,
      contentDescription = category.labelEn,
      tint = category.color,
      modifier = Modifier.size(iconSize)
    )
  }
}

@Composable
fun BentoCard(
  modifier: Modifier = Modifier,
  containerColor: Color = SurfaceWhite,
  borderColor: Color = HairlineBorder,
  borderWidth: Dp = 1.dp,
  shape: RoundedCornerShape = RoundedCornerShape(22.dp),
  onClick: (() -> Unit)? = null,
  content: @Composable () -> Unit
) {
  if (onClick != null) {
    Surface(
      modifier = modifier,
      shape = shape,
      color = containerColor,
      border = BorderStroke(borderWidth, borderColor),
      shadowElevation = 0.dp,
      onClick = onClick
    ) { content() }
  } else {
    Surface(
      modifier = modifier,
      shape = shape,
      color = containerColor,
      border = BorderStroke(borderWidth, borderColor),
      shadowElevation = 0.dp
    ) { content() }
  }
}

@Composable
fun CircularHeaderButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  tint: Color = TextPrimary,
  containerColor: Color = SurfaceWhite
) {
  Surface(
    modifier = modifier.size(48.dp),
    shape = CircleShape,
    color = containerColor,
    border = BorderStroke(1.dp, HairlineBorder),
    onClick = onClick
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = tint,
        modifier = Modifier.size(20.dp)
      )
    }
  }
}

/**
 * Editorial top bar directly inspired by reference screenshots:
 * circular white icon button on left, centered crisp title, circular icon actions on right.
 */
@Composable
fun EditorialTopBar(
  title: String,
  leftIcon: ImageVector? = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
  leftContentDescription: String = stringResource(R.string.cd_back),
  onLeftClick: (() -> Unit)? = null,
  leftTestTag: String = "header_left_button",
  trailingActions: @Composable () -> Unit = {}
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 10.dp)
      .heightIn(min = 50.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    if (leftIcon != null && onLeftClick != null) {
      CircularHeaderButton(
        icon = leftIcon,
        contentDescription = leftContentDescription,
        onClick = onLeftClick,
        modifier = Modifier.testTag(leftTestTag)
      )
    } else {
      Spacer(modifier = Modifier.size(48.dp))
    }

    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.SemiBold,
      color = TextPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
      modifier = Modifier.weight(1f)
    )

    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      trailingActions()
    }
  }
}

@Composable
fun FloatingBottomNavigationBar(
  currentTab: AppTab,
  smsBadgeCount: Int,
  onSelectTab: (AppTab) -> Unit,
  onFabClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 12.dp, vertical = 8.dp),
    contentAlignment = Alignment.BottomCenter
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 500.dp),
      shape = RoundedCornerShape(28.dp),
      color = SurfaceWhite,
      shadowElevation = 4.dp,
      border = BorderStroke(1.dp, HairlineBorder)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 68.dp)
          .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
      ) {
        BottomNavItem(
          tab = AppTab.DASHBOARD,
          selected = currentTab == AppTab.DASHBOARD,
          selectedIcon = Icons.Rounded.Home,
          unselectedIcon = Icons.Outlined.Home,
          badgeCount = 0,
          onClick = { onSelectTab(AppTab.DASHBOARD) },
          modifier = Modifier.weight(1f)
        )
        BottomNavItem(
          tab = AppTab.TRANSACTIONS,
          selected = currentTab == AppTab.TRANSACTIONS,
          selectedIcon = Icons.Rounded.ReceiptLong,
          unselectedIcon = Icons.Outlined.ReceiptLong,
          badgeCount = 0,
          onClick = { onSelectTab(AppTab.TRANSACTIONS) },
          modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(58.dp))
        BottomNavItem(
          tab = AppTab.SMS_IMPORT,
          selected = currentTab == AppTab.SMS_IMPORT,
          selectedIcon = Icons.Rounded.Sms,
          unselectedIcon = Icons.Outlined.Sms,
          badgeCount = smsBadgeCount,
          onClick = { onSelectTab(AppTab.SMS_IMPORT) },
          modifier = Modifier.weight(1f)
        )
        BottomNavItem(
          tab = AppTab.SETTINGS,
          selected = currentTab == AppTab.SETTINGS,
          selectedIcon = Icons.Rounded.Settings,
          unselectedIcon = Icons.Outlined.Settings,
          badgeCount = 0,
          onClick = { onSelectTab(AppTab.SETTINGS) },
          modifier = Modifier.weight(1f)
        )
      }
    }

    // Centered elevated obsidian '+' button with crisp border and lighter GPU shadow
    Surface(
      modifier = Modifier
        .offset(y = (-16).dp)
        .size(58.dp)
        .testTag("center_fab_add"),
      shape = CircleShape,
      color = Obsidian,
      border = BorderStroke(3.dp, SurfaceWhite),
      shadowElevation = 6.dp,
      onClick = onFabClick
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = stringResource(R.string.cd_add_transaction),
          tint = Color.White,
          modifier = Modifier.size(28.dp)
        )
      }
    }
  }
}

@Composable
private fun BottomNavItem(
  tab: AppTab,
  selected: Boolean,
  selectedIcon: ImageVector,
  unselectedIcon: ImageVector,
  badgeCount: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val iconTint by animateColorAsState(
    targetValue = if (selected) Obsidian else TextSecondary,
    label = "navIconTint"
  )
  val pillWidth by animateDpAsState(
    targetValue = if (selected) 44.dp else 0.dp,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "navPillWidth"
  )

  Column(
    modifier = modifier
      .heightIn(min = 50.dp)
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick)
      .testTag("nav_tab_${tab.route}")
      .padding(vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Box(contentAlignment = Alignment.Center) {
      if (selected) {
        Box(
          modifier = Modifier
            .width(pillWidth)
            .height(28.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceSubtle)
        )
      }
      Icon(
        imageVector = if (selected) selectedIcon else unselectedIcon,
        contentDescription = tab.labelEn,
        tint = iconTint,
        modifier = Modifier.size(21.dp)
      )
      if (badgeCount > 0) {
        Box(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .offset(x = 8.dp, y = (-4).dp)
            .size(16.dp)
            .clip(CircleShape)
            .background(ExpenseRose),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = com.example.util.CurrencyUtils.toPersianDigits(badgeCount.toString()),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = tab.labelEn,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
      color = iconTint,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
  }
}

@Composable
fun FloatingToastBanner(
  message: String?,
  undoLabel: String? = null,
  onUndo: (() -> Unit)? = null,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier
) {
  AnimatedVisibility(
    visible = message != null,
    enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
    exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
    modifier = modifier
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      shape = RoundedCornerShape(18.dp),
      shadowElevation = 4.dp,
      color = Obsidian
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Text(
          text = message.orEmpty(),
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White,
          modifier = Modifier.weight(1f)
        )
        if (undoLabel != null && onUndo != null) {
          TextButton(
            onClick = onUndo,
            modifier = Modifier.testTag("toast_undo_button")
          ) {
            Icon(
              imageVector = Icons.Rounded.Undo,
              contentDescription = undoLabel,
              tint = IncomeEmerald,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = undoLabel,
              style = MaterialTheme.typography.labelLarge,
              color = IncomeEmerald
            )
          }
        } else {
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.cd_close),
              tint = Color.White.copy(alpha = 0.7f),
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }
    }
  }
}

@Composable
fun MiniCalculatorDialog(
  onDismiss: () -> Unit,
  onUseAmount: ((Long) -> Unit)? = null
) {
  var expression by remember { mutableStateOf("") }
  val liveResult = remember(expression) { CalculatorEngine.evaluate(expression) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 18.dp)
        .widthIn(max = 420.dp),
      shape = RoundedCornerShape(28.dp),
      color = SurfaceWhite,
      border = BorderStroke(1.dp, HairlineBorder)
    ) {
      Column(
        modifier = Modifier
          .verticalScroll(rememberScrollState())
          .padding(18.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(BrandIndigoTint),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Rounded.Calculate,
                contentDescription = null,
                tint = BrandIndigo,
                modifier = Modifier.size(20.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "ماشین‌حساب سریع",
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary
            )
          }
          IconButton(onClick = onDismiss, modifier = Modifier.testTag("calc_close_button")) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.cd_close),
              tint = TextSecondary
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          color = SurfaceSubtle,
          border = BorderStroke(1.dp, HairlineBorder)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.End
          ) {
            Text(
              text = CalculatorEngine.formatDisplayExpression(expression),
              style = MaterialTheme.typography.titleMedium.tabular(),
              color = TextSecondary,
              maxLines = 2,
              textAlign = TextAlign.End
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
              Text(
                text = liveResult.displayText,
                style = MaterialTheme.typography.headlineMedium.tabular(),
                color = if (liveResult.isError) ExpenseRose else TextPrimary,
                maxLines = 1
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "ت",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(bottom = 3.dp)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        CalculatorKeypad(
          onKey = { key ->
            when (key) {
              "C" -> expression = ""
              "DEL" -> expression = CalculatorEngine.backspace(expression)
              "=" -> {
                if (!liveResult.isError && liveResult.value != null) {
                  expression = liveResult.displayText.replace(",", "")
                }
              }
              else -> expression = CalculatorEngine.appendToken(expression, key)
            }
          }
        )

        if (onUseAmount != null) {
          Spacer(modifier = Modifier.height(12.dp))
          val amount = CalculatorEngine.evaluateToPositiveToman(expression)
          Button(
            onClick = { if (amount != null) onUseAmount(amount) },
            enabled = amount != null,
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("calc_use_amount_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Obsidian)
          ) {
            Text(
              text = "ثبت به عنوان تراکنش جدید",
              style = MaterialTheme.typography.labelLarge
            )
          }
        }
      }
    }
  }
}

@Composable
fun CalculatorKeypad(
  onKey: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val rows = listOf(
    listOf("C", "÷", "×", "DEL"),
    listOf("7", "8", "9", "-"),
    listOf("4", "5", "6", "+"),
    listOf("1", "2", "3", "="),
    listOf("0", "00", "000", ".")
  )
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    rows.forEach { row ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        row.forEach { key ->
          val isOperator = key in setOf("+", "-", "×", "÷")
          val isClear = key == "C"
          val isEquals = key == "="
          val bg = when {
            isEquals -> Obsidian
            isOperator -> BrandIndigoTint
            isClear -> ExpenseRoseTint
            else -> SurfaceSubtle
          }
          val fg = when {
            isEquals -> Color.White
            isOperator -> BrandIndigoDark
            isClear -> ExpenseRose
            else -> TextPrimary
          }
          Surface(
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 50.dp)
              .testTag("calc_key_$key"),
            shape = RoundedCornerShape(14.dp),
            color = bg,
            onClick = { onKey(key) }
          ) {
            Box(contentAlignment = Alignment.Center) {
              if (key == "DEL") {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Backspace,
                  contentDescription = stringResource(R.string.cd_clear),
                  tint = TextSecondary,
                  modifier = Modifier.size(20.dp)
                )
              } else {
                Text(
                  text = key,
                  style = MaterialTheme.typography.titleMedium.tabular(),
                  fontWeight = if (isOperator || isEquals || isClear) FontWeight.SemiBold else FontWeight.Medium,
                  color = fg
                )
              }
            }
          }
        }
      }
    }
  }
}
