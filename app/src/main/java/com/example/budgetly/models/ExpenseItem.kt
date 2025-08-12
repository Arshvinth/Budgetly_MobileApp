package com.example.budgetly.models

data class ExpenseItem(
    val date: String,
    val title: String,
    val amount: String,
    val category: String
)