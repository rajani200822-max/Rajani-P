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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.core.DateUtilsCompat
import com.example.data.model.ChallengeItem
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FeaturedNavyCard
import com.example.ui.components.HorizontalProgressTrack
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.CurrencyHeroStyle
import com.example.ui.theme.PocketPilotThemeTokens
import com.example.viewmodel.FinanceDashboardData

@Composable
fun ChallengesScreen(
    data: FinanceDashboardData,
    onAddChallenge: (title: String, subtitle: String, days: Int, rewardAmount: Double, rewardXp: Int) -> Unit,
    onCheckIn: (ChallengeItem) -> Unit,
    onDelete: (String) -> Unit
) {
    val ext = PocketPilotThemeTokens.colors
    val c = data.currency
    val today = remember { DateUtilsCompat.todayIso() }
    var showCreate by remember { mutableStateOf(false) }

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
                            text = "Savings Streaks & XP",
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.onNavyMuted
                        )
                        StatusPill(
                            text = "${data.profile?.streakDays ?: 0} day streak",
                            containerColor = Color.White.copy(alpha = 0.14f),
                            contentColor = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${data.profile?.xp ?: 0} XP",
                        style = CurrencyHeroStyle,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Complete daily micro-savings check-ins to build smarter money habits.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.onNavyMuted
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { showCreate = true },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ext.emerald, contentColor = Color.White),
                        modifier = Modifier.testTag("create_challenge_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("New Challenge")
                    }
                }
            }
        }

        if (data.challenges.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No active challenges",
                    description = stringResource(R.string.empty_challenges),
                    icon = Icons.Filled.LocalFireDepartment,
                    actionLabel = "Start Challenge",
                    onAction = { showCreate = true },
                    testTag = "empty_create_challenge_button"
                )
            }
        } else {
            items(data.challenges, key = { it.id }) { ch ->
                val ratio = if (ch.targetProgress > 0) ch.currentProgress.toFloat() / ch.targetProgress.toFloat() else 0f
                val completed = ch.currentProgress >= ch.targetProgress
                val checkedToday = ch.lastCheckInDate == today

                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ch.title, style = MaterialTheme.typography.titleMedium)
                            if (ch.subtitle.isNotBlank()) {
                                Text(
                                    ch.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = { onDelete(ch.id) },
                            modifier = Modifier.testTag("challenge_delete_${ch.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete challenge",
                                modifier = Modifier.size(18.dp),
                                tint = ext.danger
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${ch.currentProgress} / ${ch.targetProgress} days",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        StatusPill(
                            text = "+${ch.rewardXp} XP • Save ${CurrencyFormatter.format(ch.rewardAmount, c)}",
                            containerColor = ext.emeraldContainer,
                            contentColor = ext.onEmeraldContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalProgressTrack(
                        progress = ratio,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        fillColor = ext.emerald,
                        heightDp = 9
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onCheckIn(ch) },
                        enabled = !completed && !checkedToday,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("challenge_checkin_${ch.id}")
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            when {
                                completed -> "Completed"
                                checkedToday -> "Checked in today"
                                else -> "Check in today"
                            }
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }

    if (showCreate) {
        var title by remember { mutableStateOf("") }
        var subtitle by remember { mutableStateOf("") }
        var daysText by remember { mutableStateOf("7") }
        var saveText by remember { mutableStateOf("500") }
        var xpText by remember { mutableStateOf("150") }
        var err by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showCreate = false },
            shape = RoundedCornerShape(16.dp),
            title = { Text("Start Savings Challenge") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; err = null },
                        label = { Text("Challenge title") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("challenge_title_input")
                    )
                    OutlinedTextField(
                        value = subtitle,
                        onValueChange = { subtitle = it },
                        label = { Text("Short rule (optional)") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = daysText,
                            onValueChange = { daysText = it; err = null },
                            label = { Text("Days") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = saveText,
                            onValueChange = { saveText = it },
                            label = { Text("Est. save") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = xpText,
                            onValueChange = { xpText = it },
                            label = { Text("XP") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (err != null) {
                        Text(err.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val d = daysText.toIntOrNull()
                        val s = saveText.toDoubleOrNull() ?: 0.0
                        val x = xpText.toIntOrNull() ?: 100
                        when {
                            title.isBlank() -> err = "Enter a challenge title."
                            d == null || d < 1 -> err = "Target days must be at least 1."
                            else -> {
                                onAddChallenge(title, subtitle, d, s, x)
                                showCreate = false
                            }
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("challenge_save_button")
                ) { Text("Start") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } }
        )
    }
}
