package com.finance.android.data.api

import com.finance.android.domain.model.ApiSmsParseRequest
import com.finance.android.domain.model.ApiTransaction
import com.finance.android.domain.model.DashboardData
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface TransactionApi {

    @POST("sms/parse-sms")
    suspend fun parseSms(@Body request: ApiSmsParseRequest): ApiTransaction

    @GET("transactions")
    suspend fun getTransactions(@Query("userId") userId: Long): List<ApiTransaction>

    @GET("transactions/{id}")
    suspend fun getTransaction(@Path("id") id: Long): ApiTransaction

    @GET("analytics/dashboard")
    suspend fun getDashboard(@Query("userId") userId: Long): DashboardData
}