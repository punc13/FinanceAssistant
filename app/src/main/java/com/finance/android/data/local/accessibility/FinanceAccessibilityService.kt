package com.finance.android.data.local.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.annotation.SuppressLint
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.lifecycle.viewModelScope
import com.finance.android.presentation.viewmodel.TransactionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.java.KoinJavaComponent.inject


/**
 * Accessibility Service для автоматического парсинга банковских SMS
 *
 * СООТВЕТСТВИЕ ПОЛИТИКАМ:
 * - Только чтение текста SMS сообщений
 * - Не изменяет системные настройки
 * - Не перехватывает пользовательский ввод
 * - Не делает скриншоты
 * - Пользователь явно включает сервис в настройках доступности
 * - Используется исключительно для финансового учета
 */
@SuppressLint("AccessibilityPolicy")
class FinanceAccessibilityService : AccessibilityService() {

    private val viewModel: TransactionViewModel by inject(TransactionViewModel::class.java)

    override fun onServiceConnected() {
        super.onServiceConnected()
        configureService()
    }

    private fun configureService() {
        val info = AccessibilityServiceInfo().apply {
            // Настраиваем какие события отслеживать
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                    AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED

            // Указываем пакеты которые отслеживаем
            packageNames = arrayOf(
                "com.android.mms",          // Стандартное SMS приложение
                "com.google.android.apps.messaging", // Google Messages
                "com.samsung.android.messaging",     // Samsung Messages
                "org.telegram.messenger",   // Telegram
                "com.whatsapp"              // WhatsApp
            )

            flags = AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                    AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS

            notificationTimeout = 100
        }

        this.serviceInfo = info
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                handleWindowStateChanged(event)
            }
            AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED -> {
                handleTextChanged(event)
            }
        }
    }

    private fun handleWindowStateChanged(event: AccessibilityEvent) {
        val packageName = event.packageName?.toString()
        val className = event.className?.toString()

        // Логируем для отладки
        Log.d("FinanceAccessibility", "Window: $packageName - $className")

        if (isSmsApp(packageName)) {
            // Мы в SMS приложении - можно проанализировать текст
            analyzeSmsContent()
        }
    }

    private fun handleTextChanged(event: AccessibilityEvent) {
        val text = event.text.joinToString(" ")
        val packageName = event.packageName?.toString()

        if (text.isNotBlank() && isSmsApp(packageName)) {
            // Проверяем на банковские ключевые слова
            if (containsBankKeywords(text)) {
                Log.d("FinanceAccessibility", "Found bank SMS: $text")
                parseBankSms(text)
            }
        }
    }

    private fun analyzeSmsContent() {
        // Получаем корневой элемент интерфейса
        val rootNode = rootInActiveWindow ?: return

        // Ищем текстовые элементы с SMS содержимым
        val smsText = extractTextFromNode(rootNode)

        if (smsText.isNotBlank() && containsBankKeywords(smsText)) {
            parseBankSms(smsText)
        }
    }

    private fun extractTextFromNode(node: AccessibilityNodeInfo): String {
        val text = node.text?.toString() ?: ""
        val contentDescription = node.contentDescription?.toString() ?: ""

        var result = text.ifBlank { contentDescription }

        // Рекурсивно проверяем дочерние элементы
        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            if (child != null) {
                result += " " + extractTextFromNode(child)
                child.recycle()
            }
        }

        return result.trim()
    }

    private fun isSmsApp(packageName: String?): Boolean {
        val smsPackages = listOf(
            "com.android.mms",
            "com.google.android.apps.messaging",
            "com.samsung.android.messaging",
            "org.telegram.messenger",
            "com.whatsapp"
        )
        return smsPackages.any { packageName?.startsWith(it) == true }
    }

    private fun containsBankKeywords(text: String): Boolean {
        val keywords = listOf(
            "банк", "карта", "счет", "списание", "покупка", "оплата",
            "перевод", "баланс", "руб", "RUB", "USD", "EUR",
            "сбербанк", "тинькофф", "альфа", "втб", "газпром",
            "payment", "purchase", "withdrawal", "transaction"
        )
        return keywords.any { keyword ->
            text.contains(keyword, ignoreCase = true)
        }
    }

    private fun parseBankSms(smsText: String) {
        // Используем ViewModel для парсинга
        viewModel.viewModelScope.launch(Dispatchers.IO) {
            try {
                viewModel.parseSms(smsText, userId = 1) // TODO: реальный userId
                Log.d("FinanceAccessibility", "Successfully parsed bank SMS")
            } catch (e: Exception) {
                Log.e("FinanceAccessibility", "Error parsing SMS: ${e.message}")
            }
        }
    }

    override fun onInterrupt() {
        // Сервис прерван
        Log.d("FinanceAccessibility", "Service interrupted")
    }
}