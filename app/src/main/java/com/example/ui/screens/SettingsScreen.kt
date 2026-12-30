package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.CurrencyFormatter
import com.example.data.model.AppCategories
import com.example.ui.components.FeaturedNavyCard
import com.example.ui.components.SectionCard
import com.example.ui.theme.PocketPilotThemeTokens
import com.example.viewmodel.FinanceDashboardData

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    data: FinanceDashboardData,
    userEmail: String,
    isBusy: Boolean,
    onSaveProfile: (
        displayName: String,
        campus: String,
        currency: String,
        monthlyBudgetCap: Double,
        resetDay: Int,
        alertOverspend: Boolean,
        alertBills: Boolean,
        aiDigest: Boolean
    ) -> Unit,
    onSignOut: () -> Unit
) {
    val ext = PocketPilotThemeTokens.colors
    val profile = data.profile

    var displayName by remember(profile?.displayName) { mutableStateOf(profile?.displayName.orEmpty()) }
    var campus by remember(profile?.campus) { mutableStateOf(profile?.campus.orEmpty()) }
    var currency by remember(profile?.currency) { mutableStateOf(profile?.currency ?: "INR") }
    var capText by remember(profile?.monthlyBudgetCap) {
        mutableStateOf((profile?.monthlyBudgetCap ?: 15000.0).toLong().toString())
    }
    var resetDayText by remember(profile?.resetDay) {
        mutableStateOf((profile?.resetDay ?: 1).toString())
    }
    var alertOverspend by remember(profile?.alertOverspend) { mutableStateOf(profile?.alertOverspend ?: true) }
    var alertBills by remember(profile?.alertBills) { mutableStateOf(profile?.alertBills ?: true) }
    var aiDigest by remember(profile?.aiDigest) { mutableStateOf(profile?.aiDigest ?: true) }

    val initials = displayName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "PP" }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(modifier = Modifier.height(2.dp)) }

        item {
            FeaturedNavyCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(56.dp).clip(CircleShape),
                        color = ext.emerald
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                        }
                    }
                    Column {
                        Text(
                            text = displayName.ifBlank { "Student Account" },
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = userEmail.ifBlank { profile?.email.orEmpty() },
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.onNavyMuted
                        )
                        Text(
                            text = "${profile?.xp ?: 0} XP • ${profile?.streakDays ?: 0} day streak",
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.emerald
                        )
                    }
                }
            }
        }

        item {
            SectionCard {
                Text("Profile & Budget Preferences", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Full name") },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("settings_name_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = campus,
                    onValueChange = { campus = it },
                    label = { Text("Campus / Hostel") },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("settings_campus_input")
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("Currency", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppCategories.CURRENCIES.forEach { code ->
                        FilterChip(
                            selected = currency == code,
                            onClick = { currency = code },
                            label = { Text("$code (${CurrencyFormatter.symbolFor(code)})") },
                            modifier = Modifier.testTag("settings_currency_${code.lowercase()}")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = capText,
                        onValueChange = { capText = it },
                        label = { Text("Monthly Cap (${CurrencyFormatter.symbolFor(currency)})") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1.4f).testTag("settings_cap_input")
                    )
                    OutlinedTextField(
                        value = resetDayText,
                        onValueChange = { resetDayText = it },
                        label = { Text("Reset Day (1-28)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            SectionCard {
                Text("Alerts & Digest", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                SwitchRow("Overspend warnings", "Highlight categories above 80% limit", alertOverspend) { alertOverspend = it }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SwitchRow("Bill reminders", "Show unpaid recurring bills on dashboard", alertBills) { alertBills = it }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SwitchRow("AI spending digest", "Enable tailored PocketPilot AI tips", aiDigest) { aiDigest = it }
            }
        }

        item {
            Button(
                onClick = {
                    val cap = capText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 15000.0
                    val day = resetDayText.toIntOrNull()?.coerceIn(1, 28) ?: 1
                    onSaveProfile(displayName, campus, currency, cap, day, alertOverspend, alertBills, aiDigest)
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("settings_save_button")
            ) {
                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Save Settings")
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ext.danger),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("settings_sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.sign_out))
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
