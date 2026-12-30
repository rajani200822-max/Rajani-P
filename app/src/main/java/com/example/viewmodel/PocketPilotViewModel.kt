package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.CurrencyFormatter
import com.example.core.DateUtilsCompat
import com.example.data.model.AiInsightSummary
import com.example.data.model.AppCategories
import com.example.data.model.BudgetLimit
import com.example.data.model.CategoryBreakdown
import com.example.data.model.ChallengeItem
import com.example.data.model.MonthlySeriesPoint
import com.example.data.model.RecurringBill
import com.example.data.model.SavingsGoal
import com.example.data.model.TransactionItem
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.AiInsightRepository
import com.example.data.repository.FinanceRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FinanceDashboardData(
    val profile: UserProfile? = null,
    val transactions: List<TransactionItem> = emptyList(),
    val budgets: List<BudgetLimit> = emptyList(),
    val goals: List<SavingsGoal> = emptyList(),
    val bills: List<RecurringBill> = emptyList(),
    val challenges: List<ChallengeItem> = emptyList(),
    val selectedMonth: String = DateUtilsCompat.currentMonthKey(),
    val currency: String = "INR",
    val monthTransactions: List<TransactionItem> = emptyList(),
    val monthIncome: Double = 0.0,
    val monthExpense: Double = 0.0,
    val monthNetBalance: Double = 0.0,
    val overallBudgetCap: Double = 15000.0,
    val budgetUsedRatio: Float = 0f,
    val remainingBudget: Double = 15000.0,
    val safeDailySpend: Double = 500.0,
    val totalGoalSaved: Double = 0.0,
    val totalGoalTarget: Double = 0.0,
    val upcomingBillsTotal: Double = 0.0,
    val unpaidBillsCount: Int = 0,
    val categoryBreakdowns: List<CategoryBreakdown> = emptyList(),
    val sixMonthSeries: List<MonthlySeriesPoint> = emptyList(),
    val yearlyIncome: Double = 0.0,
    val yearlyExpense: Double = 0.0
)

private data class RawCloudBundle(
    val profile: UserProfile?,
    val transactions: List<TransactionItem>,
    val budgets: List<BudgetLimit>,
    val goals: List<SavingsGoal>,
    val bills: List<RecurringBill>,
    val challenges: List<ChallengeItem>
)

