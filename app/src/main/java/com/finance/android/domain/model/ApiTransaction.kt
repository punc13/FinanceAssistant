package com.finance.android.domain.model

import com.finance.android.domain.enums.TransactionType
import com.google.gson.annotations.SerializedName

data class ApiTransaction(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("amount") val amount: Double,
    @SerializedName("currency") val currency: String,
    @SerializedName("category") val category: String,
    @SerializedName("merchant") val merchant: String,
    @SerializedName("date") val date: String,
    @SerializedName("sourceText") val sourceText: String,
    @SerializedName("userId") val userId: Long,
    @SerializedName(value = "transactionType") val transactionType: TransactionType
)
