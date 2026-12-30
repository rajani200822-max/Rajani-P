package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.CurrencyFormatter
import com.example.core.DateUtilsCompat
import com.example.data.model.AppCategories
import com.example.data.model.TransactionItem

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TransactionDialog(
    currency: String,
    existing: TransactionItem? = null,
    defaultDate: String = DateUtilsCompat.todayIso(),
    onDismiss: () -> Unit,
    onSave: (
        description: String,
        category: String,
        amount: Double,
        txType: String,
        method: String,
        date: String,
        note: String
    ) -> Unit
) {
    var txType by remember(existing) { mutableStateOf(existing?.txType ?: "EXPENSE") }
    var description by remember(existing) { mutableStateOf(existing?.description ?: "") }
    var amountText by remember(existing) {
        mutableStateOf(
            if (existing != null && existing.amount > 0) {
                if (existing.amount % 1.0 == 0.0) existing.amount.toLong().toString()
                else existing.amount.toString()
            } else ""
        )
    }
    var category by remember(existing) { mutableStateOf(existing?.category ?: "Canteen") }
    var method by remember(existing) { mutableStateOf(existing?.method ?: "UPI") }
    var date by remember(existing) { mutableStateOf(existing?.date?.ifBlank { defaultDate } ?: defaultDate) }
    var note by remember(existing) { mutableStateOf(existing?.note ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = if (existing == null) "Add Entry" else "Edit Entry",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf("EXPENSE" to "Expense", "INCOME" to "Income").forEachIndexed { idx, (code, label) ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2),
                            onClick = {
                                txType = code
                                if (code == "INCOME") category = "Income"
                                else if (category == "Income") category = "Canteen"
                            },
                            selected = txType == code,
                            modifier = Modifier.testTag("tx_type_${code.lowercase()}")
                        ) {
                            Text(label)
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; errorText = null },
                    label = { Text("Description") },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tx_description_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it; errorText = null },
                        label = { Text("Amount (${CurrencyFormatter.symbolFor(currency)})") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tx_amount_input")
                    )
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it; errorText = null },
                        label = { Text("Date (YYYY-MM-DD)") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tx_date_input")
                    )
                }

                if (txType == "EXPENSE") {
                    Text("Category", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AppCategories.EXPENSE.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }
                }

                Text("Payment Method", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AppCategories.PAYMENT_METHODS.forEach { m ->
                        FilterChip(
                            selected = method == m,
                            onClick = { method = m },
                            label = { Text(m, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    maxLines = 2,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorText != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = errorText.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    when {
                        description.isBlank() -> errorText = "Please enter a short description."
                        amount == null || amount <= 0.0 -> errorText = "Enter an amount greater than 0."
                        !DateUtilsCompat.isValidIsoDate(date) -> errorText = "Use YYYY-MM-DD format for date."
                        else -> onSave(description, category, amount, txType, method, date, note)
                    }
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.testTag("tx_save_button")
            ) {
                Text(if (existing == null) "Save" else "Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