class PocketPilotViewModel(
    private val uid: String,
    private val initialDisplayName: String,
    private val initialEmail: String,
    private val repository: FinanceRepository,
    private val aiRepository: AiInsightRepository
) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(DateUtilsCompat.currentMonthKey())
    val selectedMonth: StateFlow<String> = _selectedMonth.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _aiInsightState = MutableStateFlow<UiState<AiInsightSummary>?>(null)
    val aiInsightState: StateFlow<UiState<AiInsightSummary>?> = _aiInsightState.asStateFlow()

    private val _coachAnswerState = MutableStateFlow<UiState<String>?>(null)
    val coachAnswerState: StateFlow<UiState<String>?> = _coachAnswerState.asStateFlow()

    private val _retryTrigger = MutableStateFlow(0)

    init {
        ensureProfile()
    }

    private fun ensureProfile() {
        viewModelScope.launch {
            repository.ensureProfileExists(initialDisplayName, initialEmail)
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Unable to initialize profile.")
                }
        }
    }

    private val rawBundleFlow = combine(
        repository.observeProfile(uid),
        repository.observeTransactions(uid),
        repository.observeBudgets(uid),
        repository.observeGoals(uid),
        repository.observeBills(uid)
    ) { profile, txs, budgets, goals, bills ->
        RawCloudBundle(profile, txs, budgets, goals, bills, emptyList())
    }.combine(repository.observeChallenges(uid)) { bundle, challenges ->
        bundle.copy(challenges = challenges)
    }

    val uiState: StateFlow<UiState<FinanceDashboardData>> = combine(
        rawBundleFlow,
        _selectedMonth,
        _retryTrigger
    ) { bundle, monthKey, _ ->
        val derived = computeDashboard(bundle, monthKey)
        UiState.Success(derived) as UiState<FinanceDashboardData>
    }.catch { error ->
        if (error is CancellationException) throw error
        emit(UiState.Error(error.message ?: "Could not load your Pocket Pilot data."))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = UiState.Loading
    )

    fun shiftMonth(delta: Int) {
        _selectedMonth.value = DateUtilsCompat.shiftMonth(_selectedMonth.value, delta)
    }

    fun selectMonth(monthKey: String) {
        _selectedMonth.value = monthKey
    }

    fun refreshProfile() {
        ensureProfile()
        _retryTrigger.value += 1
    }

    private fun computeDashboard(bundle: RawCloudBundle, monthKey: String): FinanceDashboardData {
        val currency = bundle.profile?.currency ?: "INR"
        val cap = (bundle.profile?.monthlyBudgetCap ?: 15000.0).coerceAtLeast(0.0)
        val monthTxs = bundle.transactions.filter { DateUtilsCompat.monthKeyOf(it.date) == monthKey }
        val monthIncome = monthTxs.filter { it.txType == "INCOME" }.sumOf { it.amount }
        val monthExpense = monthTxs.filter { it.txType == "EXPENSE" }.sumOf { it.amount }
        val remaining = (cap - monthExpense)
        val daysLeft = DateUtilsCompat.daysRemainingInMonth(monthKey)
        val safeDaily = if (remaining > 0) remaining / daysLeft else 0.0
        val ratio = if (cap > 0) (monthExpense / cap).toFloat() else 0f

        val spentByCategory = monthTxs
            .filter { it.txType == "EXPENSE" }
            .groupBy { it.category }
            .mapValues { (_, items) -> items.sumOf { it.amount } }
        val limitByCategory = bundle.budgets.associate { it.category to it.monthlyLimit }

        val breakdowns = AppCategories.EXPENSE.map { cat ->
            val spent = spentByCategory[cat] ?: 0.0
            val limit = limitByCategory[cat] ?: 0.0
            val share = if (monthExpense > 0) (spent / monthExpense).toFloat() else 0f
            CategoryBreakdown(cat, spent, limit, share)
        }.sortedWith(compareByDescending<CategoryBreakdown> { it.spent }.thenByDescending { it.limit })

        val sixMonths = DateUtilsCompat.lastSixMonths(monthKey).map { mKey ->
            val txsInM = bundle.transactions.filter { DateUtilsCompat.monthKeyOf(it.date) == mKey }
            MonthlySeriesPoint(
                monthKey = mKey,
                label = DateUtilsCompat.shortMonthLabel(mKey),
                income = txsInM.filter { it.txType == "INCOME" }.sumOf { it.amount },
                expense = txsInM.filter { it.txType == "EXPENSE" }.sumOf { it.amount }
            )
        }

        val yearPrefix = monthKey.take(4)
        val yearTxs = bundle.transactions.filter { it.date.startsWith(yearPrefix) }
        val yearlyIncome = yearTxs.filter { it.txType == "INCOME" }.sumOf { it.amount }
        val yearlyExpense = yearTxs.filter { it.txType == "EXPENSE" }.sumOf { it.amount }

        val unpaidBills = bundle.bills.filter { it.paidMonth != monthKey }
        val totalGoalSaved = bundle.goals.sumOf { it.savedAmount }
        val totalGoalTarget = bundle.goals.sumOf { it.targetAmount }

        return FinanceDashboardData(
            profile = bundle.profile,
            transactions = bundle.transactions,
            budgets = bundle.budgets,
            goals = bundle.goals,
            bills = bundle.bills,
            challenges = bundle.challenges,
            selectedMonth = monthKey,
            currency = currency,
            monthTransactions = monthTxs,
            monthIncome = monthIncome,
            monthExpense = monthExpense,
            monthNetBalance = monthIncome - monthExpense,
            overallBudgetCap = cap,
            budgetUsedRatio = ratio,
            remainingBudget = remaining,
            safeDailySpend = safeDaily,
            totalGoalSaved = totalGoalSaved,
            totalGoalTarget = totalGoalTarget,
            upcomingBillsTotal = unpaidBills.sumOf { it.amount },
            unpaidBillsCount = unpaidBills.size,
            categoryBreakdowns = breakdowns,
            sixMonthSeries = sixMonths,
            yearlyIncome = yearlyIncome,
            yearlyExpense = yearlyExpense
        )
    }

    fun saveTransaction(
        existingId: String?,
        description: String,
        category: String,
        amount: Double,
        txType: String,
        method: String,
        date: String,
        note: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = if (existingId.isNullOrBlank()) {
                repository.addTransaction(description, category, amount, txType, method, date, note)
            } else {
                repository.updateTransaction(existingId, description, category, amount, txType, method, date, note)
            }
            _isBusy.value = false
            res.onSuccess {
                _messages.tryEmit(if (existingId.isNullOrBlank()) "Entry saved" else "Entry updated")
                onDone()
            }.onFailure { err ->
                _messages.tryEmit(err.message ?: "Failed to save transaction.")
            }
        }
    }

    fun deleteTransaction(txId: String) {
        viewModelScope.launch {
            repository.deleteTransaction(txId)
                .onSuccess { _messages.tryEmit("Entry deleted") }
                .onFailure { _messages.tryEmit(it.message ?: "Failed to delete entry.") }
        }
    }

    fun saveBudgetLimit(category: String, monthlyLimit: Double, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.upsertBudget(category, monthlyLimit)
                .onSuccess {
                    _messages.tryEmit("$category limit saved")
                    onDone()
                }
                .onFailure { _messages.tryEmit(it.message ?: "Failed to save budget limit.") }
            _isBusy.value = false
        }
    }

    fun saveProfile(
        displayName: String,
        campus: String,
        currency: String,
        monthlyBudgetCap: Double,
        resetDay: Int,
        alertOverspend: Boolean,
        alertBills: Boolean,
        aiDigest: Boolean
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateProfile(
                displayName = displayName,
                campus = campus,
                currency = currency,
                monthlyBudgetCap = monthlyBudgetCap,
                resetDay = resetDay,
                alertOverspend = alertOverspend,
                alertBills = alertBills,
                aiDigest = aiDigest
            ).onSuccess {
                _messages.tryEmit("Settings saved")
            }.onFailure {
                _messages.tryEmit(it.message ?: "Failed to update settings.")
            }
            _isBusy.value = false
        }
    }

    fun addGoal(title: String, targetAmount: Double, savedAmount: Double, targetDate: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.addGoal(title, targetAmount, savedAmount, targetDate)
                .onSuccess {
                    _messages.tryEmit("Goal created")
                    onDone()
                }
                .onFailure { _messages.tryEmit(it.message ?: "Failed to create goal.") }
            _isBusy.value = false
        }
    }

    fun contributeToGoal(goal: SavingsGoal, amount: Double, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.contributeToGoal(goal, amount)
                .onSuccess {
                    _messages.tryEmit("Saved toward ${goal.title}")
                    onDone()
                }
                .onFailure { _messages.tryEmit(it.message ?: "Failed to update goal.") }
        }
    }

    fun deleteGoal(goalId: String) {
        viewModelScope.launch {
            repository.deleteGoal(goalId)
                .onSuccess { _messages.tryEmit("Goal removed") }
                .onFailure { _messages.tryEmit(it.message ?: "Failed to remove goal.") }
        }
    }

    fun addBill(title: String, amount: Double, dueDay: Int, frequency: String, category: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.addBill(title, amount, dueDay, frequency, category)
                .onSuccess {
                    _messages.tryEmit("Bill added")
                    onDone()
                }
                .onFailure { _messages.tryEmit(it.message ?: "Failed to add bill.") }
            _isBusy.value = false
        }
    }

    fun toggleBillPaid(bill: RecurringBill, monthKey: String) {
        viewModelScope.launch {
            repository.toggleBillPaid(bill, monthKey)
                .onSuccess {
                    val paid = bill.paidMonth != monthKey
                    _messages.tryEmit(if (paid) "${bill.title} marked paid" else "${bill.title} marked due")
                }
                .onFailure { _messages.tryEmit(it.message ?: "Failed to update bill.") }
        }
    }

    fun deleteBill(billId: String) {
        viewModelScope.launch {
            repository.deleteBill(billId)
                .onSuccess { _messages.tryEmit("Bill removed") }
                .onFailure { _messages.tryEmit(it.message ?: "Failed to remove bill.") }
        }
    }

    fun addChallenge(title: String, subtitle: String, targetDays: Int, rewardAmount: Double, rewardXp: Int, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.addChallenge(title, subtitle, targetDays, rewardAmount, rewardXp)
                .onSuccess {
                    _messages.tryEmit("Challenge started")
                    onDone()
                }
                .onFailure { _messages.tryEmit(it.message ?: "Failed to start challenge.") }
            _isBusy.value = false
        }
    }

    fun checkInChallenge(challenge: ChallengeItem, profile: UserProfile?) {
        viewModelScope.launch {
            repository.checkInChallenge(challenge, profile)
                .onSuccess { _messages.tryEmit("Streak checked in!") }
                .onFailure { _messages.tryEmit(it.message ?: "Failed to check in.") }
        }
    }

    fun deleteChallenge(challengeId: String) {
        viewModelScope.launch {
            repository.deleteChallenge(challengeId)
                .onSuccess { _messages.tryEmit("Challenge deleted") }
                .onFailure { _messages.tryEmit(it.message ?: "Failed to delete challenge.") }
        }
    }

    fun loadStarterCampusTemplate() {
        viewModelScope.launch {
            _isBusy.value = true
            repository.loadStarterCampusTemplate()
                .onSuccess { _messages.tryEmit("Starter campus budgets, goals, bills, and streak added") }
                .onFailure { _messages.tryEmit(it.message ?: "Failed to load starter setup.") }
            _isBusy.value = false
        }
    }

    fun generateAiInsight(data: FinanceDashboardData) {
        viewModelScope.launch {
            _aiInsightState.value = UiState.Loading
            val snapshot = buildSnapshotText(data)
            aiRepository.generateSpendingInsight(snapshot)
                .onSuccess { insight -> _aiInsightState.value = UiState.Success(insight) }
                .onFailure { err ->
                    _aiInsightState.value = UiState.Error(err.message ?: "AI insight unavailable right now.")
                }
        }
    }

    fun askAiCoach(data: FinanceDashboardData, question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            _coachAnswerState.value = UiState.Loading
            val snapshot = buildSnapshotText(data)
            aiRepository.streamCoachAnswer(snapshot, trimmed) { partial ->
                _coachAnswerState.value = UiState.Success(partial)
            }.onSuccess { full ->
                _coachAnswerState.value = UiState.Success(full)
            }.onFailure { err ->
                _coachAnswerState.value = UiState.Error(err.message ?: "Could not reach PocketPilot AI.")
            }
        }
    }

    fun clearCoachAnswer() {
        _coachAnswerState.value = null
    }

    private fun buildSnapshotText(data: FinanceDashboardData): String {
        val c = data.currency
        val topCats = data.categoryBreakdowns
            .filter { it.spent > 0 || it.limit > 0 }
            .take(5)
            .joinToString("\n") {
                "- ${it.category}: spent ${CurrencyFormatter.format(it.spent, c)} / limit ${CurrencyFormatter.format(it.limit, c)}"
            }
            .ifBlank { "- No categorized spending recorded yet." }
        return buildString {
            appendLine("Month: ${DateUtilsCompat.monthDisplayFull(data.selectedMonth)}")
            appendLine("Currency: $c")
            appendLine("Monthly income: ${CurrencyFormatter.format(data.monthIncome, c)}")
            appendLine("Monthly expenses: ${CurrencyFormatter.format(data.monthExpense, c)}")
            appendLine("Monthly budget cap: ${CurrencyFormatter.format(data.overallBudgetCap, c)}")
            appendLine("Remaining budget: ${CurrencyFormatter.format(data.remainingBudget, c)}")
            appendLine("Unpaid bills due: ${data.unpaidBillsCount} (${CurrencyFormatter.format(data.upcomingBillsTotal, c)})")
            appendLine("Goals saved: ${CurrencyFormatter.format(data.totalGoalSaved, c)} of ${CurrencyFormatter.format(data.totalGoalTarget, c)}")
            appendLine("Category breakdown:")
            append(topCats)
        }
    }

    class Factory(
        private val uid: String,
        private val initialDisplayName: String,
        private val initialEmail: String,
        private val repository: FinanceRepository,
        private val aiRepository: AiInsightRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PocketPilotViewModel(uid, initialDisplayName, initialEmail, repository, aiRepository) as T
        }
    }
}
