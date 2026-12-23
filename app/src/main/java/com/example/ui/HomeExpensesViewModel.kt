package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ExpenseModes
import com.example.data.ExpenseRepository
import com.example.data.FormatUtils
import com.example.data.local.AppDatabase
import com.example.data.local.BudgetEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.FamilyEntity
import com.example.data.local.MemberEntity
import com.example.data.local.UserEntity
import com.example.util.CategorySummary
import com.example.util.DailySummary
import com.example.util.MemberSummary
import com.example.util.PinHasher
import com.example.util.ReportPayload
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    HOME,
    HISTORY,
    FAMILY,
    REPORTS,
    SETTINGS
}

data class HomeExpensesUiState(
    val isLoading: Boolean = true,
    val user: UserEntity? = null,
    val family: FamilyEntity? = null,
    val members: List<MemberEntity> = emptyList(),
    val allExpenses: List<ExpenseEntity> = emptyList(),
    val budgets: List<BudgetEntity> = emptyList(),
    val activeMode: String = ExpenseModes.SINGLE,
    val selectedMonth: String = FormatUtils.currentMonthKey(),
    val currentTab: AppTab = AppTab.HOME,
    val isPinUnlocked: Boolean = false,
    val isAddExpenseVisible: Boolean = false,
    val editingExpense: ExpenseEntity? = null,
    val pinError: String? = null
) {
    val modeExpenses: List<ExpenseEntity>
        get() = allExpenses.filter { it.mode == activeMode }

    val memberNamesById: Map<Int, String>
        get() = members.associate { it.id to it.name }

    val memberRelationsById: Map<Int, String>
        get() = members.associate { it.id to it.relation }

    val totalAllTime: Double
        get() = modeExpenses.sumOf { it.amount }

    val currentMonthKey: String
        get() = FormatUtils.currentMonthKey()

    val thisMonthExpenses: List<ExpenseEntity>
        get() = modeExpenses.filter { it.expenseDate.startsWith(currentMonthKey) }

    val thisMonthTotal: Double
        get() = thisMonthExpenses.sumOf { it.amount }

    val todayTotal: Double
        get() {
            val today = FormatUtils.todayIso()
            return modeExpenses.filter { it.expenseDate == today }.sumOf { it.amount }
        }

    val currentMonthBudget: Double?
        get() = budgets.firstOrNull {
            it.mode == activeMode && it.month == currentMonthKey
        }?.amount

    val recentTransactions: List<ExpenseEntity>
        get() = modeExpenses.take(5)

    fun buildReportPayload(monthKey: String = selectedMonth): ReportPayload {
        val monthExpenses = modeExpenses.filter { it.expenseDate.startsWith(monthKey) }
        val prevMonthKey = FormatUtils.shiftMonth(monthKey, -1)
        val prevMonthTotal = modeExpenses
            .filter { it.expenseDate.startsWith(prevMonthKey) }
            .sumOf { it.amount }
        val monthTotal = monthExpenses.sumOf { it.amount }
        val budget = budgets.firstOrNull { it.mode == activeMode && it.month == monthKey }?.amount

        val catSummaries = monthExpenses
            .groupBy { it.category }
            .map { (cat, list) ->
                val total = list.sumOf { it.amount }
                CategorySummary(
                    category = cat,
                    total = total,
                    count = list.size,
                    share = if (monthTotal > 0.0) (total / monthTotal).toFloat() else 0f
                )
            }
            .sortedByDescending { it.total }

        val memberSummaries = if (activeMode == ExpenseModes.FAMILY) {
            monthExpenses
                .groupBy { it.memberId }
                .map { (memberId, list) ->
                    val total = list.sumOf { it.amount }
                    val name = memberId?.let { memberNamesById[it] } ?: "Removed Member"
                    val relation = memberId?.let { memberRelationsById[it] } ?: ""
                    MemberSummary(
                        memberId = memberId,
                        name = name,
                        relation = relation,
                        total = total,
                        count = list.size,
                        share = if (monthTotal > 0.0) (total / monthTotal).toFloat() else 0f
                    )
                }
                .sortedByDescending { it.total }
        } else {
            emptyList()
        }

        val dailySummaries = monthExpenses
            .groupBy { it.expenseDate }
            .map { (date, list) ->
                DailySummary(
                    isoDate = date,
                    total = list.sumOf { it.amount },
                    count = list.size
                )
            }
            .sortedBy { it.isoDate }

        return ReportPayload(
            userName = user?.name ?: "User",
            mode = activeMode,
            familyName = family?.familyName,
            monthKey = monthKey,
            monthTotal = monthTotal,
            prevMonthTotal = prevMonthTotal,
            budgetAmount = budget,
            categorySummaries = catSummaries,
            memberSummaries = memberSummaries,
            dailySummaries = dailySummaries,
            expenses = monthExpenses,
            memberNamesById = memberNamesById
        )
    }

    fun memberTotalAllTime(memberId: Int): Double {
        return allExpenses
            .filter { it.mode == ExpenseModes.FAMILY && it.memberId == memberId }
            .sumOf { it.amount }
    }

    fun memberExpenseCount(memberId: Int): Int {
        return allExpenses.count { it.mode == ExpenseModes.FAMILY && it.memberId == memberId }
    }
}

