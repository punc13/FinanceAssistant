package com.finance.android.domain.model

import com.finance.android.domain.enums.TransactionType


data class Transaction(
    val id: Long? = null,
    val amount: Double,
    val currency: String,
    val category: String,
    val merchant: String,
    val date: String,
    val sourceText: String,
    val userId: Long,
    val transactionType: TransactionType
)
