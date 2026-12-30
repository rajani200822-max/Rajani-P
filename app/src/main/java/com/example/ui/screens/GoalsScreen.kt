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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.CurrencyFormatter
import com.example.data.model.SavingsGoal
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FeaturedNavyCard
import com.example.ui.components.HorizontalProgressTrack
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.CurrencyHeroStyle
import com.example.ui.theme.CurrencyListStyle
import com.example.ui.theme.PocketPilotThemeTokens
import com.example.viewmodel.FinanceDashboardData

@Composable
fun GoalsScreen(
    data: FinanceDashboardData,
    onAddGoal: (title: String, target: Double, saved: Double, targetDate: String) -> Unit,
    onContribute: (SavingsGoal, Double) -> Unit,
    onDeleteGoal: (String) -> Unit
) {
    val ext = PocketPilotThemeTokens.colors
    val c = data.currency
    var showCreate by remember { mutableStateOf(false) }
    var contributeGoal by remember { mutableStateOf<SavingsGoal?>(null) }

    val overallRatio = if (data.totalGoalTarget > 0) (data.totalGoalSaved / data.totalGoalTarget).toFloat() else 0f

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
                            text = "Total Savings Goals",
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.onNavyMuted
                        )
                        StatusPill(
                            text = "${(overallRatio * 100).toInt()}% funded",
                            containerColor = Color.White.copy(alpha = 0.14f),
                            contentColor = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${CurrencyFormatter.format(data.totalGoalSaved, c)} / ${CurrencyFormatter.format(data.totalGoalTarget, c)}",
                        style = CurrencyHeroStyle,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalProgressTrack(
                        progress = overallRatio,
                        trackColor = Color.White.copy(alpha = 0.2f),
                        fillColor = ext.emerald,
                        heightDp = 10
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { showCreate = true },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ext.emerald, contentColor = Color.White),
                        modifier = Modifier.testTag("create_goal_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("New Goal")
                    }
                }
            }
        }

        if (data.goals.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Set your first savings target",
                    description = stringResource(R.string.empty_goals),
                    icon = Icons.Filled.Savings,
                    actionLabel = "Create Goal",
                    onAction = { showCreate = true },
                    testTag = "empty_create_goal_button"
                )
            }
        } else {
            items(data.goals, key = { it.id }) { goal ->
                val ratio = if (goal.targetAmount > 0) (goal.savedAmount / goal.targetAmount).toFloat() else 0f
                val done = ratio >= 1f
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = goal.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (goal.targetDate.isNotBlank()) "Target: ${goal.targetDate}" else "Flexible deadline",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(
                            text = if (done) "Reached" else "${(ratio * 100).toInt()}%",
                            containerColor = if (done) ext.emeraldContainer else ext.aiContainer,
                            contentColor = if (done) ext.emerald else ext.aiBlue
                        )
                        IconButton(
                            onClick = { onDeleteGoal(goal.id) },
                            modifier = Modifier.testTag("delete_goal_${goal.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete goal",
                                modifier = Modifier.size(18.dp),
                                tint = ext.danger
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = CurrencyFormatter.format(goal.savedAmount, c),
                            style = CurrencyListStyle,
                            color = ext.emerald
                        )
                        Text(
                            text = "of ${CurrencyFormatter.format(goal.targetAmount, c)}",
                            style = CurrencyListStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalProgressTrack(
                        progress = ratio,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        fillColor = ext.emerald,
                        heightDp = 9
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onContribute(goal, 500.0) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("quick_save_${goal.id}")
                        ) {
                            Text("+${CurrencyFormatter.format(500.0, c)}")
                        }
                        Button(
                            onClick = { contributeGoal = goal },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Contribute")
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }

    if (showCreate) {
        var title by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("") }
        var initial by remember { mutableStateOf("0") }
        var date by remember { mutableStateOf("") }
        var err by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showCreate = false },
            shape = RoundedCornerShape(16.dp),
            title = { Text("Create Savings Goal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; err = null },
                        label = { Text("Goal name") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("goal_title_input")
                    )
                    OutlinedTextField(
                        value = target,
                        onValueChange = { target = it; err = null },
                        label = { Text("Target amount (${CurrencyFormatter.symbolFor(c)})") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("goal_target_input")
                    )
                    OutlinedTextField(
                        value = initial,
                        onValueChange = { initial = it },
                        label = { Text("Already saved") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Target date (optional, YYYY-MM-DD)") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (err != null) {
                        Text(err.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val t = target.toDoubleOrNull()
                        val s = initial.toDoubleOrNull() ?: 0.0
                        when {
                            title.isBlank() -> err = "Enter a goal name."
                            t == null || t <= 0 -> err = "Target must be greater than 0."
                            else -> {
                                onAddGoal(title, t, s, date)
                                showCreate = false
                            }
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("goal_save_button")
                ) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } }
        )
    }

    contributeGoal?.let { goal ->
        var amountText by remember(goal) { mutableStateOf("") }
        var err by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { contributeGoal = null },
            shape = RoundedCornerShape(16.dp),
            title = { Text("Add to ${goal.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it; err = null },
                        label = { Text("Amount (${CurrencyFormatter.symbolFor(c)})") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("goal_contribute_input")
                    )
                    if (err != null) {
                        Text(err.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val delta = amountText.toDoubleOrNull()
                        if (delta == null || delta <= 0) err = "Enter a positive amount."
                        else {
                            onContribute(goal, delta)
                            contributeGoal = null
                        }
                    },
                    shape = RoundedCornerShape(8.dp)
                ) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { contributeGoal = null }) { Text("Cancel") } }
        )
    }
}
