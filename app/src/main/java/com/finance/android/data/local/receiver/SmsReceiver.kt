package com.finance.android.data.local.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import androidx.work.WorkManager
import com.finance.android.data.local.worker.createSmsParseWorkRequest

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val smsMessages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            var smsBody = ""

            for (message in smsMessages) {
                smsBody += message.messageBody
            }

            // Фильтруем только банковские SMS
            if (isBankSms(smsBody)) {
                val workRequest = createSmsParseWorkRequest(smsBody)
                WorkManager.getInstance(context).enqueue(workRequest)
            }
        }
    }

    private fun isBankSms(smsBody: String): Boolean {
        val bankKeywords = listOf("банк", "покупка", "списание", "оплата", "перевод", "счет")
        return bankKeywords.any { keyword ->
            smsBody.contains(keyword, ignoreCase = true)
        }
    }
}