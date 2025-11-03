package com.finance.android.presentation.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.finance.android.presentation.viewmodel.TransactionViewModel
import com.finance.android.presentation.viewmodel.TransactionViewModelFactory

@Composable
fun ParseSmsScreen(
    viewModel: TransactionViewModel = viewModel(factory = TransactionViewModelFactory())
) {
    var smsText by remember { mutableStateOf("") }
    val isLoading by viewModel.isLoading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Парсинг SMS",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = smsText,
            onValueChange = { smsText = it },
            label = { Text("Введите SMS от банка") },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Например: Покупка 1500.50 RUB в Магнит") },
            maxLines = 3
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (smsText.isNotBlank()) {
                    viewModel.parseSms(smsText, userId = 1) // TODO: Заменить на реальный userId
                }
            },
            enabled = smsText.isNotBlank() && !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isLoading) "Парсим..." else "Распознать транзакцию")
        }
    }
}