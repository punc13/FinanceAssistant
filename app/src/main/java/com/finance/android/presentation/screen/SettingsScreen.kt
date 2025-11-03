package com.finance.android.presentation.screen

import android.content.Context
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.finance.android.presentation.screen.settings.AccessibilitySettings
import com.finance.android.presentation.screen.settings.AdditionalSettings
import com.finance.android.presentation.screen.settings.AppInfo
import com.finance.android.presentation.screen.settings.NotificationSettings

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    var isAccessibilityEnabled by remember { mutableStateOf(isFinanceAccessibilityEnabled(context)) }

    // Добавляем отслеживание жизненного цикла для обновления статуса
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                // Обновляем статус при каждом возвращении на экран
                isAccessibilityEnabled = isFinanceAccessibilityEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Настройки",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 1. Настройки Accessibility - теперь значение будет автоматически обновляться
        AccessibilitySettings(
            isAccessibilityEnabled = isAccessibilityEnabled,
            context = context
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Настройки уведомлений
        NotificationSettings()

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Настройки API
        AdditionalSettings()

        Spacer(modifier = Modifier.height(16.dp))

        // 4. Информация о приложении
        AppInfo()
    }
}

/**
 * Проверяет, включен ли Accessibility Service
 */
fun isFinanceAccessibilityEnabled(context: Context): Boolean {
    try {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: ""

        // Проверяем, содержится ли наш сервис в списке включенных
        val packageName = context.packageName

        val serviceName2 = "$packageName/com.finance.android.data.local.accessibility.FinanceAccessibilityService"

        return enabledServices.contains(serviceName2)
    } catch (e: Exception) {
        println("DEBUG: Error checking accessibility: ${e.message}")
        return false
    }
}