package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.DateUtilsCompat
import com.example.data.model.AppRoute
import com.example.data.model.TransactionItem
import com.example.data.model.UiState
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.MonthSelectorPill
import com.example.ui.components.TransactionDialog
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.BudgetsScreen
import com.example.ui.screens.CalendarBillsScreen
import com.example.ui.screens.ChallengesScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.theme.PocketPilotThemeTokens
import com.example.viewmodel.FinanceDashboardData
import com.example.viewmodel.PocketPilotViewModel
import kotlinx.coroutines.launch

private fun routeIcon(route: AppRoute): ImageVector = when (route) {
    AppRoute.DASHBOARD -> Icons.Filled.Dashboard
    AppRoute.TRANSACTIONS -> Icons.AutoMirrored.Filled.ReceiptLong
    AppRoute.BUDGETS -> Icons.Filled.AccountBalanceWallet
    AppRoute.GOALS -> Icons.Filled.Savings
    AppRoute.CALENDAR -> Icons.Filled.CalendarMonth
    AppRoute.CHALLENGES -> Icons.Filled.LocalFireDepartment
    AppRoute.ANALYTICS -> Icons.Filled.Analytics
    AppRoute.SETTINGS -> Icons.Filled.Settings
}

private val BottomNavRoutes = listOf(
    AppRoute.DASHBOARD,
    AppRoute.TRANSACTIONS,
    AppRoute.BUDGETS,
    AppRoute.GOALS,
    AppRoute.CALENDAR
)

