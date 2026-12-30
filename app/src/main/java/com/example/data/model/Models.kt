package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String, val retryable: Boolean = true) : UiState<Nothing>
}

object AppCategories {
    val EXPENSE = listOf(
        "Hostel",
        "Canteen",
        "Stationery",
        "Transport",
        "Entertainment",
        "Subscriptions",
        "Other"
    )
    val ALL_TX = EXPENSE + "Income"
    val PAYMENT_METHODS = listOf("UPI", "Cash", "Card", "Bank", "Other")
    val BILL_FREQUENCIES = listOf("Monthly", "Weekly", "Yearly")
    val CURRENCIES = listOf("INR", "USD", "EUR", "GBP")
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val campus: String = "",
    val currency: String = "INR",
    val monthlyBudgetCap: Double = 15000.0,
    val resetDay: Int = 1,
    val alertOverspend: Boolean = true,
    val alertBills: Boolean = true,
    val aiDigest: Boolean = true,
    val xp: Int = 0,
    val streakDays: Int = 0,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TransactionItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val description: String = "",
    val category: String = "Other",
    val amount: Double = 0.0,
    val txType: String = "EXPENSE",
    val method: String = "UPI",
    val date: String = "",
    val note: String = "",
    val autoEntry: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BudgetLimit(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "Other",
    val monthlyLimit: Double = 0.0,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavingsGoal(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val targetAmount: Double = 0.0,
    val savedAmount: Double = 0.0,
    val targetDate: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RecurringBill(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val amount: Double = 0.0,
    val dueDay: Int = 1,
    val frequency: String = "Monthly",
    val category: String = "Subscriptions",
    val paidMonth: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChallengeItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val currentProgress: Int = 0,
    val targetProgress: Int = 7,
    val rewardAmount: Double = 0.0,
    val rewardXp: Int = 100,
    val lastCheckInDate: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class MonthlySeriesPoint(
    val monthKey: String,
    val label: String,
    val income: Double,
    val expense: Double
)

data class CategoryBreakdown(
    val category: String,
    val spent: Double,
    val limit: Double,
    val shareOfTotal: Float
)

data class AiInsightSummary(
    val headline: String,
    val recommendation: String,
    val highlightTag: String
)

enum class AppRoute(val title: String, val shortLabel: String) {
    DASHBOARD("Dashboard", "Home"),
    TRANSACTIONS("Transactions", "Ledger"),
    BUDGETS("Budgets", "Budgets"),
    GOALS("Savings Goals", "Goals"),
    CALENDAR("Calendar & Bills", "Calendar"),
    CHALLENGES("Challenges", "Streaks"),
    ANALYTICS("Analytics", "Analytics"),
    SETTINGS("Settings", "Settings")
}
