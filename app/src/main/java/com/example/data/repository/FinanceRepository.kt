package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.DateUtilsCompat
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.AppCategories
import com.example.data.model.BudgetLimit
import com.example.data.model.ChallengeItem
import com.example.data.model.RecurringBill
import com.example.data.model.SavingsGoal
import com.example.data.model.TransactionItem
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FinanceRepository(context: Context) {

    private val db: FirebaseFirestore =
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))

    private fun requireUserId(): String =
        Firebase.auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in to access your Pocket Pilot data.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)
    private fun txCol(uid: String) = userDoc(uid).collection("transactions")
    private fun budgetsCol(uid: String) = userDoc(uid).collection("budgets")
    private fun goalsCol(uid: String) = userDoc(uid).collection("goals")
    private fun billsCol(uid: String) = userDoc(uid).collection("bills")
    private fun challengesCol(uid: String) = userDoc(uid).collection("challenges")

    fun observeProfile(uid: String): Flow<UserProfile?> =
        userDoc(uid)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                if (error is CancellationException) throw error
                throw handleFirestoreError(error, OperationType.GET, "users/$uid")
            }

    fun observeTransactions(uid: String): Flow<List<TransactionItem>> =
        txCol(uid)
            .orderBy("date", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull {
                    it.toObject(TransactionItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
            .catch { error ->
                if (error is CancellationException) throw error
                throw handleFirestoreError(error, OperationType.LIST, "users/$uid/transactions")
            }

    fun observeBudgets(uid: String): Flow<List<BudgetLimit>> =
        budgetsCol(uid)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull {
                    it.toObject(BudgetLimit::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
            .catch { error ->
                if (error is CancellationException) throw error
                throw handleFirestoreError(error, OperationType.LIST, "users/$uid/budgets")
            }

    fun observeGoals(uid: String): Flow<List<SavingsGoal>> =
        goalsCol(uid)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull {
                    it.toObject(SavingsGoal::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
            .catch { error ->
                if (error is CancellationException) throw error
                throw handleFirestoreError(error, OperationType.LIST, "users/$uid/goals")
            }

    fun observeBills(uid: String): Flow<List<RecurringBill>> =
        billsCol(uid)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull {
                    it.toObject(RecurringBill::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
            .catch { error ->
                if (error is CancellationException) throw error
                throw handleFirestoreError(error, OperationType.LIST, "users/$uid/bills")
            }

    fun observeChallenges(uid: String): Flow<List<ChallengeItem>> =
        challengesCol(uid)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull {
                    it.toObject(ChallengeItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
            .catch { error ->
                if (error is CancellationException) throw error
                throw handleFirestoreError(error, OperationType.LIST, "users/$uid/challenges")
            }

    suspend fun ensureProfileExists(displayName: String, email: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        val ref = userDoc(uid)
        val snap = ref.get().await()
        if (!snap.exists()) {
            val data = mapOf(
                "userId" to uid,
                "displayName" to displayName.trim().take(80),
                "email" to email.trim().take(120),
                "campus" to "",
                "currency" to "INR",
                "monthlyBudgetCap" to 15000.0,
                "resetDay" to 1,
                "alertOverspend" to true,
                "alertBills" to true,
                "aiDigest" to true,
                "xp" to 0,
                "streakDays" to 0,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(data).await()
        }
    }.recoverCatching { err ->
        if (err is CancellationException) throw err
        throw handleFirestoreError(err, OperationType.CREATE, "users/${Firebase.auth.currentUser?.uid}")
    }

    suspend fun updateProfile(
        displayName: String,
        campus: String,
        currency: String,
        monthlyBudgetCap: Double,
        resetDay: Int,
        alertOverspend: Boolean,
        alertBills: Boolean,
        aiDigest: Boolean
    ): Result<Unit> = runCatching {
        val uid = requireUserId()
        val safeCurrency: String = if (currency in AppCategories.CURRENCIES) currency else "INR"
        val updates: Map<String, Any> = mapOf(
            "displayName" to displayName.trim().take(80),
            "campus" to campus.trim().take(100),
            "currency" to safeCurrency,
            "monthlyBudgetCap" to monthlyBudgetCap.coerceIn(0.0, 10_000_000.0),
            "resetDay" to resetDay.coerceIn(1, 28),
            "alertOverspend" to alertOverspend,
            "alertBills" to alertBills,
            "aiDigest" to aiDigest,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        userDoc(uid).update(updates).await()
        Unit
    }.recoverCatching { err ->
        if (err is CancellationException) throw err
        throw handleFirestoreError(err, OperationType.UPDATE, "users/${Firebase.auth.currentUser?.uid}")
    }

    suspend fun addTransaction(
        description: String,
        category: String,
        amount: Double,
        txType: String,
        method: String,
        date: String,
        note: String,
        autoEntry: Boolean = false
    ): Result<Unit> = runCatching {
        val uid = requireUserId()
        val safeDate = if (DateUtilsCompat.isValidIsoDate(date)) date else DateUtilsCompat.todayIso()
        val safeType = if (txType == "INCOME") "INCOME" else "EXPENSE"
        val safeCategory = if (safeType == "INCOME") "Income"
        else category.takeIf { it in AppCategories.EXPENSE } ?: "Other"
        val safeMethod = method.takeIf { it in AppCategories.PAYMENT_METHODS } ?: "UPI"

        val data = mapOf(
            "userId" to uid,
            "description" to description.trim().take(120).ifEmpty { "Entry" },
            "category" to safeCategory,
            "amount" to amount.coerceIn(0.01, 10_000_000.0),
            "txType" to safeType,
            "method" to safeMethod,
            "date" to safeDate,
            "note" to note.trim().take(300),
            "autoEntry" to autoEntry,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        txCol(uid).add(data).await()
        Unit
    }.recoverCatching { err ->
        if (err is CancellationException) throw err
        throw handleFirestoreError(err, OperationType.CREATE, "users/${Firebase.auth.currentUser?.uid}/transactions")
    }

    suspend fun updateTransaction(
        txId: String,
        description: String,
        category: String,
        amount: Double,
        txType: String,
        method: String,
        date: String,
        note: String
    ): Result<Unit> = runCatching {
        val uid = requireUserId()
        val safeDate = if (DateUtilsCompat.isValidIsoDate(date)) date else DateUtilsCompat.todayIso()
        val safeType = if (txType == "INCOME") "INCOME" else "EXPENSE"
        val safeCategory = if (safeType == "INCOME") "Income"
        else category.takeIf { it in AppCategories.EXPENSE } ?: "Other"
        val safeMethod = method.takeIf { it in AppCategories.PAYMENT_METHODS } ?: "UPI"

        val updates = mapOf(
            "description" to description.trim().take(120).ifEmpty { "Entry" },
            "category" to safeCategory,
            "amount" to amount.coerceIn(0.01, 10_000_000.0),
            "txType" to safeType,
            "method" to safeMethod,
            "date" to safeDate,
            "note" to note.trim().take(300),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        txCol(uid).document(txId).update(updates).await()
        Unit
    }.recoverCatching { err ->
        if (err is CancellationException) throw err
        throw handleFirestoreError(err, OperationType.UPDATE, "users/${Firebase.auth.currentUser?.uid}/transactions/$txId")
    }

    suspend fun deleteTransaction(txId: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        txCol(uid).document(txId).delete().await()
        Unit
    }.recoverCatching { err ->
        if (err is CancellationException) throw err
        throw handleFirestoreError(err, OperationType.DELETE, "users/${Firebase.auth.currentUser?.uid}/transactions/$txId")
    }

    suspend fun upsertBudget(category: String, monthlyLimit: Double): Result<Unit> = runCatching {
        val uid = requireUserId()
        val safeCat = category.takeIf { it in AppCategories.EXPENSE } ?: "Other"
        val docRef = budgetsCol(uid).document(safeCat)
        val existing = docRef.get().await()
        val clamped = monthlyLimit.coerceIn(0.0, 10_000_000.0)
        if (existing.exists()) {
            docRef.update(
                mapOf(
                    "monthlyLimit" to clamped,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "category" to safeCat,
                    "monthlyLimit" to clamped,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        Unit
    }.recoverCatching { err ->
        if (err is CancellationException) throw err
        throw handleFirestoreError(err, OperationType.WRITE, "users/${Firebase.auth.currentUser?.uid}/budgets/$category")
    }

    suspend fun addGoal(title: String, targetAmount: Double, savedAmount: Double, targetDate: String): Result<Unit> =
        runCatching {
            val uid = requireUserId()
            goalsCol(uid).add(
                mapOf(
                    "userId" to uid,
                    "title" to title.trim().take(80).ifEmpty { "Savings Goal" },
                    "targetAmount" to targetAmount.coerceIn(1.0, 10_000_000.0),
                    "savedAmount" to savedAmount.coerceIn(0.0, 10_000_000.0),
                    "targetDate" to targetDate.trim().take(20),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Unit
        }.recoverCatching { err ->
            if (err is CancellationException) throw err
            throw handleFirestoreError(err, OperationType.CREATE, "users/${Firebase.auth.currentUser?.uid}/goals")
        }

    suspend fun contributeToGoal(goal: SavingsGoal, delta: Double): Result<Unit> = runCatching {
        val uid = requireUserId()
        val newSaved = (goal.savedAmount + delta).coerceIn(0.0, 10_000_000.0)
        goalsCol(uid).document(goal.id).update(
            mapOf(
                "savedAmount" to newSaved,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }.recoverCatching { err ->
        if (err is CancellationException) throw err
        throw handleFirestoreError(err, OperationType.UPDATE, "users/${Firebase.auth.currentUser?.uid}/goals/${goal.id}")
    }

    suspend fun deleteGoal(goalId: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        goalsCol(uid).document(goalId).delete().await()
        Unit
    }.recoverCatching { err ->
        if (err is CancellationException) throw err
        throw handleFirestoreError(err, OperationType.DELETE, "users/${Firebase.auth.currentUser?.uid}/goals/$goalId")
    }

    suspend fun addBill(
        title: String,
        amount: Double,
        dueDay: Int,
        frequency: String,
        category: String
    ): Result<Unit> = runCatching {
        val uid = requireUserId()
        val safeFreq = frequency.takeIf { it in AppCategories.BILL_FREQUENCIES } ?: "Monthly"
        val safeCat = category.takeIf { it in AppCategories.EXPENSE } ?: "Subscriptions"
        billsCol(uid).add(
            mapOf(
                "userId" to uid,
                "title" to title.trim().take(80).ifEmpty { "Bill" },
                "amount" to amount.coerceIn(1.0, 10_000_000.0),
                "dueDay" to dueDay.coerceIn(1, 31),
                "frequency" to safeFreq,
                "category" to safeCat,
                "paidMonth" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }.recoverCatching { err ->
        if (err is CancellationException) throw err
        throw handleFirestoreError(err, OperationType.CREATE, "users/${Firebase.auth.currentUser?.uid}/bills")
    }

    suspend fun toggleBillPaid(bill: RecurringBill, monthKey: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        val nextPaidMonth = if (bill.paidMonth == monthKey) "" else monthKey
        billsCol(uid).document(bill.id).update(
            mapOf(
                "paidMonth" to nextPaidMonth,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }.recoverCatching { err ->
        if (err is CancellationException) throw err
        throw handleFirestoreError(err, OperationType.UPDATE, "users/${Firebase.auth.currentUser?.uid}/bills/${bill.id}")
    }

    suspend fun deleteBill(billId: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        billsCol(uid).document(billId).delete().await()
        Unit
    }.recoverCatching { err ->
        if (err is CancellationException) throw err
        throw handleFirestoreError(err, OperationType.DELETE, "users/${Firebase.auth.currentUser?.uid}/bills/$billId")
    }

    suspend fun addChallenge(
        title: String,
        subtitle: String,
        targetProgress: Int,
        rewardAmount: Double,
        rewardXp: Int
    ): Result<Unit> = runCatching {
        val uid = requireUserId()
        challengesCol(uid).add(
            mapOf(
                "userId" to uid,
                "title" to title.trim().take(80).ifEmpty { "Savings Streak" },
                "subtitle" to subtitle.trim().take(160),
                "currentProgress" to 0,
                "targetProgress" to targetProgress.coerceIn(1, 3650),
                "rewardAmount" to rewardAmount.coerceIn(0.0, 1_000_000.0),
                "rewardXp" to rewardXp.coerceIn(0, 100_000),
                "lastCheckInDate" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }.recoverCatching { err ->
        if (err is CancellationException) throw err
        throw handleFirestoreError(err, OperationType.CREATE, "users/${Firebase.auth.currentUser?.uid}/challenges")
    }

    suspend fun checkInChallenge(challenge: ChallengeItem, currentProfile: UserProfile?): Result<Unit> =
        runCatching {
            val uid = requireUserId()
            val today = DateUtilsCompat.todayIso()
            if (challenge.lastCheckInDate == today || challenge.currentProgress >= challenge.targetProgress) {
                return@runCatching
            }
            val nextProgress = (challenge.currentProgress + 1).coerceAtMost(challenge.targetProgress)
            val completedNow = nextProgress >= challenge.targetProgress
            val xpGain = if (completedNow) challenge.rewardXp else 25

            challengesCol(uid).document(challenge.id).update(
                mapOf(
                    "currentProgress" to nextProgress,
                    "lastCheckInDate" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (currentProfile != null) {
                userDoc(uid).update(
                    mapOf(
                        "xp" to (currentProfile.xp + xpGain).coerceAtMost(10_000_000),
                        "streakDays" to (currentProfile.streakDays + 1).coerceAtMost(36500),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }.recoverCatching { err ->
            if (err is CancellationException) throw err
            throw handleFirestoreError(err, OperationType.UPDATE, "users/${Firebase.auth.currentUser?.uid}/challenges/${challenge.id}")
        }

    suspend fun deleteChallenge(challengeId: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        challengesCol(uid).document(challengeId).delete().await()
        Unit
    }.recoverCatching { err ->
        if (err is CancellationException) throw err
        throw handleFirestoreError(err, OperationType.DELETE, "users/${Firebase.auth.currentUser?.uid}/challenges/$challengeId")
    }

    /**
     * Explicit user-triggered helper so students can populate starter category caps,
     * goals, recurring bills, and savings challenges in one tap instead of typing each manually.
     */
    suspend fun loadStarterCampusTemplate(): Result<Unit> = runCatching {
        val uid = requireUserId()
        val batch = db.batch()
        val defaults = listOf(
            "Hostel" to 6500.0,
            "Canteen" to 3500.0,
            "Stationery" to 1200.0,
            "Transport" to 1500.0,
            "Entertainment" to 1200.0,
            "Subscriptions" to 800.0,
            "Other" to 1000.0
        )
        defaults.forEach { (cat, limit) ->
            batch.set(
                budgetsCol(uid).document(cat),
                mapOf(
                    "userId" to uid,
                    "category" to cat,
                    "monthlyLimit" to limit,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.set(
            goalsCol(uid).document("starter_laptop"),
            mapOf(
                "userId" to uid,
                "title" to "Semester Laptop Fund",
                "targetAmount" to 55000.0,
                "savedAmount" to 0.0,
                "targetDate" to DateUtilsCompat.shiftMonth(DateUtilsCompat.currentMonthKey(), 6) + "-01",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            goalsCol(uid).document("starter_trip"),
            mapOf(
                "userId" to uid,
                "title" to "Break Trip Savings",
                "targetAmount" to 12000.0,
                "savedAmount" to 0.0,
                "targetDate" to DateUtilsCompat.shiftMonth(DateUtilsCompat.currentMonthKey(), 3) + "-15",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            billsCol(uid).document("starter_wifi"),
            mapOf(
                "userId" to uid,
                "title" to "Hostel Wi-Fi Plan",
                "amount" to 699.0,
                "dueDay" to 15,
                "frequency" to "Monthly",
                "category" to "Subscriptions",
                "paidMonth" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            challengesCol(uid).document("starter_no_delivery"),
            mapOf(
                "userId" to uid,
                "title" to "7-Day Canteen Streak",
                "subtitle" to "Skip late-night food delivery for a full week",
                "currentProgress" to 0,
                "targetProgress" to 7,
                "rewardAmount" to 900.0,
                "rewardXp" to 150,
                "lastCheckInDate" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
        Unit
    }.recoverCatching { err ->
        if (err is CancellationException) throw err
        throw handleFirestoreError(err, OperationType.WRITE, "users/${Firebase.auth.currentUser?.uid}")
    }
}
