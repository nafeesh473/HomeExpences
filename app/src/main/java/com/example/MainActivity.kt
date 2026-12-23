package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ExpenseModes
import com.example.ui.AppTab
import com.example.ui.HomeExpensesViewModel
import com.example.ui.screens.AddExpenseScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.FamilyScreen
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.RegistrationScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.ForestPrimary
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.HomeExpensesTheme
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SageSecondary

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val appDestinations = listOf(
    NavDestination(AppTab.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination(AppTab.HISTORY, R.string.nav_expenses, Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_history"),
    NavDestination(AppTab.FAMILY, R.string.nav_family, Icons.Rounded.Groups, Icons.Outlined.Groups, "nav_family"),
    NavDestination(AppTab.REPORTS, R.string.nav_reports, Icons.Rounded.BarChart, Icons.Outlined.BarChart, "nav_reports"),
    NavDestination(AppTab.SETTINGS, R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HomeExpensesTheme {
                HomeExpensesApp()
            }
        }
    }
}

@Composable
private fun HomeExpensesApp(
    viewModel: HomeExpensesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val errorBanner by viewModel.errorBanner.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(errorBanner) {
        errorBanner?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissError()
        }
    }

    when {
        uiState.isLoading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CanvasBackground),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = ForestPrimary)
            }
        }

        uiState.user == null -> {
            RegistrationScreen(
                onRegister = viewModel::registerUser
            )
        }

        uiState.user?.pinEnabled == true && !uiState.isPinUnlocked -> {
            PinLockScreen(
                userName = uiState.user?.name ?: "User",
                errorMessage = uiState.pinError,
                onPinEntered = viewModel::verifyPin,
                onClearError = viewModel::clearPinError
            )
        }

        uiState.isAddExpenseVisible -> {
            AddExpenseScreen(
                mode = uiState.activeMode,
                editingExpense = uiState.editingExpense,
                members = uiState.members,
                onSave = viewModel::saveExpense,
                onDelete = viewModel::deleteExpense,
                onOpenFamilyTab = { viewModel.selectTab(AppTab.FAMILY) },
                onCancel = viewModel::closeAddExpense
            )
        }

        else -> {
            if (uiState.currentTab != AppTab.HOME) {
                BackHandler { viewModel.selectTab(AppTab.HOME) }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                val mainContent: @Composable (Modifier) -> Unit = { contentModifier ->
                    Box(modifier = contentModifier) {
                        Crossfade(
                            targetState = uiState.currentTab,
                            label = "tab_crossfade"
                        ) { tab ->
                            when (tab) {
                                AppTab.HOME -> DashboardScreen(
                                    uiState = uiState,
                                    onSwitchMode = viewModel::switchMode,
                                    onAddExpense = { viewModel.openAddExpense(null) },
                                    onEditExpense = { viewModel.openAddExpense(it) },
                                    onSeeAllExpenses = { viewModel.selectTab(AppTab.HISTORY) },
                                    onOpenFamilySetup = { viewModel.selectTab(AppTab.FAMILY) },
                                    onOpenReports = { viewModel.selectTab(AppTab.REPORTS) }
                                )

                                AppTab.HISTORY -> ExpensesScreen(
                                    uiState = uiState,
                                    onPrevMonth = { viewModel.shiftSelectedMonth(-1) },
                                    onNextMonth = { viewModel.shiftSelectedMonth(1) },
                                    onAddExpense = { viewModel.openAddExpense(null) },
                                    onEditExpense = { viewModel.openAddExpense(it) },
                                    onDeleteExpense = viewModel::deleteExpense
                                )

                                AppTab.FAMILY -> FamilyScreen(
                                    uiState = uiState,
                                    onSwitchToFamilyMode = { viewModel.switchMode(ExpenseModes.FAMILY) },
                                    onSaveFamilyName = viewModel::saveFamilyName,
                                    onAddMember = viewModel::addFamilyMember,
                                    onUpdateMember = viewModel::updateFamilyMember,
                                    onDeleteMember = viewModel::deleteFamilyMember
                                )

                                AppTab.REPORTS -> ReportsScreen(
                                    uiState = uiState,
                                    onPrevMonth = { viewModel.shiftSelectedMonth(-1) },
                                    onNextMonth = { viewModel.shiftSelectedMonth(1) },
                                    onExportFeedback = viewModel::notifyMessage
                                )

                                AppTab.SETTINGS -> SettingsScreen(
                                    uiState = uiState,
                                    onSwitchMode = viewModel::switchMode,
                                    onUpdateProfile = viewModel::updateProfile,
                                    onSaveMonthlyBudget = { viewModel.saveMonthlyBudget(it) },
                                    onEnablePin = viewModel::enablePinLock,
                                    onDisablePin = viewModel::disablePinLock,
                                    onLockNow = viewModel::lockAppNow,
                                    onClearAllExpenses = viewModel::clearAllExpenses
                                )
                            }
                        }
                    }
                }

                val showFab = uiState.currentTab == AppTab.HOME || uiState.currentTab == AppTab.HISTORY

                Scaffold(
                    containerColor = CanvasBackground,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    floatingActionButton = {
                        if (showFab) {
                            FloatingActionButton(
                                onClick = { viewModel.openAddExpense(null) },
                                containerColor = ForestPrimary,
                                contentColor = Color.White,
                                shape = RoundedCornerShape(18.dp),
                                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                                modifier = Modifier.testTag("fab_add_expense")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.cd_add_expense)
                                )
                            }
                        }
                    },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = Color.White,
                                tonalElevation = 2.dp
                            ) {
                                appDestinations.forEach { dest ->
                                    val selected = uiState.currentTab == dest.tab
                                    val label = stringResource(dest.labelRes)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = ForestPrimary,
                                            selectedTextColor = ForestPrimary,
                                            indicatorColor = SageSecondary,
                                            unselectedIconColor = InkSecondary,
                                            unselectedTextColor = InkSecondary
                                        ),
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    if (useRail) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            NavigationRail(
                                containerColor = Color.White,
                                modifier = Modifier.windowInsetsPadding(WindowInsets(0))
                            ) {
                                appDestinations.forEach { dest ->
                                    val selected = uiState.currentTab == dest.tab
                                    val label = stringResource(dest.labelRes)
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = ForestPrimary,
                                            selectedTextColor = ForestPrimary,
                                            indicatorColor = SageSecondary,
                                            unselectedIconColor = InkSecondary,
                                            unselectedTextColor = InkSecondary
                                        ),
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                            mainContent(Modifier.weight(1f).fillMaxSize())
                        }
                    } else {
                        mainContent(
                            Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}
