package com.finance.android.data.local.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.finance.android.data.repository.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.java.KoinJavaComponent.inject

class SmsParseWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val repository: TransactionRepository by inject(TransactionRepository::class.java)

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                val smsText = inputData.getString("sms_text") ?: return@withContext Result.failure()
                val userId = inputData.getLong("user_id", 1L) // TODO: Заменить на реальный userId
                val result = repository.parseSms(smsText, userId)

                if (result.isSuccess) {
                    // Успешно распарсили транзакцию
                    Result.success()
                } else {
                    // Ошибка парсинга
                    Result.failure()
                }
            } catch (_: Exception) {
                Result.failure()
            }
        }
    }
}

// Extension для удобного создания WorkRequest
fun createSmsParseWorkRequest(smsText: String, userId: Long = 1L) =
    OneTimeWorkRequestBuilder<SmsParseWorker>()
        .setInputData(
            workDataOf(
                "sms_text" to smsText,
                "user_id" to userId
            )
        )
        .build()