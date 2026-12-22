package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.AppTab
import com.example.model.ExpenseCategory
import com.example.ui.theme.BrandIndigoDark
import com.example.ui.theme.BrandIndigoTint
import com.example.ui.theme.ExpenseRose
import com.example.ui.theme.ExpenseRoseDark
import com.example.ui.theme.ExpenseRoseTint
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UndoTealOnDark
import com.example.ui.theme.tabular
import com.example.util.CalculatorEngine
import com.example.util.CurrencyUtils

/**
 * Checks Android system animator duration scale so motion respects Reduced Motion accessibility preferences.
 */
@Composable
fun rememberIsReducedMotion(): Boolean {
  val context = LocalContext.current
  return remember(context) {
    runCatching {
      Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f
      ) == 0f
    }.getOrDefault(false)
  }
}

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
      contentDescription = null,
      tint = category.textColor,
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
  shape: RoundedCornerShape = RoundedCornerShape(20.dp),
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
 * RTL-aware editorial top bar with `startIcon` (right side in RTL, left in LTR)
 * and trailing actions (left side in RTL).
 */
@Composable
fun EditorialTopBar(
  title: String,
  startIcon: ImageVector? = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
  startContentDescription: String = stringResource(R.string.cd_back),
  onStartClick: (() -> Unit)? = null,
  startTestTag: String = "header_start_button",
  trailingActions: @Composable () -> Unit = {}
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 8.dp)
      .heightIn(min = 50.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    if (startIcon != null && onStartClick != null) {
      CircularHeaderButton(
        icon = startIcon,
        contentDescription = startContentDescription,
        onClick = onStartClick,
        modifier = Modifier.testTag(startTestTag)
      )
    } else {
      Spacer(modifier = Modifier.size(48.dp))
    }

    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = TextPrimary,
      maxLines = 1,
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
  onHeightMeasured: (Dp) -> Unit = {},
  modifier: Modifier = Modifier
) {
  val density = LocalDensity.current
  val reducedMotion = rememberIsReducedMotion()
  val haptic = LocalHapticFeedback.current
  val fabInteraction = remember { MutableInteractionSource() }
  val fabPressed by fabInteraction.collectIsPressedAsState()
  val fabScale by animateFloatAsState(
    targetValue = if (fabPressed && !reducedMotion) 0.93f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMedium),
    label = "fabPressScale"
  )

  BoxWithConstraints(
    modifier = modifier
      .fillMaxWidth()
      .onSizeChanged { size ->
        onHeightMeasured(with(density) { size.height.toDp() })
      }
      .navigationBarsPadding()
      .padding(horizontal = 10.dp, vertical = 6.dp),
    contentAlignment = Alignment.BottomCenter
  ) {
    val isNarrow = maxWidth < 360.dp || density.fontScale >= 1.25f
    val centerGap = if (isNarrow) 52.dp else 58.dp
    val fabSize = if (isNarrow) 54.dp else 58.dp

    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 520.dp),
      shape = RoundedCornerShape(24.dp),
      color = SurfaceWhite,
      shadowElevation = 3.dp,
      border = BorderStroke(1.dp, HairlineBorder)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 66.dp)
          .padding(horizontal = if (isNarrow) 4.dp else 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
      ) {
        BottomNavItem(
          tab = AppTab.DASHBOARD,
          selected = currentTab == AppTab.DASHBOARD,
          selectedIcon = Icons.Rounded.Home,
          unselectedIcon = Icons.Outlined.Home,
          badgeCount = 0,
          isNarrow = isNarrow,
          reducedMotion = reducedMotion,
          onClick = { onSelectTab(AppTab.DASHBOARD) },
          modifier = Modifier.weight(1f)
        )
        BottomNavItem(
          tab = AppTab.TRANSACTIONS,
          selected = currentTab == AppTab.TRANSACTIONS,
          selectedIcon = Icons.Rounded.ReceiptLong,
          unselectedIcon = Icons.Outlined.ReceiptLong,
          badgeCount = 0,
          isNarrow = isNarrow,
          reducedMotion = reducedMotion,
          onClick = { onSelectTab(AppTab.TRANSACTIONS) },
          modifier = Modifier.weight(1.18f)
        )
        Spacer(modifier = Modifier.width(centerGap))
        BottomNavItem(
          tab = AppTab.SMS_IMPORT,
          selected = currentTab == AppTab.SMS_IMPORT,
          selectedIcon = Icons.Rounded.Sms,
          unselectedIcon = Icons.Outlined.Sms,
          badgeCount = smsBadgeCount,
          isNarrow = isNarrow,
          reducedMotion = reducedMotion,
          onClick = { onSelectTab(AppTab.SMS_IMPORT) },
          modifier = Modifier.weight(1f)
        )
        BottomNavItem(
          tab = AppTab.SETTINGS,
          selected = currentTab == AppTab.SETTINGS,
          selectedIcon = Icons.Rounded.Settings,
          unselectedIcon = Icons.Outlined.Settings,
          badgeCount = 0,
          isNarrow = isNarrow,
          reducedMotion = reducedMotion,
          onClick = { onSelectTab(AppTab.SETTINGS) },
          modifier = Modifier.weight(1f)
        )
      }
    }

    // Centered primary Add Transaction button
    Surface(
      modifier = Modifier
        .offset(y = (-16).dp)
        .size(fabSize)
        .graphicsLayer {
          scaleX = fabScale
          scaleY = fabScale
        }
        .testTag("center_fab_add"),
      shape = CircleShape,
      color = Obsidian,
      border = BorderStroke(3.dp, SurfaceWhite),
      shadowElevation = 5.dp,
      interactionSource = fabInteraction,
      onClick = {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onFabClick()
      }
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
  isNarrow: Boolean,
  reducedMotion: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val iconTint by animateColorAsState(
    targetValue = if (selected) BrandIndigoDark else TextSecondary,
    animationSpec = if (reducedMotion) tween(0) else tween(180),
    label = "navIconTint"
  )
  val pillWidth by animateDpAsState(
    targetValue = if (selected) 46.dp else 0.dp,
    animationSpec = if (reducedMotion) tween(0) else spring(stiffness = Spring.StiffnessMedium),
    label = "navPillWidth"
  )

  val badgeLabel = if (badgeCount > 0) {
    "${tab.labelEn}، ${CurrencyUtils.toPersianDigits(badgeCount.toString())} مورد جدید"
  } else {
    tab.labelEn
  }

  Column(
    modifier = modifier
      .heightIn(min = 52.dp)
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .semantics { contentDescription = badgeLabel }
      .testTag("nav_tab_${tab.route}")
      .padding(vertical = 4.dp, horizontal = 2.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    // Fixed 48dp icon frame keeps SMS badge cleanly on the outer top-end corner in RTL without overlapping icon
    Box(
      modifier = Modifier
        .width(48.dp)
        .height(30.dp),
      contentAlignment = Alignment.Center
    ) {
      if (selected) {
        Box(
          modifier = Modifier
            .width(pillWidth)
            .height(28.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(BrandIndigoTint)
        )
      }
      Icon(
        imageVector = if (selected) selectedIcon else unselectedIcon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(21.dp)
      )
      if (badgeCount > 0) {
        Box(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .offset(x = 2.dp, y = (-2).dp)
            .heightIn(min = 18.dp)
            .widthIn(min = 18.dp)
            .clip(CircleShape)
            .background(ExpenseRoseDark)
            .padding(horizontal = 4.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = CurrencyUtils.toPersianDigits(if (badgeCount > 99) "99+" else badgeCount.toString()),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = tab.labelEn,
      style = MaterialTheme.typography.labelSmall,
      fontSize = if (isNarrow) 10.sp else 11.sp,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      color = iconTint,
      maxLines = 1,
      softWrap = false,
      textAlign = TextAlign.Center
    )
  }
}

/**
 * Adaptive navigation rail shown only on large screens (>= 600.dp) to make productive use of space.
 */
@Composable
fun HesabyarNavigationRail(
  currentTab: AppTab,
  smsBadgeCount: Int,
  onSelectTab: (AppTab) -> Unit,
  onFabClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  NavigationRail(
    modifier = modifier
      .fillMaxHeight()
      .statusBarsPadding()
      .navigationBarsPadding(),
    containerColor = SurfaceWhite,
    header = {
      Spacer(modifier = Modifier.height(12.dp))
      FloatingActionButton(
        onClick = onFabClick,
        containerColor = Obsidian,
        contentColor = Color.White,
        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp),
        modifier = Modifier.testTag("rail_fab_add")
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = stringResource(R.string.cd_add_transaction)
        )
      }
      Spacer(modifier = Modifier.height(16.dp))
    }
  ) {
    val navSpecs = listOf(
      Triple(AppTab.DASHBOARD, Icons.Rounded.Home, Icons.Outlined.Home),
      Triple(AppTab.TRANSACTIONS, Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong),
      Triple(AppTab.SMS_IMPORT, Icons.Rounded.Sms, Icons.Outlined.Sms),
      Triple(AppTab.SETTINGS, Icons.Rounded.Settings, Icons.Outlined.Settings)
    )
    navSpecs.forEach { (tab, selectedIcon, unselectedIcon) ->
      val selected = currentTab == tab
      NavigationRailItem(
        selected = selected,
        onClick = { onSelectTab(tab) },
        modifier = Modifier.testTag("nav_tab_${tab.route}"),
        icon = {
          Box(
            modifier = Modifier
              .width(46.dp)
              .height(28.dp),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = if (selected) selectedIcon else unselectedIcon,
              contentDescription = null,
              modifier = Modifier.size(22.dp)
            )
            if (tab == AppTab.SMS_IMPORT && smsBadgeCount > 0) {
              Box(
                modifier = Modifier
                  .align(Alignment.TopEnd)
                  .offset(x = 2.dp, y = (-2).dp)
                  .heightIn(min = 18.dp)
                  .widthIn(min = 18.dp)
                  .clip(CircleShape)
                  .background(ExpenseRoseDark)
                  .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = CurrencyUtils.toPersianDigits(smsBadgeCount.toString()),
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color.White
                )
              }
            }
          }
        },
        label = {
          Text(
            text = tab.labelEn,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
          )
        },
        colors = NavigationRailItemDefaults.colors(
          selectedIconColor = BrandIndigoDark,
          selectedTextColor = BrandIndigoDark,
          indicatorColor = BrandIndigoTint,
          unselectedIconColor = TextSecondary,
          unselectedTextColor = TextSecondary
        )
      )
    }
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
  val reducedMotion = rememberIsReducedMotion()
  AnimatedVisibility(
    visible = message != null,
    enter = if (reducedMotion) fadeIn(tween(0)) else slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
    exit = if (reducedMotion) fadeOut(tween(0)) else slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
    modifier = modifier
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      shape = RoundedCornerShape(16.dp),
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
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("toast_undo_button")
          ) {
            Icon(
              imageVector = Icons.Rounded.Undo,
              contentDescription = undoLabel,
              tint = UndoTealOnDark,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = undoLabel,
              style = MaterialTheme.typography.labelLarge,
              color = UndoTealOnDark
            )
          }
        } else {
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.cd_close),
              tint = Color.White.copy(alpha = 0.85f),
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
  val haptic = LocalHapticFeedback.current

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 18.dp)
        .widthIn(max = 420.dp),
      shape = RoundedCornerShape(24.dp),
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
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(BrandIndigoTint),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Rounded.Calculate,
                contentDescription = null,
                tint = BrandIndigoDark,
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

        // Explicit LTR direction for mathematical expression & result
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = SurfaceSubtle,
          border = BorderStroke(1.dp, HairlineBorder)
        ) {
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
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
                  text = "تومان",
                  style = MaterialTheme.typography.bodySmall,
                  color = TextSecondary,
                  modifier = Modifier.padding(bottom = 3.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = liveResult.displayText,
                  style = MaterialTheme.typography.headlineMedium.tabular(),
                  color = if (liveResult.isError) ExpenseRoseDark else TextPrimary,
                  maxLines = 1
                )
              }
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
                if (!liveResult.isError && liveResult.value != null && liveResult.asciiDisplayText.isNotEmpty()) {
                  expression = liveResult.asciiDisplayText
                }
              }
              else -> expression = CalculatorEngine.appendToken(expression, key)
            }
          }
        )

        if (onUseAmount != null) {
          Spacer(modifier = Modifier.height(14.dp))
          val amount = CalculatorEngine.evaluateToPositiveToman(expression)
          Button(
            onClick = {
              if (amount != null) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onUseAmount(amount)
              }
            },
            enabled = amount != null,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 52.dp)
              .testTag("calc_use_amount_button"),
            shape = RoundedCornerShape(14.dp),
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
  val reducedMotion = rememberIsReducedMotion()
  val haptic = LocalHapticFeedback.current
  val rows = listOf(
    listOf("C", "÷", "×", "DEL"),
    listOf("7", "8", "9", "-"),
    listOf("4", "5", "6", "+"),
    listOf("1", "2", "3", "="),
    listOf("0", "00", "000", ".")
  )
  // Explicit LTR so calculator keypad preserves natural mathematical order in RTL Persian UI
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Column(
      modifier = modifier
        .fillMaxWidth()
        .testTag("calculator_keypad_ltr"),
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
              isClear -> ExpenseRoseDark
              else -> TextPrimary
            }
            val keyInteraction = remember { MutableInteractionSource() }
            val pressed by keyInteraction.collectIsPressedAsState()
            val scale by animateFloatAsState(
              targetValue = if (pressed && !reducedMotion) 0.94f else 1f,
              animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
              label = "calcKeyScale"
            )
            val keyCd = when (key) {
              "C" -> "پاک کردن کل عبارت"
              "DEL" -> stringResource(R.string.cd_clear)
              "=" -> "محاسبه نتیجه"
              "+" -> "جمع"
              "-" -> "تفریق"
              "×" -> "ضرب"
              "÷" -> "تقسیم"
              "." -> "ممیز"
              else -> CurrencyUtils.toPersianDigits(key)
            }
            Surface(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 50.dp)
                .graphicsLayer {
                  scaleX = scale
                  scaleY = scale
                }
                .semantics { contentDescription = keyCd }
                .testTag("calc_key_$key"),
              shape = RoundedCornerShape(14.dp),
              color = bg,
              interactionSource = keyInteraction,
              onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onKey(key)
              }
            ) {
              Box(contentAlignment = Alignment.Center) {
                if (key == "DEL") {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                  )
                } else {
                  Text(
                    text = CurrencyUtils.toPersianDigits(key),
                    style = MaterialTheme.typography.titleMedium.tabular(),
                    fontWeight = if (isOperator || isEquals || isClear) FontWeight.Bold else FontWeight.Medium,
                    color = fg,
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
}
