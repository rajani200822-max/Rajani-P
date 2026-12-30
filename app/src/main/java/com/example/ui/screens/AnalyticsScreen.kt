package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.CurrencyFormatter
import com.example.data.model.AiInsightSummary
import com.example.data.model.UiState
import com.example.ui.components.HorizontalProgressTrack
import com.example.ui.components.IncomeExpenseBarChart
import com.example.ui.components.KpiStatCard
import com.example.ui.components.PocketPilotAiCard
import com.example.ui.components.SectionCard
import com.example.ui.theme.CurrencyListStyle
import com.example.ui.theme.PocketPilotThemeTokens
import com.example.viewmodel.FinanceDashboardData

@Composable
fun AnalyticsScreen(
    data: FinanceDashboardData,
    aiInsightState: UiState<AiInsightSummary>?,
    coachAnswerState: UiState<String>?,
    onRefreshAi: () -> Unit,
    onAskCoach: (String) -> Unit
) {
    val ext = PocketPilotThemeTokens.colors
    val c = data.currency
    var periodIndex by remember { mutableIntStateOf(0) } // 0 = Monthly, 1 = Yearly
    var question by remember { mutableStateOf("") }

    val shownIncome = if (periodIndex == 0) data.monthIncome else data.yearlyIncome
    val shownExpense = if (periodIndex == 0) data.monthExpense else data.yearlyExpense
    val savingsRate = if (shownIncome > 0) (((shownIncome - shownExpense) / shownIncome) * 100).toInt() else 0

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(modifier = Modifier.height(2.dp)) }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Monthly", "Yearly").forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = periodIndex == idx,
                        onClick = { periodIndex = idx },
                        shape = SegmentedButtonDefaults.itemShape(idx, 2),
                        modifier = Modifier.testTag("analytics_period_${label.lowercase()}")
                    ) {
                        Text(label)
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiStatCard(
                    label = if (periodIndex == 0) "Month Income" else "Year Income",
                    value = CurrencyFormatter.format(shownIncome, c),
                    subtitle = "Savings rate: $savingsRate%",
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    iconTint = ext.emerald,
                    iconBg = ext.emeraldContainer,
                    valueColor = ext.emerald,
                    modifier = Modifier.weight(1f)
                )
                KpiStatCard(
                    label = if (periodIndex == 0) "Month Expense" else "Year Expense",
                    value = CurrencyFormatter.format(shownExpense, c),
                    subtitle = if (shownIncome >= shownExpense) "Cash flow positive" else "Deficit alert",
                    icon = Icons.AutoMirrored.Filled.TrendingDown,
                    iconTint = ext.danger,
                    iconBg = ext.dangerContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            SectionCard {
                IncomeExpenseBarChart(
                    series = data.sixMonthSeries,
                    currency = c
                )
            }
        }

        item {
            SectionCard {
                Text("Category Breakdown", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(10.dp))
                val active = data.categoryBreakdowns.filter { it.spent > 0 }
                if (active.isEmpty()) {
                    Text(
                        text = "No expense categories recorded for this month yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    active.forEach { cat ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(cat.category, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${CurrencyFormatter.format(cat.spent, c)} (${(cat.shareOfTotal * 100).toInt()}%)",
                                style = CurrencyListStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        HorizontalProgressTrack(
                            progress = cat.shareOfTotal,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            fillColor = if (cat.limit > 0 && cat.spent > cat.limit) ext.danger else MaterialTheme.colorScheme.primary,
                            heightDp = 7
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }

        item {
            PocketPilotAiCard(
                state = aiInsightState,
                onGenerate = onRefreshAi
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.aiBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = ext.aiBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Text("Ask PocketPilot AI", style = MaterialTheme.typography.titleMedium)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = question,
                            onValueChange = { question = it },
                            placeholder = { Text(stringResource(R.string.ai_ask_hint)) },
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("ai_question_input")
                        )
                        Button(
                            onClick = {
                                if (question.isNotBlank()) {
                                    onAskCoach(question)
                                }
                            },
                            enabled = question.isNotBlank() && coachAnswerState !is UiState.Loading,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ext.aiBlue),
                            modifier = Modifier.testTag("ai_ask_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send question", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.ai_send))
                        }
                    }

                    when (coachAnswerState) {
                        null -> {}
                        is UiState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = ext.aiBlue)
                                Text("Thinking...", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        is UiState.Error -> {
                            Text(
                                text = coachAnswerState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.danger
                            )
                        }
                        is UiState.Success -> {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ext.aiContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = coachAnswerState.data,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ext.onAiContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}
