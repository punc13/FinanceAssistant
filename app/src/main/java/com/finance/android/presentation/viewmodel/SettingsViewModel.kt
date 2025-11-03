package com.finance.android.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finance.android.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _apiUrl = MutableStateFlow("")
    private val _userId = MutableStateFlow("")
    private val _isLoading = MutableStateFlow(false)
    private val _isSaved = MutableStateFlow(false)

    val apiUrl: StateFlow<String> = _apiUrl.asStateFlow()
    val userId: StateFlow<String> = _userId.asStateFlow()
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    val isSaved: StateFlow<Boolean> = _isSaved.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            settingsRepository.apiUrl.collect { apiUrl ->
                _apiUrl.value = apiUrl
            }
        }
        viewModelScope.launch {
            settingsRepository.userId.collect { userId ->
                _userId.value = userId
            }
        }
    }

    fun updateApiUrl(apiUrl: String) {
        _apiUrl.value = apiUrl
        _isSaved.value = false
    }

    fun updateUserId(userId: String) {
        _userId.value = userId
        _isSaved.value = false
    }

    fun saveSettings() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                settingsRepository.saveApiUrl(_apiUrl.value)
                settingsRepository.saveUserId(_userId.value)
                _isSaved.value = true
            } catch (e: Exception) {
                // Обработка ошибки
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }
}