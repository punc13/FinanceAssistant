package com.finance.android.presentation.screen.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun NotificationSettings() {
    var enableNotifications by remember { mutableStateOf(true) }
    var vibrationEnabled by remember { mutableStateOf(true) }

    Card {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Уведомления",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Включение уведомлений
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Уведомления о новых транзакциях",
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = enableNotifications,
                    onCheckedChange = { enableNotifications = it }
                )
            }

            // Вибрация
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Вибрация",
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = vibrationEnabled && enableNotifications,
                    onCheckedChange = { vibrationEnabled = it },
                    enabled = enableNotifications
                )
            }
        }
    }
}