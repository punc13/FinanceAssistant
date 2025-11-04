package com.finance.android.domain.model

data class DashboardData(
    val totalSpent: Double,
    val totalIncome: Double,
    val spendingByCategory: Map<String, Double>,
    val recentTransactions: List<Transaction>,
    val monthlyTrend: List<MonthlyStat>
)
