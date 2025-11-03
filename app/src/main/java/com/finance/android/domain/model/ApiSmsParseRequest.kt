package com.finance.android.domain.model

import com.google.gson.annotations.SerializedName

data class ApiSmsParseRequest(
    @SerializedName("smsText") val smsText: String,
    @SerializedName("userId") val userId: Long
)
