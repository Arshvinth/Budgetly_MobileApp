package com.example.budgetly.models

data class BudgetItem(
    var salary: Int,
    var business: Int,
    var otherIncome: Int,
    var food: Int,
    var transport: Int,
    var bills: Int,
    var entertainment: Int,
    var otherExpense: Int
) {
    fun getTotalIncome(): Int = salary + business + otherIncome
    fun getTotalExpenses(): Int = food + transport + bills + entertainment + otherExpense
    fun getBalance(): Int = getTotalIncome() - getTotalExpenses()
}
