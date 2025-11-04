package com.finance.android.di

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.finance.android.data.api.RetrofitClient
import com.finance.android.data.repository.SettingsRepository
import com.finance.android.data.repository.TransactionRepository
import com.finance.android.presentation.viewmodel.SettingsViewModel
import com.finance.android.presentation.viewmodel.TransactionViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import androidx.datastore.preferences.core.Preferences
import com.finance.android.presentation.viewmodel.AnalyticsViewModel

val appModule = module {

    // DataStore
    single<DataStore<Preferences>> {
        PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler(
                produceNewData = { emptyPreferences() }
            ),
            produceFile = { androidContext().preferencesDataStoreFile("settings") }
        )
    }

    // API сервисы
    single { RetrofitClient.transactionApi }

    // Репозитории
    single { TransactionRepository(get()) }
    single { SettingsRepository(get()) }

    // ViewModels
    viewModel { TransactionViewModel(get()) }
    viewModel { SettingsViewModel(get()) }
    viewModel { AnalyticsViewModel(get()) }
}