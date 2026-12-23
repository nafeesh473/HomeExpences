package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppConstants
import com.example.data.ExpenseModes
import com.example.data.FormatUtils
import com.example.data.local.ExpenseEntity
import com.example.ui.HomeExpensesUiState
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExpenseListItem
import com.example.ui.components.MonthSelectorBar
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SageSecondary

@Composable
fun ExpensesScreen(
    uiState: HomeExpensesUiState,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onAddExpense: () -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var filterByMonth by remember { mutableStateOf(true) }
    var pendingDelete by remember { mutableStateOf<ExpenseEntity?>(null) }

    val isFamilyMode = uiState.activeMode == ExpenseModes.FAMILY

    val filteredExpenses by remember(
        uiState.modeExpenses,
        uiState.selectedMonth,
        searchQuery,
        selectedCategory,
        filterByMonth
    ) {
        derivedStateOf {
            uiState.modeExpenses.filter { expense ->
                val matchesMonth = !filterByMonth || expense.expenseDate.startsWith(uiState.selectedMonth)
                val matchesCategory = selectedCategory == "All" || expense.category == selectedCategory
                val query = searchQuery.trim()
                val matchesQuery = query.isEmpty() ||
                    expense.title.contains(query, ignoreCase = true) ||
                    expense.description.contains(query, ignoreCase = true)
                matchesMonth && matchesCategory && matchesQuery
            }
        }
    }

    val filteredTotal by remember(filteredExpenses) {
        derivedStateOf { filteredExpenses.sumOf { it.amount } }
    }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Expense History",
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkPrimary
                        )
                        Text(
                            text = if (isFamilyMode) "Family Mode records" else "Single Mode records",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                    Surface(
                        onClick = { filterByMonth = !filterByMonth },
                        shape = RoundedCornerShape(12.dp),
                        color = if (filterByMonth) SageSecondary else Color.White,
                        border = BorderStroke(
                            1.dp,
                            if (filterByMonth) MaterialTheme.colorScheme.primary else HairlineOutline
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("toggle_all_months_button")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (filterByMonth) "This Month" else "All Months",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (filterByMonth) MaterialTheme.colorScheme.primary else InkPrimary
                            )
                        }
                    }
                }
            }

            if (filterByMonth) {
                item {
                    MonthSelectorBar(
                        monthKey = uiState.selectedMonth,
                        onPreviousMonth = onPrevMonth,
                        onNextMonth = onNextMonth
                    )
                }
            }

            // Search bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by title or note...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = InkSecondary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = HairlineOutline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("history_search_input")
                )
            }

            // Category Filter Chips
            item {
                val categories = remember { listOf("All") + AppConstants.CATEGORY_NAMES }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val selected = selectedCategory == cat
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                                containerColor = Color.White,
                                labelColor = InkPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = HairlineOutline
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("filter_chip_${cat.lowercase()}")
                        )
                    }
                }
            }

            // Summary strip
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SageSecondary,
                    border = BorderStroke(1.dp, HairlineOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${filteredExpenses.size} transaction(s)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Total: ${FormatUtils.formatRupee(filteredTotal)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (filteredExpenses.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No matching expenses",
                        subtitle = if (searchQuery.isNotBlank() || selectedCategory != "All") {
                            "Try clearing the search or selecting a different category."
                        } else {
                            "Add an expense for this period to see it listed here."
                        },
                        actionLabel = if (searchQuery.isBlank() && selectedCategory == "All") "Add Expense" else null,
                        onAction = if (searchQuery.isBlank() && selectedCategory == "All") onAddExpense else null
                    )
                }
            } else {
                items(filteredExpenses, key = { it.id }) { expense ->
                    val memberLabel = if (isFamilyMode) {
                        expense.memberId?.let { uiState.memberNamesById[it] } ?: "Removed Member"
                    } else null
                    ExpenseListItem(
                        expense = expense,
                        memberName = memberLabel,
                        showActions = true,
                        onClick = { onEditExpense(expense) },
                        onEdit = { onEditExpense(expense) },
                        onDelete = { pendingDelete = expense }
                    )
                }
            }
        }
    }

    pendingDelete?.let { expense ->
        ConfirmDeleteDialog(
            title = "Delete Expense?",
            message = "Delete \"${expense.title}\" (${FormatUtils.formatRupee(expense.amount)})? This only removes this expense record.",
            onConfirm = {
                onDeleteExpense(expense)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}
