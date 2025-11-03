package com.finance.android.presentation.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.finance.android.presentation.component.TransactionItem
import com.finance.android.presentation.viewmodel.TransactionViewModel
import com.finance.android.presentation.viewmodel.TransactionViewModelFactory

@Composable
fun DashboardScreen(
    viewModel: TransactionViewModel = viewModel(factory = TransactionViewModelFactory())
) {
    val transactions by viewModel.transactions.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Финансовый обзор",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Карточка с общей статистикой
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Общие расходы", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "₽${transactions.sumOf { it.amount }}",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "${transactions.size} транзакций",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // Последние транзакции
        Text(
            text = "Последние операции",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        when {
            isLoading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }
            error != null -> {
                Text("Ошибка: $error", color = MaterialTheme.colorScheme.error)
            }
            transactions.isEmpty() -> {
                Text("Нет транзакций", style = MaterialTheme.typography.bodyMedium)
            }
            else -> {
                LazyColumn {
                    items(transactions.take(5)) { transaction ->
                        TransactionItem(transaction = transaction)
                    }
                }
            }
        }
    }
}