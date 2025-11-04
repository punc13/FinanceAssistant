// presentation/screen/DashboardScreen.kt
package com.finance.android.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finance.android.domain.model.DashboardData
import com.finance.android.domain.model.MonthlyStat
import com.finance.android.presentation.component.TransactionItem
import com.finance.android.presentation.viewmodel.AnalyticsViewModel
import com.finance.android.presentation.viewmodel.TransactionViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun DashboardScreen(
    analyticsViewModel: AnalyticsViewModel = koinViewModel(),
    transactionViewModel: TransactionViewModel = koinViewModel()
) {
    val dashboardData by analyticsViewModel.dashboardData.collectAsState()
    val isLoading by analyticsViewModel.isLoading.collectAsState()
    val analyticsError by analyticsViewModel.error.collectAsState()
    val transactions by transactionViewModel.transactions.collectAsState()
    val transactionsError by transactionViewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        analyticsViewModel.loadDashboard(userId = 1L) // TODO: заменить на реальный userId
        transactionViewModel.loadTransactions(userId = 1L)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                item {
                    // Показываем ошибки, если есть
                    if (analyticsError != null) {
                        Text(
                            text = analyticsError!!,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }

                    Text(
                        text = "Финансовый обзор",
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                // Карточка с основной статистикой
                item {
                    MainStatsCard(dashboardData)
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Расходы по категориям
                item {
                    dashboardData?.spendingByCategory?.let { spendingByCategory ->
                        if (spendingByCategory.isNotEmpty()) {
                            SpendingByCategoryCard(spendingByCategory)
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }

                // Последние транзакции
                item {
                    Text(
                        text = "Последние операции",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    if (transactionsError != null) {
                        Text(
                            text = "Ошибка загрузки транзакций: $transactionsError",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }

                if (transactions.isNotEmpty()) {
                    items(transactions.take(5)) { transaction ->
                        TransactionItem(transaction = transaction)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                } else {
                    item {
                        Text(
                            text = "Нет транзакций",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MainStatsCard(dashboardData: DashboardData?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Заголовок
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Savings,
                    contentDescription = "Статистика",
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Общая статистика",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            // Доходы и расходы
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem(
                    title = "Доходы",
                    amount = dashboardData?.totalIncome ?: 0.0,
                    icon = Icons.Default.ArrowUpward,
                    color = Color(0xFF4CAF50)
                )
                StatItem(
                    title = "Расходы",
                    amount = dashboardData?.totalSpent ?: 0.0,
                    icon = Icons.Default.ArrowDownward,
                    color = Color(0xFFF44336)
                )
            }

            // Баланс
            Spacer(modifier = Modifier.height(16.dp))
            val balance = (dashboardData?.totalIncome ?: 0.0) - (dashboardData?.totalSpent ?: 0.0)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Баланс",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "₽${balance.toInt()}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (balance >= 0) Color(0xFF4CAF50) else Color(0xFFF44336)
                )
            }
        }
    }
}

@Composable
private fun StatItem(title: String, amount: Double, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(16.dp),
                tint = color
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "₽${amount.toInt()}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun SpendingByCategoryCard(spendingByCategory: Map<String, Double>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Заголовок
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                    contentDescription = "Расходы по категориям",
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Расходы по категориям",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            // Список категорий
            val totalSpending = spendingByCategory.values.sum()
            spendingByCategory.entries.sortedByDescending { it.value }.forEach { (category, amount) ->
                CategoryProgressItem(
                    category = category,
                    amount = amount,
                    total = totalSpending,
                    progressColor = getCategoryColor(category)
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun CategoryProgressItem(category: String, amount: Double, total: Double, progressColor: Color) {
    val percentage = if (total > 0) (amount / total) else 0.0

    Column {
        // Заголовок категории и сумма
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = category,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "₽${amount.toInt()}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Прогресс бар и процент
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(percentage.toFloat())
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(progressColor)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "${(percentage * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun MonthlyTrendsCard(monthlyTrend: List<MonthlyStat>) {
    if (monthlyTrend.isNotEmpty()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Динамика по месяцам",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                monthlyTrend.forEach { monthStat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(monthStat.month, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "₽${monthStat.totalSpent.toInt()}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFF44336)
                        )
                        Text(
                            "₽${monthStat.totalIncome.toInt()}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF4CAF50)
                        )
                    }
                }
            }
        }
    }
}

private fun getCategoryColor(category: String): Color {
    return when (category) {
        "Продукты" -> Color(0xFF4CAF50)
        "Транспорт" -> Color(0xFF2196F3)
        "Еда вне дома" -> Color(0xFFFF9800)
        "Здоровье" -> Color(0xFFE91E63)
        "Развлечения" -> Color(0xFF9C27B0)
        else -> Color(0xFF607D8B)
    }
}