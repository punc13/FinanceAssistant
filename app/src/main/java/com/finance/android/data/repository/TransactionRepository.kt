package com.finance.android.data.repository

import com.finance.android.data.api.RetrofitClient
import com.finance.android.data.api.TransactionApi
import com.finance.android.domain.model.ApiSmsParseRequest
import com.finance.android.domain.model.ApiTransaction
import com.finance.android.domain.model.Transaction
import com.finance.android.domain.model.SmsParseRequest

class TransactionRepository {

    private val api: TransactionApi = RetrofitClient.transactionApi

    suspend fun parseSms(smsText: String, userId: Long): Result<Transaction> {
        return try {
            val request = ApiSmsParseRequest(smsText, userId)
            val response = api.parseSms(request)
            Result.success(response.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTransactions(userId: Long): Result<List<Transaction>> {
        return try {
            val response = api.getTransactions(userId)
            Result.success(response.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTransaction(id: Long): Result<Transaction> {
        return try {
            val response = api.getTransaction(id)
            Result.success(response.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

// Extension functions для конвертации между data и domain моделями
private fun ApiTransaction.toDomain(): Transaction {
    return Transaction(
        id = id,
        amount = amount,
        currency = currency,
        category = category,
        merchant = merchant,
        date = date,
        sourceText = sourceText,
        userId = userId
    )
}

private fun ApiSmsParseRequest.toDomain(): SmsParseRequest {
    return SmsParseRequest(
        smsText = smsText,
        userId = userId
    )
}