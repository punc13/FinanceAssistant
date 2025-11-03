package com.finance.android.presentation.screen.settings

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel
import com.finance.android.presentation.viewmodel.SettingsViewModel

@Composable
fun AdditionalSettings() {
    val viewModel: SettingsViewModel = koinViewModel()
    val context = LocalContext.current

    // Получаем состояние из ViewModel
    val apiUrl by viewModel.apiUrl.collectAsState()
    val userId by viewModel.userId.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isSaved by viewModel.isSaved.collectAsState()

    // Локальное состояние для текстовых полей
    var localApiUrl by remember { mutableStateOf(apiUrl) }
    var localUserId by remember { mutableStateOf(userId) }

    // Синхронизируем локальное состояние с состоянием из ViewModel
    LaunchedEffect(apiUrl) {
        localApiUrl = apiUrl
    }
    LaunchedEffect(userId) {
        localUserId = userId
    }

    // Показываем Toast при успешном сохранении
    LaunchedEffect(isSaved) {
        if (isSaved) {
            Toast.makeText(context, "Настройки сохранены", Toast.LENGTH_SHORT).show()
        }
    }

    Card {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Настройки API",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Поле для URL API
            OutlinedTextField(
                value = localApiUrl,
                onValueChange = {
                    localApiUrl = it
                    viewModel.updateApiUrl(it)
                },
                label = { Text("URL API") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Поле для User ID
            OutlinedTextField(
                value = localUserId,
                onValueChange = {
                    localUserId = it
                    viewModel.updateUserId(it)
                },
                label = { Text("User ID") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    viewModel.saveSettings()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && localApiUrl.isNotEmpty() && localUserId.isNotEmpty()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Сохранение...")
                } else {
                    Text("Сохранить настройки")
                }
            }

            // Показываем статус сохранения
            if (isSaved) {
                Text(
                    text = "✓ Настройки сохранены",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}