@Composable
fun PocketPilotApp(
    viewModel: PocketPilotViewModel,
    userEmail: String,
    onSignOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val aiInsightState by viewModel.aiInsightState.collectAsStateWithLifecycle()
    val coachAnswerState by viewModel.coachAnswerState.collectAsStateWithLifecycle()
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var currentRoute by remember { mutableStateOf(AppRoute.DASHBOARD) }
    var showTxDialog by remember { mutableStateOf(false) }
    var editingTx by remember { mutableStateOf<TransactionItem?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back handler for drawer and secondary destinations
    BackHandler(enabled = drawerState.isOpen || currentRoute != AppRoute.DASHBOARD) {
        when {
            drawerState.isOpen -> scope.launch { drawerState.close() }
            currentRoute != AppRoute.DASHBOARD -> currentRoute = AppRoute.DASHBOARD
        }
    }

    val openAddTx: () -> Unit = {
        editingTx = null
        showTxDialog = true
    }
    val openEditTx: (TransactionItem) -> Unit = { tx ->
        editingTx = tx
        showTxDialog = true
    }

    val initials = remember(uiState, userEmail) {
        val name = (uiState as? UiState.Success)?.data?.profile?.displayName.orEmpty()
        name.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { userEmail.take(2).uppercase().ifBlank { "PP" } }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        val navigateTo: (AppRoute) -> Unit = { route ->
            currentRoute = route
            if (drawerState.isOpen) scope.launch { drawerState.close() }
        }

        val mainScaffold: @Composable () -> Unit = {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBarContent(
                        title = currentRoute.title,
                        showMenuButton = !isExpanded,
                        monthKey = selectedMonth,
                        initials = initials,
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onPrevMonth = { viewModel.shiftMonth(-1) },
                        onNextMonth = { viewModel.shiftMonth(1) },
                        onAvatarClick = { navigateTo(AppRoute.SETTINGS) }
                    )
                },
                bottomBar = {
                    if (!isExpanded) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = NavigationBarDefaults.windowInsets
                        ) {
                            BottomNavRoutes.forEach { route ->
                                NavigationBarItem(
                                    selected = currentRoute == route,
                                    onClick = { navigateTo(route) },
                                    icon = {
                                        Icon(
                                            imageVector = routeIcon(route),
                                            contentDescription = route.title
                                        )
                                    },
                                    label = { Text(route.shortLabel, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_bottom_${route.name.lowercase()}")
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (currentRoute == AppRoute.DASHBOARD || currentRoute == AppRoute.TRANSACTIONS) {
                        FloatingActionButton(
                            onClick = openAddTx,
                            containerColor = PocketPilotThemeTokens.colors.emerald,
                            contentColor = Color.White,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("main_fab_add_tx")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Add transaction")
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 1120.dp).fillMaxSize()) {
                        when (val state = uiState) {
                            is UiState.Loading -> {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator()
                                }
                            }
                            is UiState.Error -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = state.message,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                        Button(
                                            onClick = { viewModel.refreshProfile() },
                                            modifier = Modifier.testTag("retry_load_button")
                                        ) {
                                            Text(stringResource(R.string.error_retry))
                                        }
                                    }
                                }
                            }
                            is UiState.Success -> {
                                val data = state.data
                                when (currentRoute) {
                                    AppRoute.DASHBOARD -> DashboardScreen(
                                        data = data,
                                        aiInsightState = aiInsightState,
                                        onAddEntry = openAddTx,
                                        onNavigate = navigateTo,
                                        onRefreshAi = { viewModel.generateAiInsight(data) },
                                        onLoadStarter = { viewModel.loadStarterCampusTemplate() },
                                        onEditTransaction = openEditTx
                                    )
                                    AppRoute.TRANSACTIONS -> TransactionsScreen(
                                        data = data,
                                        onAddEntry = openAddTx,
                                        onEditEntry = openEditTx,
                                        onDeleteEntry = { viewModel.deleteTransaction(it) }
                                    )
                                    AppRoute.BUDGETS -> BudgetsScreen(
                                        data = data,
                                        onSaveCategoryLimit = { cat, lim -> viewModel.saveBudgetLimit(cat, lim) },
                                        onLoadStarter = { viewModel.loadStarterCampusTemplate() }
                                    )
                                    AppRoute.GOALS -> GoalsScreen(
                                        data = data,
                                        onAddGoal = { t, target, saved, date -> viewModel.addGoal(t, target, saved, date) },
                                        onContribute = { g, amt -> viewModel.contributeToGoal(g, amt) },
                                        onDeleteGoal = { viewModel.deleteGoal(it) }
                                    )
                                    AppRoute.CALENDAR -> CalendarBillsScreen(
                                        data = data,
                                        onAddBill = { title, amt, day, freq, cat -> viewModel.addBill(title, amt, day, freq, cat) },
                                        onTogglePaid = { bill, mk -> viewModel.toggleBillPaid(bill, mk) },
                                        onDeleteBill = { viewModel.deleteBill(it) }
                                    )
                                    AppRoute.CHALLENGES -> ChallengesScreen(
                                        data = data,
                                        onAddChallenge = { title, sub, days, amt, xp -> viewModel.addChallenge(title, sub, days, amt, xp) },
                                        onCheckIn = { ch -> viewModel.checkInChallenge(ch, data.profile) },
                                        onDelete = { viewModel.deleteChallenge(it) }
                                    )
                                    AppRoute.ANALYTICS -> AnalyticsScreen(
                                        data = data,
                                        aiInsightState = aiInsightState,
                                        coachAnswerState = coachAnswerState,
                                        onRefreshAi = { viewModel.generateAiInsight(data) },
                                        onAskCoach = { q -> viewModel.askAiCoach(data, q) }
                                    )
                                    AppRoute.SETTINGS -> SettingsScreen(
                                        data = data,
                                        userEmail = userEmail,
                                        isBusy = isBusy,
                                        onSaveProfile = { name, campus, curr, cap, day, aOver, aBill, aiDig ->
                                            viewModel.saveProfile(name, campus, curr, cap, day, aOver, aBill, aiDig)
                                        },
                                        onSignOut = onSignOut
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isExpanded) {
            Row(modifier = Modifier.fillMaxSize()) {
                SidebarNavigation(
                    currentRoute = currentRoute,
                    userEmail = userEmail,
                    data = (uiState as? UiState.Success)?.data,
                    onSelectRoute = navigateTo,
                    onSignOut = onSignOut,
                    modifier = Modifier
                        .width(240.dp)
                        .fillMaxHeight()
                )
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    mainScaffold()
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = PocketPilotThemeTokens.colors.navySidebar,
                        modifier = Modifier.width(272.dp)
                    ) {
                        SidebarNavigation(
                            currentRoute = currentRoute,
                            userEmail = userEmail,
                            data = (uiState as? UiState.Success)?.data,
                            onSelectRoute = navigateTo,
                            onSignOut = onSignOut,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            ) {
                mainScaffold()
            }
        }
    }

    if (showTxDialog) {
        val currentCurrency = (uiState as? UiState.Success)?.data?.currency ?: "INR"
        val defaultDate = remember(selectedMonth) {
            val today = DateUtilsCompat.todayIso()
            if (today.startsWith(selectedMonth)) today else DateUtilsCompat.dateIsoFor(selectedMonth, 1)
        }
        TransactionDialog(
            currency = currentCurrency,
            existing = editingTx,
            defaultDate = defaultDate,
            onDismiss = { showTxDialog = false },
            onSave = { desc, cat, amt, type, method, date, note ->
                viewModel.saveTransaction(
                    existingId = editingTx?.id,
                    description = desc,
                    category = cat,
                    amount = amt,
                    txType = type,
                    method = method,
                    date = date,
                    note = note,
                    onDone = { showTxDialog = false }
                )
            }
        )
    }
}

@Composable
private fun TopAppBarContent(
    title: String,
    showMenuButton: Boolean,
    monthKey: String,
    initials: String,
    onMenuClick: () -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onAvatarClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (showMenuButton) {
                        IconButton(
                            onClick = onMenuClick,
                            modifier = Modifier.testTag("drawer_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "Open navigation menu"
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MonthSelectorPill(
                        monthKey = monthKey,
                        onPrevious = onPrevMonth,
                        onNext = onNextMonth
                    )
                    IconButton(
                        onClick = onAvatarClick,
                        modifier = Modifier.testTag("topbar_avatar_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun SidebarNavigation(
    currentRoute: AppRoute,
    userEmail: String,
    data: FinanceDashboardData?,
    onSelectRoute: (AppRoute) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = PocketPilotThemeTokens.colors
    Column(
        modifier = modifier
            .background(ext.navySidebar)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(vertical = 16.dp, horizontal = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            BrandLogoMark(inverted = true)
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.emerald
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AppRoute.entries.forEach { route ->
                val selected = currentRoute == route
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) Color.White.copy(alpha = 0.14f) else Color.Transparent)
                        .clickable { onSelectRoute(route) }
                        .padding(horizontal = 12.dp)
                        .testTag("sidebar_${route.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = routeIcon(route),
                        contentDescription = null,
                        tint = if (selected) ext.emerald else ext.onNavyMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = route.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) Color.White else ext.onNavyMuted,
                        maxLines = 1
                    )
                }
            }
        }
        HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = data?.profile?.displayName?.ifBlank { userEmail } ?: userEmail,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Text(
            text = data?.profile?.campus?.ifBlank { "Student Account" } ?: "Student Account",
            style = MaterialTheme.typography.labelSmall,
            color = ext.onNavyMuted,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onSignOut)
                .padding(horizontal = 12.dp)
                .testTag("sidebar_sign_out"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = "Sign out",
                tint = ext.onNavyMuted,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.sign_out),
                style = MaterialTheme.typography.labelLarge,
                color = ext.onNavyMuted
            )
        }
    }
}
