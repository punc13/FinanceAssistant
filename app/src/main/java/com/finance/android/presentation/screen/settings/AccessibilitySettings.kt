package com.finance.android.presentation.screen.settings

import android.content.Context
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AccessibilitySettings(
    isAccessibilityEnabled: Boolean,
    context: Context
) {
    Card {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Автоматический парсинг SMS",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isAccessibilityEnabled) "✅ Сервис активен"
                else "❌ Сервис отключен",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isAccessibilityEnabled) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error
            )

            Text(
                text = "Включите доступность для автоматического чтения банковских SMS",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    openAccessibilitySettings(context)
                }
            ) {
                Text(if (isAccessibilityEnabled) "Перенастроить доступность" else "Включить доступность")
            }
        }
    }
}

// Функция для открытия настроек доступности (должна быть у вас уже реализована)
fun openAccessibilitySettings(context: Context) {
    val intent = android.content.Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
    context.startActivity(intent)
}