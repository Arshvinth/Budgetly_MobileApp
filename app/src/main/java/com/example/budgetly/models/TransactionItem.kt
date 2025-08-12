package com.example.budgetly.models

data class TransactionItem(
    val title: String,
    val amount: String,
    val date: String,
    val category: String,
    val type: String  // "Income" or "Expense"
)