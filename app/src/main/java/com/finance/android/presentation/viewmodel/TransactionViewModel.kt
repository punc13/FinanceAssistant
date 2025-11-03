package com.finance.android.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finance.android.data.repository.TransactionRepository
import com.finance.android.domain.model.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TransactionViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadTransactions(1) // TODO: Заменить на реальный userId
    }

    fun loadTransactions(userId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = repository.getTransactions(userId)
                if (result.isSuccess) {
                    _transactions.value = result.getOrThrow()
                } else {
                    _error.value = result.exceptionOrNull()?.message
                }
            } catch (e: Exception) {
                _error.value = "Ошибка загрузки: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun parseSms(smsText: String, userId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repository.parseSms(smsText, userId)
                if (result.isSuccess) {
                    // Обновляем список транзакций после парсинга
                    loadTransactions(userId)
                } else {
                    _error.value = result.exceptionOrNull()?.message
                }
            } catch (e: Exception) {
                _error.value = "Ошибка парсинга SMS: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}