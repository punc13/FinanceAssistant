package com.finance.android.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finance.android.data.repository.TransactionRepository
import com.finance.android.domain.model.DashboardData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AnalyticsViewModel(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _dashboardData = MutableStateFlow<DashboardData?>(null)
    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)

    val dashboardData: StateFlow<DashboardData?> = _dashboardData.asStateFlow()
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    val error: StateFlow<String?> = _error.asStateFlow()

    fun loadDashboard(userId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val data = transactionRepository.getDashboard(userId)
                _dashboardData.value = data
            } catch (e: Exception) {
                _error.value = "Ошибка загрузки аналитики: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}