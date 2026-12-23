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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppConstants
import com.example.data.ExpenseModes
import com.example.data.FormatUtils
import com.example.ui.HomeExpensesUiState
import com.example.ui.components.CategoryDonutChart
import com.example.ui.components.DailyBarChart
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MonthSelectorBar
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ForestPrimary
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SageSecondary
import com.example.util.PdfReportGenerator
import com.example.util.ReportPayload

@Composable
fun ReportsScreen(
    uiState: HomeExpensesUiState,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onExportFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val payload: ReportPayload = remember(uiState, uiState.selectedMonth) {
        uiState.buildReportPayload(uiState.selectedMonth)
    }
    val diff = payload.monthTotal - payload.prevMonthTotal
    val prevMonthLabel = FormatUtils.formatShortMonthLabel(FormatUtils.shiftMonth(uiState.selectedMonth, -1))
    val isFamilyMode = uiState.activeMode == ExpenseModes.FAMILY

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Monthly Report",
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkPrimary
                        )
                        Text(
                            text = if (isFamilyMode) "Family Mode summary" else "Single Mode summary",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                    Button(
                        onClick = {
                            val result = PdfReportGenerator.generateAndShare(context, payload)
                            if (result.isSuccess) {
                                onExportFeedback("PDF report ready to share or print")
                            } else {
                                onExportFeedback("Could not generate PDF report")
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("export_pdf_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = stringResource(R.string.cd_export_pdf),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PDF")
                    }
                }
            }

            item {
                MonthSelectorBar(
                    monthKey = uiState.selectedMonth,
                    onPreviousMonth = onPrevMonth,
                    onNextMonth = onNextMonth
                )
            }

            // Total & Previous Month Comparison Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, HairlineOutline),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Total Monthly Expense",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkSecondary
                        )
                        Text(
                            text = FormatUtils.formatRupee(payload.monthTotal),
                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val badgeBg = when {
                                payload.prevMonthTotal <= 0.0 -> SageSecondary
                                diff > 0 -> DangerContainer
                                else -> SageSecondary
                            }
                            val badgeFg = when {
                                payload.prevMonthTotal <= 0.0 -> ForestPrimary
                                diff > 0 -> DangerRed
                                else -> ForestPrimary
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = badgeBg
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (payload.prevMonthTotal > 0.0 && diff != 0.0) {
                                        Icon(
                                            imageVector = if (diff > 0) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                                            contentDescription = null,
                                            tint = badgeFg,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = when {
                                            payload.prevMonthTotal <= 0.0 -> "No data in $prevMonthLabel"
                                            diff > 0 -> "+${FormatUtils.formatRupee(diff)} vs $prevMonthLabel"
                                            diff < 0 -> "-${FormatUtils.formatRupee(-diff)} vs $prevMonthLabel"
                                            else -> "Same as $prevMonthLabel"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = badgeFg
                                    )
                                }
                            }
                        }

                        val budget = payload.budgetAmount
                        if (budget != null && budget > 0.0) {
                            val pct = (payload.monthTotal / budget).toFloat().coerceIn(0f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Budget: ${FormatUtils.formatRupee(budget)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary
                                    )
                                    Text(
                                        text = "${(pct * 100).toInt()}% spent",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (payload.monthTotal > budget) DangerRed else ForestPrimary
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { pct },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = if (payload.monthTotal > budget) DangerRed else ForestPrimary,
                                    trackColor = SageSecondary,
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
            }

            if (payload.expenses.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No expenses in ${FormatUtils.formatMonthLabel(uiState.selectedMonth)}",
                        subtitle = "Charts, category totals, and daily breakdowns appear automatically once expenses are saved."
                    )
                }
            } else {
                // Category Donut Chart Card
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, HairlineOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "Category-wise Expense",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary
                            )
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                CategoryDonutChart(
                                    summaries = payload.categorySummaries,
                                    totalAmount = payload.monthTotal
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                payload.categorySummaries.forEach { cat ->
                                    val meta = AppConstants.categoryMeta(cat.category)
                                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(meta.color)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "${cat.category} (${cat.count})",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = InkPrimary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "${(cat.share * 100).toInt()}%",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkMuted
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = FormatUtils.formatRupee(cat.total),
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = InkPrimary
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { cat.share },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(999.dp)),
                                            color = meta.color,
                                            trackColor = meta.tintBackground,
                                            strokeCap = StrokeCap.Round
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Member-wise summary (Family Mode)
                if (isFamilyMode && payload.memberSummaries.isNotEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, HairlineOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Member-wise Expense",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary
                                )
                                payload.memberSummaries.forEach { m ->
                                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(SageSecondary),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = m.name.take(1).uppercase(),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = ForestPrimary
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = m.name,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = InkPrimary
                                                )
                                                Text(
                                                    text = listOfNotNull(
                                                        m.relation.takeIf { it.isNotBlank() },
                                                        "${m.count} entries"
                                                    ).joinToString(" • "),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = InkMuted
                                                )
                                            }
                                            Text(
                                                text = FormatUtils.formatRupee(m.total),
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = ForestPrimary
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { m.share },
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

                // Daily Expense Summary
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, HairlineOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Daily Expense Summary",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary
                            )
                            DailyBarChart(dailySummaries = payload.dailySummaries)
                            Spacer(modifier = Modifier.height(4.dp))
                            payload.dailySummaries.reversed().take(10).forEach { day ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${FormatUtils.formatDisplayDate(day.isoDate)} (${day.isoDate})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkPrimary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(
                                            text = "${day.count} item(s)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkMuted
                                        )
                                        Text(
                                            text = FormatUtils.formatRupee(day.total),
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                            color = InkPrimary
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
}
