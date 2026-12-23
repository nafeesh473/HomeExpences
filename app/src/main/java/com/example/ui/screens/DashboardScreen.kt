package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExpenseModes
import com.example.data.FormatUtils
import com.example.data.local.ExpenseEntity
import com.example.ui.HomeExpensesUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExpenseListItem
import com.example.ui.components.ModeSwitchSegmented
import com.example.ui.components.SummaryKpiCard
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestPrimary
import com.example.ui.theme.ForestPrimaryDark
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.InfoContainer
import com.example.ui.theme.InfoTeal
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SageSecondary
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer

@Composable
fun DashboardScreen(
    uiState: HomeExpensesUiState,
    onSwitchMode: (String) -> Unit,
    onAddExpense: () -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit,
    onSeeAllExpenses: () -> Unit,
    onOpenFamilySetup: () -> Unit,
    onOpenReports: () -> Unit
) {
    val firstName = uiState.user?.name?.trim()?.split(" ")?.firstOrNull().orEmpty().ifEmpty { "Friend" }
    val isFamilyMode = uiState.activeMode == ExpenseModes.FAMILY
    val monthLabel = FormatUtils.formatMonthLabel(uiState.currentMonthKey)
    val budget = uiState.currentMonthBudget

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Greeting Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${FormatUtils.greetingForCurrentHour()}, $firstName",
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = monthLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = SageSecondary,
                        border = BorderStroke(1.dp, HairlineOutline)
                    ) {
                        Text(
                            text = if (isFamilyMode) "Family" else "Single",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Mode Switcher
            item {
                ModeSwitchSegmented(
                    activeMode = uiState.activeMode,
                    onModeSelected = onSwitchMode
                )
            }

            // Hero Total Expense Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(ForestDeep, ForestPrimary, ForestPrimaryDark)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = if (isFamilyMode) {
                                        uiState.family?.familyName?.let { "$it • Total" }
                                            ?: "Total Family Expense"
                                    } else {
                                        "Total Personal Expense"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White.copy(alpha = 0.9f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${uiState.modeExpenses.size} items",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }

                        Text(
                            text = FormatUtils.formatRupee(uiState.totalAllTime),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )

                        if (budget != null && budget > 0.0) {
                            val ratio = (uiState.thisMonthTotal / budget).toFloat().coerceIn(0f, 1f)
                            val over = uiState.thisMonthTotal > budget
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Monthly Budget: ${FormatUtils.formatRupee(budget)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                    Text(
                                        text = if (over) {
                                            "Over by ${FormatUtils.formatRupee(uiState.thisMonthTotal - budget)}"
                                        } else {
                                            "${((ratio) * 100).toInt()}% used"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (over) Color(0xFFFFD4CE) else Color.White
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = if (over) Color(0xFFFFB4AB) else Color(0xFFD5F5DC),
                                    trackColor = Color.White.copy(alpha = 0.22f),
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "100% offline • Saved on device",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                                Surface(
                                    onClick = onOpenReports,
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White.copy(alpha = 0.18f),
                                    modifier = Modifier.testTag("dashboard_view_report_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.TrendingUp,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Reports",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Family setup prompt if in Family Mode and no family exists yet
            if (isFamilyMode && (uiState.family == null || uiState.members.isEmpty())) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = WarningContainer,
                        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Groups,
                                    contentDescription = null,
                                    tint = WarningAmber
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (uiState.family == null) "Set up your family" else "Add family members",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Create your family group to link expenses to each member.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                            Button(
                                onClick = onOpenFamilySetup,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = WarningAmber),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("setup_family_cta_button")
                            ) {
                                Text("Set up", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Summary KPI Row (This Month + Today)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryKpiCard(
                        title = "This Month",
                        value = FormatUtils.formatRupee(uiState.thisMonthTotal),
                        subtitle = "${uiState.thisMonthExpenses.size} entries",
                        icon = Icons.Rounded.CalendarToday,
                        accentColor = ForestPrimary,
                        tintBackground = SageSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryKpiCard(
                        title = "Today",
                        value = FormatUtils.formatRupee(uiState.todayTotal),
                        subtitle = FormatUtils.formatDayHeader(FormatUtils.todayIso()),
                        icon = Icons.Rounded.Today,
                        accentColor = InfoTeal,
                        tintBackground = InfoContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Member highlight strip in Family Mode
            if (isFamilyMode && uiState.members.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, HairlineOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Member Spending",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary
                                )
                                TextButton(
                                    onClick = onOpenFamilySetup,
                                    modifier = Modifier.testTag("manage_family_link")
                                ) {
                                    Text("Manage")
                                }
                            }
                            uiState.members.take(4).forEach { member ->
                                val memberTotal = uiState.memberTotalAllTime(member.id)
                                val share = if (uiState.totalAllTime > 0.0) {
                                    (memberTotal / uiState.totalAllTime).toFloat()
                                } else 0f
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(SageSecondary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = member.name.take(1).uppercase(),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = ForestPrimary
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${member.name} (${member.relation})",
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                                color = InkPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = FormatUtils.formatRupee(memberTotal),
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                color = InkPrimary
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        LinearProgressIndicator(
                                            progress = { share },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(999.dp)),
                                            color = ForestPrimary,
                                            trackColor = SageSecondary,
                                            strokeCap = StrokeCap.Round
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Recent Transactions Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Recent Transactions",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary
                    )
                    if (uiState.modeExpenses.isNotEmpty()) {
                        TextButton(
                            onClick = onSeeAllExpenses,
                            modifier = Modifier.testTag("see_all_expenses_button")
                        ) {
                            Text("See All")
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            if (uiState.recentTransactions.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = if (isFamilyMode) "No family expenses yet" else "No expenses recorded yet",
                        subtitle = "Tap the + button to add your first household expense in seconds.",
                        actionLabel = "Add First Expense",
                        onAction = onAddExpense
                    )
                }
            } else {
                items(uiState.recentTransactions, key = { it.id }) { expense ->
                    val memberLabel = if (isFamilyMode) {
                        expense.memberId?.let { uiState.memberNamesById[it] } ?: "Removed Member"
                    } else null
                    ExpenseListItem(
                        expense = expense,
                        memberName = memberLabel,
                        onClick = { onEditExpense(expense) }
                    )
                }
            }
        }
    }
}
