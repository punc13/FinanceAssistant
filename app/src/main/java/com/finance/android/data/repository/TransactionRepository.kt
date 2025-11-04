package com.finance.android.data.repository

import android.os.Build
import androidx.annotation.RequiresApi
import com.finance.android.data.api.TransactionApi
import com.finance.android.domain.enums.TransactionType
import com.finance.android.domain.model.ApiSmsParseRequest
import com.finance.android.domain.model.ApiTransaction
import com.finance.android.domain.model.DashboardData
import com.finance.android.domain.model.MonthlyStat
import com.finance.android.domain.model.Transaction
import com.finance.android.domain.model.SmsParseRequest
import kotlin.collections.emptyList
import kotlin.math.absoluteValue

class TransactionRepository(
    private val api: TransactionApi
) {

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

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getDashboard(userId: Long): DashboardData {
        return try {
            println("🔄 DEBUG: Trying to fetch dashboard from API...")
            val response = api.getDashboard(userId)
            println("✅ DEBUG: Successfully got data from API")
            println("   Total spent: ${response.totalSpent}")
            println("   Total income: ${response.totalIncome}")
            println("   Spending by category: ${response.spendingByCategory}")
            response
        } catch (e: Exception) {
            println("❌ DEBUG: API call failed, using fallback: ${e.message}")
            // Fallback на локальные расчеты если API недоступен
            val transactions = getTransactions(userId).getOrElse { emptyList() }

            // ДЛЯ ОТЛАДКИ - посмотрим все транзакции
            println("🔍 DEBUG Fallback transactions:")
            transactions.forEach { transaction ->
                println("   Transaction: type=${transaction.transactionType}, category=${transaction.category}, amount=${transaction.amount}")
            }

            val totalSpent = transactions.filter { it.transactionType == TransactionType.EXPENSE }.sumOf { it.amount }.absoluteValue
            val totalIncome = transactions.filter { it.transactionType == TransactionType.INCOME }.sumOf { it.amount }

            val spendingByCategory = transactions
                .filter { it.transactionType == TransactionType.EXPENSE }
                .groupBy { it.category }
                .mapValues { (_, categoryTransactions) ->
                    categoryTransactions.sumOf { it.amount }.absoluteValue
                }

            println("🔍 DEBUG Fallback results:")
            println("   Total spent: $totalSpent")
            println("   Total income: $totalIncome")
            println("   Spending by category: $spendingByCategory")

            val recentTransactions = transactions.take(5)
            val monthlyTrend = calculateMonthlyTrend(transactions)

            DashboardData(
                totalSpent = totalSpent,
                totalIncome = totalIncome,
                spendingByCategory = spendingByCategory,
                recentTransactions = recentTransactions,
                monthlyTrend = monthlyTrend
            )
        }
    }

    // Новая функция для расчета месячных трендов
    @RequiresApi(Build.VERSION_CODES.O)
    private fun calculateMonthlyTrend(transactions: List<Transaction>): List<MonthlyStat> {
        return transactions
            .groupBy { transaction ->
                // Группируем по году-месяцу (например "2024-01")
                val date = try {
                    java.time.Instant.parse(transaction.date)
                } catch (e: Exception) {
                    java.time.Instant.now()
                }
                "${date.atZone(java.time.ZoneId.systemDefault()).year}-${date.atZone(java.time.ZoneId.systemDefault()).monthValue.toString().padStart(2, '0')}"
            }
            .map { (month, monthTransactions) ->
                val monthlySpent = monthTransactions.filter { it.amount < 0 }.sumOf { it.amount }.absoluteValue
                val monthlyIncome = monthTransactions.filter { it.amount > 0 }.sumOf { it.amount }

                MonthlyStat(
                    month = month,
                    totalSpent = monthlySpent,
                    totalIncome = monthlyIncome
                )
            }
            .sortedByDescending { it.month } // Сортируем от новых к старым
            .take(6) // Берем последние 6 месяцев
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
        userId = userId,
        transactionType = transactionType
    )
}

private fun ApiSmsParseRequest.toDomain(): SmsParseRequest {
    return SmsParseRequest(
        smsText = smsText,
        userId = userId
    )
}