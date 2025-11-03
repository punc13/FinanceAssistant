package com.finance.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.finance.android.data.repository.TransactionRepository
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Временная простая тема
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ApiTestScreen()
                }
            }
        }
    }
}

@Composable
fun ApiTestScreen() {
    val repository = TransactionRepository()
    val coroutineScope = rememberCoroutineScope()

    var isLoading by remember { mutableStateOf(false) }
    var resultText by remember { mutableStateOf("Нажмите кнопку для теста API") }
    var transactions by remember { mutableStateOf<List<String>>(emptyList()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Finance Assistant",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                isLoading = true
                resultText = "Тестируем соединение с бэкендом..."

                coroutineScope.launch {
                    try {
                        // Тест получения транзакций
                        val result = repository.getTransactions(1)
                        if (result.isSuccess) {
                            val transactionsList = result.getOrThrow()
                            transactions = transactionsList.map {
                                "${it.merchant}: ${it.amount} ${it.currency}"
                            }
                            resultText = "✅ Успешно! Получено ${transactionsList.size} транзакций"
                        } else {
                            resultText = "❌ Ошибка: ${result.exceptionOrNull()?.message}"
                        }
                    } catch (e: Exception) {
                        resultText = "❌ Ошибка соединения: ${e.message}"
                    } finally {
                        isLoading = false
                    }
                }
            },
            enabled = !isLoading
        ) {
            Text(if (isLoading) "Тестируем..." else "Тест API")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = resultText,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (transactions.isNotEmpty()) {
            Text(
                text = "Транзакции:",
                style = MaterialTheme.typography.bodyLarge
            )
            transactions.forEach { transaction ->
                Text(
                    text = "• $transaction",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ApiTestScreenPreview() {
    MaterialTheme {
        ApiTestScreen()
    }
}