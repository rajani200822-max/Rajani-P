package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.CurrencyFormatter
import com.example.core.DateUtilsCompat
import com.example.data.model.AppCategories
import com.example.data.model.RecurringBill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FeaturedNavyCard
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.CurrencyHeroStyle
import com.example.ui.theme.CurrencyListStyle
import com.example.ui.theme.PocketPilotThemeTokens
import com.example.viewmodel.FinanceDashboardData

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarBillsScreen(
    data: FinanceDashboardData,
    onAddBill: (title: String, amount: Double, dueDay: Int, frequency: String, category: String) -> Unit,
    onTogglePaid: (RecurringBill, String) -> Unit,
    onDeleteBill: (String) -> Unit
) {
    val ext = PocketPilotThemeTokens.colors
    val c = data.currency
    var selectedDay by remember(data.selectedMonth) { mutableIntStateOf(DateUtilsCompat.dayOfMonth(DateUtilsCompat.todayIso()).coerceAtMost(DateUtilsCompat.daysInMonth(data.selectedMonth))) }
    var showAddBill by remember { mutableStateOf(false) }

    val daysInMonth = remember(data.selectedMonth) { DateUtilsCompat.daysInMonth(data.selectedMonth) }
    val firstOffset = remember(data.selectedMonth) { DateUtilsCompat.firstDayOfWeekOffset(data.selectedMonth) }

    val billsByDay = remember(data.bills, daysInMonth) {
        data.bills.groupBy { it.dueDay.coerceIn(1, daysInMonth) }
    }
    val txByDay = remember(data.monthTransactions) {
        data.monthTransactions.groupBy { DateUtilsCompat.dayOfMonth(it.date) }
    }

    val selectedDayBills = billsByDay[selectedDay].orEmpty()
    val selectedDayTxs = txByDay[selectedDay].orEmpty()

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
                            text = "Unpaid Bills • ${DateUtilsCompat.monthDisplayShort(data.selectedMonth)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.onNavyMuted
                        )
                        StatusPill(
                            text = "${data.unpaidBillsCount} due",
                            containerColor = Color.White.copy(alpha = 0.14f),
                            contentColor = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = CurrencyFormatter.format(data.upcomingBillsTotal, c),
                        style = CurrencyHeroStyle,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showAddBill = true },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ext.emerald, contentColor = Color.White),
                        modifier = Modifier.testTag("add_bill_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Recurring Bill")
                    }
                }
            }
        }

        // Monthly Calendar Grid
        item {
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = DateUtilsCompat.monthDisplayFull(data.selectedMonth),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        DotLegend(ext.danger, "Due")
                        DotLegend(ext.emerald, "Paid/In")
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                        Text(
                            text = d,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                val totalCells = firstOffset + daysInMonth
                val rows = (totalCells + 6) / 7
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (row in 0 until rows) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (col in 0 until 7) {
                                val cellIndex = row * 7 + col
                                val dayNum = cellIndex - firstOffset + 1
                                if (dayNum !in 1..daysInMonth) {
                                    Spacer(modifier = Modifier.weight(1f))
                                } else {
                                    val isSelected = dayNum == selectedDay
                                    val dayBills = billsByDay[dayNum].orEmpty()
                                    val hasUnpaid = dayBills.any { it.paidMonth != data.selectedMonth }
                                    val hasPaid = dayBills.any { it.paidMonth == data.selectedMonth }
                                    val hasIncome = txByDay[dayNum].orEmpty().any { it.txType == "INCOME" }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when {
                                                    isSelected -> MaterialTheme.colorScheme.primary
                                                    hasUnpaid -> ext.dangerContainer.copy(alpha = 0.5f)
                                                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                                                }
                                            )
                                            .clickable { selectedDay = dayNum },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = dayNum.toString(),
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                            )
                                            if (hasUnpaid || hasPaid || hasIncome) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    if (hasUnpaid) {
                                                        Box(Modifier.size(5.dp).clip(CircleShape).background(if (isSelected) Color.White else ext.danger))
                                                    }
                                                    if (hasPaid || hasIncome) {
                                                        Box(Modifier.size(5.dp).clip(CircleShape).background(if (isSelected) Color(0xFF6EE7B7) else ext.emerald))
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
            }
        }

        // Selected Day Summary
        item {
            SectionCard {
                Text(
                    text = "Day $selectedDay • ${DateUtilsCompat.monthDisplayShort(data.selectedMonth)}",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                if (selectedDayBills.isEmpty() && selectedDayTxs.isEmpty()) {
                    Text(
                        text = "No bills due or entries logged on this day.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    selectedDayBills.forEach { bill ->
                        val paid = bill.paidMonth == data.selectedMonth
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(bill.title, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${CurrencyFormatter.format(bill.amount, c)} (${if (paid) "Paid" else "Due"})",
                                style = CurrencyListStyle,
                                color = if (paid) ext.emerald else ext.danger
                            )
                        }
                    }
                    selectedDayTxs.forEach { tx ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(tx.description, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                CurrencyFormatter.format(if (tx.txType == "INCOME") tx.amount else -tx.amount, c, showSign = true),
                                style = CurrencyListStyle,
                                color = if (tx.txType == "INCOME") ext.emerald else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "All Recurring Bills",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (data.bills.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No recurring bills yet",
                    description = stringResource(R.string.empty_bills),
                    icon = Icons.Filled.CalendarMonth,
                    actionLabel = "Add Bill",
                    onAction = { showAddBill = true },
                    testTag = "empty_add_bill_button"
                )
            }
        } else {
            items(data.bills.sortedBy { it.dueDay }, key = { it.id }) { bill ->
                val isPaid = bill.paidMonth == data.selectedMonth
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onTogglePaid(bill, data.selectedMonth) },
                            modifier = Modifier.testTag("bill_toggle_${bill.id}")
                        ) {
                            Icon(
                                imageVector = if (isPaid) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                                contentDescription = if (isPaid) "Mark bill unpaid" else "Mark bill paid",
                                tint = if (isPaid) ext.emerald else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bill.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Due day ${bill.dueDay} • ${bill.frequency} • ${bill.category}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = CurrencyFormatter.format(bill.amount, c),
                                style = CurrencyListStyle
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            StatusPill(
                                text = if (isPaid) "Paid" else "Due",
                                containerColor = if (isPaid) ext.emeraldContainer else ext.dangerContainer,
                                contentColor = if (isPaid) ext.emerald else ext.danger
                            )
                        }
                        IconButton(
                            onClick = { onDeleteBill(bill.id) },
                            modifier = Modifier.testTag("bill_delete_${bill.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete bill",
                                tint = ext.danger,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }

    if (showAddBill) {
        var title by remember { mutableStateOf("") }
        var amountText by remember { mutableStateOf("") }
        var dueDayText by remember { mutableStateOf("15") }
        var frequency by remember { mutableStateOf("Monthly") }
        var category by remember { mutableStateOf("Subscriptions") }
        var err by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddBill = false },
            shape = RoundedCornerShape(16.dp),
            title = { Text("Add Recurring Bill") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; err = null },
                        label = { Text("Bill name") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("bill_title_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { amountText = it; err = null },
                            label = { Text("Amount (${CurrencyFormatter.symbolFor(c)})") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("bill_amount_input")
                        )
                        OutlinedTextField(
                            value = dueDayText,
                            onValueChange = { dueDayText = it; err = null },
                            label = { Text("Due day (1-31)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text("Frequency", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppCategories.BILL_FREQUENCIES.forEach { freq ->
                            FilterChip(
                                selected = frequency == freq,
                                onClick = { frequency = freq },
                                label = { Text(freq) }
                            )
                        }
                    }
                    Text("Category", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppCategories.EXPENSE.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }
                    if (err != null) {
                        Text(err.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val a = amountText.toDoubleOrNull()
                        val d = dueDayText.toIntOrNull()
                        when {
                            title.isBlank() -> err = "Enter a bill title."
                            a == null || a <= 0 -> err = "Amount must be greater than 0."
                            d == null || d !in 1..31 -> err = "Due day must be between 1 and 31."
                            else -> {
                                onAddBill(title, a, d, frequency, category)
                                showAddBill = false
                            }
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("bill_save_button")
                ) { Text("Save Bill") }
            },
            dismissButton = { TextButton(onClick = { showAddBill = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun DotLegend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