private data class LocalUiControls(
    val selectedMonth: String = FormatUtils.currentMonthKey(),
    val currentTab: AppTab = AppTab.HOME,
    val isPinUnlocked: Boolean = false,
    val isAddExpenseVisible: Boolean = false,
    val editingExpense: ExpenseEntity? = null,
    val pinError: String? = null
)

class HomeExpensesViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ExpenseRepository(AppDatabase.getInstance(application))

    private val _controls = MutableStateFlow(LocalUiControls())
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val uiState: StateFlow<HomeExpensesUiState> = combine(
        repository.userFlow,
        repository.familyFlow,
        repository.membersFlow,
        repository.expensesFlow,
        repository.budgetsFlow,
        _controls
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val user = values[0] as UserEntity?
        val family = values[1] as FamilyEntity?
        @Suppress("UNCHECKED_CAST")
        val members = values[2] as List<MemberEntity>
        @Suppress("UNCHECKED_CAST")
        val expenses = values[3] as List<ExpenseEntity>
        @Suppress("UNCHECKED_CAST")
        val budgets = values[4] as List<BudgetEntity>
        val controls = values[5] as LocalUiControls

        HomeExpensesUiState(
            isLoading = false,
            user = user,
            family = family,
            members = members,
            allExpenses = expenses,
            budgets = budgets,
            activeMode = user?.activeMode ?: ExpenseModes.SINGLE,
            selectedMonth = controls.selectedMonth,
            currentTab = controls.currentTab,
            isPinUnlocked = controls.isPinUnlocked || user?.pinEnabled != true,
            isAddExpenseVisible = controls.isAddExpenseVisible,
            editingExpense = controls.editingExpense,
            pinError = controls.pinError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeExpensesUiState(isLoading = true)
    )

    private val _errorBanner = MutableStateFlow<String?>(null)
    val errorBanner: StateFlow<String?> = _errorBanner.asStateFlow()

    fun dismissError() {
        _errorBanner.value = null
    }

    fun selectTab(tab: AppTab) {
        _controls.value = _controls.value.copy(
            currentTab = tab,
            isAddExpenseVisible = false,
            editingExpense = null
        )
    }

    fun shiftSelectedMonth(delta: Int) {
        val next = FormatUtils.shiftMonth(_controls.value.selectedMonth, delta)
        _controls.value = _controls.value.copy(selectedMonth = next)
    }

    fun setSelectedMonth(monthKey: String) {
        _controls.value = _controls.value.copy(selectedMonth = monthKey)
    }

    fun openAddExpense(editing: ExpenseEntity? = null) {
        _controls.value = _controls.value.copy(
            isAddExpenseVisible = true,
            editingExpense = editing
        )
    }

    fun closeAddExpense() {
        _controls.value = _controls.value.copy(
            isAddExpenseVisible = false,
            editingExpense = null
        )
    }

    fun registerUser(name: String, age: Int, mobile: String) {
        viewModelScope.launch {
            runCatching {
                val cleanName = name.trim()
                val cleanMobile = mobile.trim()
                repository.saveUser(
                    UserEntity(
                        name = cleanName,
                        age = age,
                        mobile = cleanMobile,
                        activeMode = ExpenseModes.SINGLE
                    )
                )
                _controls.value = _controls.value.copy(
                    isPinUnlocked = true,
                    currentTab = AppTab.HOME
                )
            }.onFailure {
                _errorBanner.value = "Could not save profile locally. Please try again."
            }
        }
    }

    fun updateProfile(name: String, age: Int, mobile: String) {
        val current = uiState.value.user ?: return
        viewModelScope.launch {
            runCatching {
                repository.updateUser(
                    current.copy(
                        name = name.trim(),
                        age = age,
                        mobile = mobile.trim()
                    )
                )
                _messages.tryEmit("Profile updated")
            }.onFailure {
                _errorBanner.value = "Failed to update profile."
            }
        }
    }

    fun switchMode(mode: String) {
        val current = uiState.value.user ?: return
        if (current.activeMode == mode) return
        viewModelScope.launch {
            runCatching {
                repository.setActiveMode(current.id, mode)
                val label = if (mode == ExpenseModes.FAMILY) "Family Mode" else "Single Mode"
                _messages.tryEmit("Switched to $label")
            }.onFailure {
                _errorBanner.value = "Failed to switch mode."
            }
        }
    }

    fun saveFamilyName(familyName: String, autoAddSelf: Boolean = true) {
        val clean = familyName.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            runCatching {
                val hadNoFamily = uiState.value.family == null
                val familyId = repository.createOrUpdateFamily(clean)
                val currentUser = uiState.value.user
                if (hadNoFamily && autoAddSelf && currentUser != null && uiState.value.members.isEmpty()) {
                    repository.addMember(familyId, currentUser.name, "Self")
                }
                _messages.tryEmit(if (hadNoFamily) "Family created" else "Family name updated")
            }.onFailure {
                _errorBanner.value = "Could not save family details."
            }
        }
    }

    fun addFamilyMember(name: String, relation: String) {
        val family = uiState.value.family ?: return
        viewModelScope.launch {
            runCatching {
                repository.addMember(family.id, name.trim(), relation.trim())
                _messages.tryEmit("Member added")
            }.onFailure {
                _errorBanner.value = "Could not add family member."
            }
        }
    }

    fun updateFamilyMember(member: MemberEntity, name: String, relation: String) {
        viewModelScope.launch {
            runCatching {
                repository.updateMember(member.copy(name = name.trim(), relation = relation.trim()))
                _messages.tryEmit("Member updated")
            }.onFailure {
                _errorBanner.value = "Could not update member."
            }
        }
    }

    fun deleteFamilyMember(member: MemberEntity) {
        viewModelScope.launch {
            runCatching {
                repository.deleteMember(member)
                _messages.tryEmit("Member removed. Past expenses remain saved.")
            }.onFailure {
                _errorBanner.value = "Could not remove member."
            }
        }
    }

    fun saveExpense(
        editingId: Int?,
        title: String,
        amount: Double,
        category: String,
        expenseDate: String,
        description: String,
        memberId: Int?
    ) {
        val state = uiState.value
        val mode = state.activeMode
        val familyId = if (mode == ExpenseModes.FAMILY) state.family?.id else null
        val linkedMemberId = if (mode == ExpenseModes.FAMILY) memberId else null

        viewModelScope.launch {
            runCatching {
                if (editingId == null) {
                    repository.saveExpense(
                        ExpenseEntity(
                            mode = mode,
                            familyId = familyId,
                            memberId = linkedMemberId,
                            title = title.trim(),
                            amount = amount,
                            category = category,
                            expenseDate = expenseDate,
                            description = description.trim()
                        )
                    )
                    _messages.tryEmit("Expense saved")
                } else {
                    val existing = state.allExpenses.firstOrNull { it.id == editingId }
                    repository.updateExpense(
                        ExpenseEntity(
                            id = editingId,
                            mode = existing?.mode ?: mode,
                            familyId = existing?.familyId ?: familyId,
                            memberId = if ((existing?.mode ?: mode) == ExpenseModes.FAMILY) memberId else null,
                            title = title.trim(),
                            amount = amount,
                            category = category,
                            expenseDate = expenseDate,
                            description = description.trim(),
                            createdAt = existing?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                    _messages.tryEmit("Expense updated")
                }
                closeAddExpense()
            }.onFailure {
                _errorBanner.value = "Could not save expense to local database."
            }
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            runCatching {
                repository.deleteExpense(expense)
                _messages.tryEmit("Expense deleted")
            }.onFailure {
                _errorBanner.value = "Could not delete expense."
            }
        }
    }

    fun saveMonthlyBudget(amount: Double, monthKey: String = uiState.value.currentMonthKey) {
        val mode = uiState.value.activeMode
        viewModelScope.launch {
            runCatching {
                repository.upsertBudget(mode = mode, month = monthKey, amount = amount)
                _messages.tryEmit("Monthly budget saved")
            }.onFailure {
                _errorBanner.value = "Could not save budget."
            }
        }
    }

    fun enablePinLock(pin: String) {
        val current = uiState.value.user ?: return
        if (pin.length != 4 || !pin.all { it.isDigit() }) return
        viewModelScope.launch {
            runCatching {
                val salt = PinHasher.generateSalt()
                val hash = PinHasher.hashPin(pin, salt)
                repository.updateUser(
                    current.copy(pinEnabled = true, pinHash = hash, pinSalt = salt)
                )
                _controls.value = _controls.value.copy(isPinUnlocked = true, pinError = null)
                _messages.tryEmit("Local PIN lock enabled")
            }.onFailure {
                _errorBanner.value = "Could not enable PIN lock."
            }
        }
    }

    fun disablePinLock() {
        val current = uiState.value.user ?: return
        viewModelScope.launch {
            runCatching {
                repository.updateUser(
                    current.copy(pinEnabled = false, pinHash = null, pinSalt = null)
                )
                _controls.value = _controls.value.copy(isPinUnlocked = true, pinError = null)
                _messages.tryEmit("PIN lock disabled")
            }.onFailure {
                _errorBanner.value = "Could not disable PIN lock."
            }
        }
    }

    fun verifyPin(pin: String) {
        val current = uiState.value.user ?: return
        val ok = PinHasher.verifyPin(pin, current.pinSalt, current.pinHash)
        if (ok) {
            _controls.value = _controls.value.copy(isPinUnlocked = true, pinError = null)
        } else {
            _controls.value = _controls.value.copy(pinError = "Incorrect PIN. Please try again.")
        }
    }

    fun clearPinError() {
        if (_controls.value.pinError != null) {
            _controls.value = _controls.value.copy(pinError = null)
        }
    }

    fun lockAppNow() {
        if (uiState.value.user?.pinEnabled == true) {
            _controls.value = _controls.value.copy(isPinUnlocked = false, pinError = null)
        }
    }

    fun clearAllExpenses() {
        viewModelScope.launch {
            runCatching {
                repository.clearAllExpensesAndBudgets()
                _messages.tryEmit("All expenses cleared")
            }.onFailure {
                _errorBanner.value = "Could not clear expenses."
            }
        }
    }

    fun notifyMessage(msg: String) {
        _messages.tryEmit(msg)
    }
}
