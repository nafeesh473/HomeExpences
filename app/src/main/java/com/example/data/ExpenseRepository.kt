package com.example.data

import com.example.data.local.AppDatabase
import com.example.data.local.BudgetEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.FamilyEntity
import com.example.data.local.MemberEntity
import com.example.data.local.UserEntity
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val database: AppDatabase) {
    private val userDao = database.userDao()
    private val familyDao = database.familyDao()
    private val memberDao = database.memberDao()
    private val expenseDao = database.expenseDao()
    private val budgetDao = database.budgetDao()

    val userFlow: Flow<UserEntity?> = userDao.observeUser()
    val familyFlow: Flow<FamilyEntity?> = familyDao.observeFamily()
    val membersFlow: Flow<List<MemberEntity>> = memberDao.observeAllMembers()
    val expensesFlow: Flow<List<ExpenseEntity>> = expenseDao.observeAllExpenses()
    val budgetsFlow: Flow<List<BudgetEntity>> = budgetDao.observeAllBudgets()

    suspend fun saveUser(user: UserEntity): Long = userDao.insertUser(user)

    suspend fun updateUser(user: UserEntity) = userDao.updateUser(user)

    suspend fun setActiveMode(userId: Int, mode: String) = userDao.updateActiveMode(userId, mode)

    suspend fun createOrUpdateFamily(familyName: String): Int {
        val existing = familyDao.getFamily()
        return if (existing == null) {
            familyDao.insertFamily(FamilyEntity(familyName = familyName)).toInt()
        } else {
            familyDao.updateFamily(existing.copy(familyName = familyName))
            existing.id
        }
    }

    suspend fun addMember(familyId: Int, name: String, relation: String): Long {
        return memberDao.insertMember(
            MemberEntity(familyId = familyId, name = name, relation = relation)
        )
    }

    suspend fun updateMember(member: MemberEntity) = memberDao.updateMember(member)

    suspend fun deleteMember(member: MemberEntity) = memberDao.deleteMember(member)

    suspend fun saveExpense(expense: ExpenseEntity): Long = expenseDao.insertExpense(expense)

    suspend fun updateExpense(expense: ExpenseEntity) = expenseDao.updateExpense(expense)

    suspend fun deleteExpense(expense: ExpenseEntity) = expenseDao.deleteExpense(expense)

    suspend fun upsertBudget(mode: String, month: String, amount: Double) {
        val existing = budgetDao.getBudget(mode, month)
        if (existing != null) {
            budgetDao.upsertBudget(existing.copy(amount = amount))
        } else {
            budgetDao.upsertBudget(BudgetEntity(mode = mode, month = month, amount = amount))
        }
    }

    suspend fun clearAllExpensesAndBudgets() {
        expenseDao.deleteAll()
        budgetDao.deleteAll()
    }

    suspend fun resetAllData() {
        expenseDao.deleteAll()
        budgetDao.deleteAll()
        memberDao.deleteAll()
        familyDao.deleteAll()
        userDao.deleteAll()
    }
}
