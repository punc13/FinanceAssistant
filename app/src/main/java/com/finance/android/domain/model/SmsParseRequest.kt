package com.finance.android.domain.model

data class SmsParseRequest(
    val smsText: String,
    val userId: Long
)
