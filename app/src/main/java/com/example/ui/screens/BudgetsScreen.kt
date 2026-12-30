package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.CurrencyFormatter
import com.example.data.model.CategoryBreakdown
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.FeaturedNavyCard
import com.example.ui.components.HorizontalProgressTrack
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.CurrencyHeroStyle
import com.example.ui.theme.CurrencyListStyle
import com.example.ui.theme.PocketPilotThemeTokens
import com.example.viewmodel.FinanceDashboardData

@Composable
fun BudgetsScreen(
    data: FinanceDashboardData,
    onSaveCategoryLimit: (category: String, monthlyLimit: Double) -> Unit,
    onLoadStarter: () -> Unit
) {
    val ext = PocketPilotThemeTokens.colors
    val c = data.currency
    var editingCategory by remember { mutableStateOf<CategoryBreakdown?>(null) }

    val overCategories = data.categoryBreakdowns.filter { it.limit > 0 && it.spent > it.limit }
    val heroFillColor = when {
        data.budgetUsedRatio > 1f -> ext.danger
        data.budgetUsedRatio >= 0.8f -> ext.warning
        else -> ext.emerald
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(modifier = Modifier.height(2.dp)) }

        item {
            FeaturedNavyCard {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Overall Monthly Budget",
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.onNavyMuted
                        )
                        StatusPill(
                            text = "${(data.budgetUsedRatio * 100).toInt()}% used",
                            containerColor = Color.White.copy(alpha = 0.14f),
                            contentColor = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${CurrencyFormatter.format(data.monthExpense, c)} / ${CurrencyFormatter.format(data.overallBudgetCap, c)}",
                        style = CurrencyHeroStyle,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalProgressTrack(
                        progress = data.budgetUsedRatio,
                        trackColor = Color.White.copy(alpha = 0.2f),
                        fillColor = heroFillColor,
                        heightDp = 10
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (data.remainingBudget >= 0)
                            "${CurrencyFormatter.format(data.remainingBudget, c)} remaining • Edit overall cap in Settings"
                        else
                            "Exceeded monthly cap by ${CurrencyFormatter.format(-data.remainingBudget, c)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.onNavyMuted
                    )
                }
            }
        }

        if (overCategories.isNotEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ext.warningContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = "Budget warning",
                            tint = ext.warning
                        )
                        Text(
                            text = "Over limit in ${overCategories.joinToString { it.category }}. Adjust category caps or cut discretionary spending this week.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.onWarningContainer
                        )
                    }
                }
            }
        }

        if (data.budgets.isEmpty()) {
            item {
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "No category caps set yet",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Tap edit on any row below, or apply starter campus limits.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = onLoadStarter,
                            modifier = Modifier.testTag("budgets_starter_button")
                        ) {
                            Text("Apply starter")
                        }
                    }
                }
            }
        }

        items(data.categoryBreakdowns, key = { it.category }) { item ->
            val ratio = if (item.limit > 0) (item.spent / item.limit).toFloat() else 0f
            val statusColor = when {
                item.limit <= 0 -> MaterialTheme.colorScheme.primary
                ratio > 1f -> ext.danger
                ratio >= 0.8f -> ext.warning
                else -> ext.emerald
            }
            val statusBg = when {
                item.limit <= 0 -> MaterialTheme.colorScheme.surfaceContainerHigh
                ratio > 1f -> ext.dangerContainer
                ratio >= 0.8f -> ext.warningContainer
                else -> ext.emeraldContainer
            }
            val badgeText = when {
                item.limit <= 0 -> "No limit"
                ratio > 1f -> "Over"
                ratio >= 0.8f -> "Watch"
                else -> "On Track"
            }

            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CategoryIconBadge(category = item.category)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.category,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (item.limit > 0)
                                "${CurrencyFormatter.format(item.spent, c)} of ${CurrencyFormatter.format(item.limit, c)}"
                            else
                                "Spent ${CurrencyFormatter.format(item.spent, c)} • Tap edit to cap",
                            style = CurrencyListStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusPill(text = badgeText, containerColor = statusBg, contentColor = statusColor)
                    IconButton(
                        onClick = { editingCategory = item },
                        modifier = Modifier.testTag("edit_budget_${item.category.lowercase()}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Edit ${item.category} budget",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (item.limit > 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalProgressTrack(
                        progress = ratio,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        fillColor = statusColor,
                        heightDp = 8
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }

    editingCategory?.let { cat ->
        var text by remember(cat) {
            mutableStateOf(if (cat.limit > 0) cat.limit.toLong().toString() else "")
        }
        var err by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { editingCategory = null },
            shape = RoundedCornerShape(16.dp),
            title = { Text("${cat.category} Monthly Limit") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it; err = null },
                        label = { Text("Limit (${CurrencyFormatter.symbolFor(c)})") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("budget_limit_input")
                    )
                    if (err != null) {
                        Text(err.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val v = text.toDoubleOrNull()
                        if (v == null || v < 0.0) err = "Enter a valid amount (0 or higher)."
                        else {
                            onSaveCategoryLimit(cat.category, v)
                            editingCategory = null
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("budget_limit_save")
                ) {
                    Text("Save Limit")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingCategory = null }) { Text("Cancel") }
            }
        )
    }
}
