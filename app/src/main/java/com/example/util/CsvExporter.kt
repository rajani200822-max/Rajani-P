package com.example.util

import android.content.Context
import android.content.Intent
import com.example.data.model.TransactionItem

object CsvExporter {
    fun shareTransactionsCsv(context: Context, transactions: List<TransactionItem>, monthLabel: String) {
        val csv = buildString {
            appendLine("Date,Description,Category,Type,Method,Amount,Note")
            transactions.forEach { tx ->
                appendLine(
                    listOf(
                        tx.date,
                        escape(tx.description),
                        escape(tx.category),
                        tx.txType,
                        tx.method,
                        String.format(java.util.Locale.US, "%.2f", tx.amount),
                        escape(tx.note)
                    ).joinToString(",")
                )
            }
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "Pocket Pilot Transactions - $monthLabel")
            putExtra(Intent.EXTRA_TEXT, csv)
        }
        context.startActivity(Intent.createChooser(intent, "Export Transactions CSV"))
    }

    private fun escape(value: String): String {
        val sanitized = value.replace("\"", "\"\"")
        return "\"$sanitized\""
    }
}
