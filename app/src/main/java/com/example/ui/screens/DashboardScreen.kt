package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.CurrencyFormatter
import com.example.core.DateUtilsCompat
import com.example.data.model.AiInsightSummary
import com.example.data.model.AppRoute
import com.example.data.model.TransactionItem
import com.example.data.model.UiState
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FeaturedNavyCard
import com.example.ui.components.HorizontalProgressTrack
import com.example.ui.components.IncomeExpenseBarChart
import com.example.ui.components.KpiStatCard
import com.example.ui.components.PocketPilotAiCard
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.CurrencyHeroStyle
import com.example.ui.theme.CurrencyListStyle
import com.example.ui.theme.PocketPilotThemeTokens
import com.example.viewmodel.FinanceDashboardData

@Composable
fun DashboardScreen(
    data: FinanceDashboardData,
    aiInsightState: UiState<AiInsightSummary>?,
    onAddEntry: () -> Unit,
    onNavigate: (AppRoute) -> Unit,
    onRefreshAi: () -> Unit,
    onLoadStarter: () -> Unit,
    onEditTransaction: (TransactionItem) -> Unit
) {
    val ext = PocketPilotThemeTokens.colors
    val c = data.currency
    val budgetPct = (data.budgetUsedRatio * 100).toInt().coerceAtLeast(0)
    val isOver = data.budgetUsedRatio > 1f
    val isWatch = data.budgetUsedRatio in 0.8f..1f
    val budgetStatusColor = when {
        isOver -> ext.danger
        isWatch -> ext.warning
        else -> ext.emerald
    }
    val budgetStatusBg = when {
        isOver -> ext.dangerContainer
        isWatch -> ext.warningContainer
        else -> ext.emeraldContainer
    }
    val budgetLabel = when {
        isOver -> "Over Cap"
        isWatch -> "Watch"
        else -> "On Track"
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 820.dp
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Spacer(modifier = Modifier.height(2.dp)) }

            item {
                FeaturedNavyCard {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Net Balance • ${DateUtilsCompat.monthDisplayFull(data.selectedMonth)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.onNavyMuted
                            )
                            StatusPill(
                                text = if (data.profile?.streakDays ?: 0 > 0)
                                    "${data.profile?.streakDays}d streak"
                                else "Cloud synced",
                                containerColor = Color.White.copy(alpha = 0.14f),
                                contentColor = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = CurrencyFormatter.format(data.monthNetBalance, c, decimals = false),
                            style = CurrencyHeroStyle,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (data.remainingBudget >= 0) {
                                "Safe daily spend: ${CurrencyFormatter.format(data.safeDailySpend, c)}/day • ${DateUtilsCompat.daysRemainingInMonth(data.selectedMonth)} days left"
                            } else {
                                "Over monthly cap by ${CurrencyFormatter.format(-data.remainingBudget, c)}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.onNavyMuted
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onAddEntry,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ext.emerald,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.testTag("dashboard_add_entry_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.add_transaction))
                            }
                            OutlinedButton(
                                onClick = { onNavigate(AppRoute.ANALYTICS) },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) {
                                Text("Analytics")
                            }
                        }
                    }
                }
            }

            if (data.budgets.isEmpty() && data.goals.isEmpty() && data.bills.isEmpty() && data.transactions.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Welcome to Pocket Pilot",
                        description = "Add your first income/expense entry or load starter campus budgets, goals, bills, and a savings streak in one tap.",
                        icon = Icons.Filled.AccountBalanceWallet,
                        actionLabel = stringResource(R.string.load_starter_setup),
                        onAction = onLoadStarter,
                        testTag = "load_starter_button"
                    )
                }
            }

            // KPI grid
            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        KpiStatCard(
                            label = "Income",
                            value = CurrencyFormatter.format(data.monthIncome, c),
                            subtitle = "${data.monthTransactions.count { it.txType == "INCOME" }} inflows",
                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                            iconTint = ext.emerald,
                            iconBg = ext.emeraldContainer,
                            valueColor = ext.emerald,
                            modifier = Modifier.weight(1f)
                        )
                        KpiStatCard(
                            label = "Expenses",
                            value = CurrencyFormatter.format(data.monthExpense, c),
                            subtitle = "${data.monthTransactions.count { it.txType == "EXPENSE" }} outflows",
                            icon = Icons.AutoMirrored.Filled.TrendingDown,
                            iconTint = ext.danger,
                            iconBg = ext.dangerContainer,
                            modifier = Modifier.weight(1f)
                        )
                        KpiStatCard(
                            label = "Goal Saved",
                            value = CurrencyFormatter.format(data.totalGoalSaved, c),
                            subtitle = "${data.goals.size} active goals",
                            icon = Icons.Filled.Savings,
                            iconTint = ext.aiBlue,
                            iconBg = ext.aiContainer,
                            modifier = Modifier.weight(1f)
                        )
                        KpiStatCard(
                            label = "Bills Due",
                            value = CurrencyFormatter.format(data.upcomingBillsTotal, c),
                            subtitle = "${data.unpaidBillsCount} unpaid this month",
                            icon = Icons.Filled.CalendarMonth,
                            iconTint = ext.warning,
                            iconBg = ext.warningContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            KpiStatCard(
                                label = "Income",
                                value = CurrencyFormatter.format(data.monthIncome, c),
                                subtitle = "${data.monthTransactions.count { it.txType == "INCOME" }} inflows",
                                icon = Icons.AutoMirrored.Filled.TrendingUp,
                                iconTint = ext.emerald,
                                iconBg = ext.emeraldContainer,
                                valueColor = ext.emerald,
                                modifier = Modifier.weight(1f)
                            )
                            KpiStatCard(
                                label = "Expenses",
                                value = CurrencyFormatter.format(data.monthExpense, c),
                                subtitle = "${data.monthTransactions.count { it.txType == "EXPENSE" }} outflows",
                                icon = Icons.AutoMirrored.Filled.TrendingDown,
                                iconTint = ext.danger,
                                iconBg = ext.dangerContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            KpiStatCard(
                                label = "Goal Saved",
                                value = CurrencyFormatter.format(data.totalGoalSaved, c),
                                subtitle = "${data.goals.size} active goals",
                                icon = Icons.Filled.Savings,
                                iconTint = ext.aiBlue,
                                iconBg = ext.aiContainer,
                                modifier = Modifier.weight(1f)
                            )
                            KpiStatCard(
                                label = "Bills Due",
                                value = CurrencyFormatter.format(data.upcomingBillsTotal, c),
                                subtitle = "${data.unpaidBillsCount} unpaid",
                                icon = Icons.Filled.CalendarMonth,
                                iconTint = ext.warning,
                                iconBg = ext.warningContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // PocketPilot AI Insight Card
            item {
                PocketPilotAiCard(
                    state = aiInsightState,
                    onGenerate = onRefreshAi
                )
            }

            // Chart & Monthly Budget utilization
            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        SectionCard(modifier = Modifier.weight(1.4f)) {
                            IncomeExpenseBarChart(
                                series = data.sixMonthSeries,
                                currency = c
                            )
                        }
                        SectionCard(modifier = Modifier.weight(1f)) {
                            BudgetUtilizationBody(
                                data = data,
                                budgetPct = budgetPct,
                                budgetLabel = budgetLabel,
                                statusColor = budgetStatusColor,
                                statusBg = budgetStatusBg,
                                onManageBudgets = { onNavigate(AppRoute.BUDGETS) }
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionCard {
                            BudgetUtilizationBody(
                                data = data,
                                budgetPct = budgetPct,
                                budgetLabel = budgetLabel,
                                statusColor = budgetStatusColor,
                                statusBg = budgetStatusBg,
                                onManageBudgets = { onNavigate(AppRoute.BUDGETS) }
                            )
                        }
                        SectionCard {
                            IncomeExpenseBarChart(
                                series = data.sixMonthSeries,
                                currency = c
                            )
                        }
                    }
                }
            }

            // Recent Transactions
            item {
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Transactions",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        TextButton(
                            onClick = { onNavigate(AppRoute.TRANSACTIONS) },
                            modifier = Modifier.testTag("view_all_tx_button")
                        ) {
                            Text("View all")
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    val recent = data.monthTransactions.take(5)
                    if (recent.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = stringResource(R.string.empty_transactions),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        recent.forEachIndexed { idx, tx ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onEditTransaction(tx) }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CategoryIconBadge(category = tx.category)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tx.description,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${tx.category} • ${DateUtilsCompat.displayShortDate(tx.date)} • ${tx.method}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                Text(
                                    text = CurrencyFormatter.format(
                                        if (tx.txType == "INCOME") tx.amount else -tx.amount,
                                        c,
                                        showSign = true
                                    ),
                                    style = CurrencyListStyle,
                                    color = if (tx.txType == "INCOME") ext.emerald else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (idx != recent.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }

            // Quick shortcut to Challenges
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ext.emeraldContainer,
                    onClick = { onNavigate(AppRoute.CHALLENGES) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_challenges_shortcut")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = ext.emerald,
                                modifier = Modifier.size(28.dp)
                            )
                            Column {
                                Text(
                                    text = "Savings Challenges • ${data.profile?.xp ?: 0} XP",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ext.onEmeraldContainer
                                )
                                Text(
                                    text = "${data.challenges.size} active streaks waiting for today's check-in",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.onEmeraldContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open challenges",
                            tint = ext.onEmeraldContainer
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun BudgetUtilizationBody(
    data: FinanceDashboardData,
    budgetPct: Int,
    budgetLabel: String,
    statusColor: Color,
    statusBg: Color,
    onManageBudgets: () -> Unit
) {
    val c = data.currency
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Monthly Budget",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        StatusPill(text = budgetLabel, containerColor = statusBg, contentColor = statusColor)
    }
    Spacer(modifier = Modifier.height(10.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = "${CurrencyFormatter.format(data.monthExpense, c)} / ${CurrencyFormatter.format(data.overallBudgetCap, c)}",
            style = CurrencyListStyle,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "$budgetPct%",
            style = MaterialTheme.typography.titleSmall,
            color = statusColor
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
    HorizontalProgressTrack(
        progress = data.budgetUsedRatio,
        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        fillColor = statusColor,
        heightDp = 10
    )
    Spacer(modifier = Modifier.height(12.dp))
    val topCats = data.categoryBreakdowns.filter { it.spent > 0 }.take(3)
    if (topCats.isEmpty()) {
        Text(
            text = "Log expenses to see your top spending categories here.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    } else {
        topCats.forEach { cat ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = cat.category,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = CurrencyFormatter.format(cat.spent, c),
                    style = CurrencyListStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
    Spacer(modifier = Modifier.height(6.dp))
    TextButton(
        onClick = onManageBudgets,
        modifier = Modifier.testTag("manage_budgets_button")
    ) {
        Text("Manage category caps")
        Spacer(Modifier.width(4.dp))
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
    }
}
