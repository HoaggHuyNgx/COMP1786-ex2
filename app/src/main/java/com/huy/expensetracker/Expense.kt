package com.huy.expensetracker

data class Expense(
    val id: Long = 0,
    val name: String,
    val amount: Double,
    val date: String,
    val category: String
)
