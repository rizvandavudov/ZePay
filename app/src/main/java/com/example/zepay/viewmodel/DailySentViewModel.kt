package com.example.zepay.viewmodel

import com.example.zepay.data.entities.DailySent
import com.example.zepay.repository.DailySentRepository
import com.example.zepay.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class DailySentViewModel @Inject constructor(
    private val repository: DailySentRepository
) : BaseViewModel() {

    val dailySentList: StateFlow<List<DailySent>> = repository
        .getAllDailySent()
        .map { result ->
            when (result) {
                is Result.Success -> {
                    _errorState.value = null // Clear error on success
                    _isLoading.value = false
                    result.data
                }
                is Result.Error -> {
                    _errorState.value = result.message ?: "Göndərilən pullar yüklənərkən xəta"
                    _isLoading.value = false
                    emptyList() // Return empty list instead of crashing
                }
                is Result.Loading -> {
                    _isLoading.value = true
                    emptyList() // Keep current state during loading
                }
            }
        }
        .asStateFlow(initialValue = emptyList())

    val totalSentAmount: StateFlow<Double> = repository
        .getTotalSentAmount()
        .map { result ->
            when (result) {
                is Result.Success -> {
                    _errorState.value = null // Clear error on success
                    result.data
                }
                is Result.Error -> {
                    _errorState.value = result.message ?: "Ümumi məbləğ hesablanarkən xəta"
                    -1.0 // Error indicator instead of 0.0
                }
                is Result.Loading -> {
                    _isLoading.value = true
                    -1.0 // Loading indicator
                }
            }
        }
        .asStateFlow(initialValue = 0.0)

    private val _errorState = MutableStateFlow<String?>(null)
    val errorState: StateFlow<String?> = _errorState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun insert(dailySent: DailySent) {
        launchJob {
            _isLoading.value = true
            _errorState.value = null

            when (val result = repository.insert(dailySent)) {
                is Result.Success -> {
                    _errorState.value = null
                    // Success - StateFlow will auto-update from repository
                }
                is Result.Error -> {
                    _errorState.value = result.message ?: "Göndərilən pul əlavə edilərkən xəta"
                }
                is Result.Loading -> {
                    // Already handled above
                }
            }

            _isLoading.value = false
        }
    }

    fun delete(dailySent: DailySent) {
        launchJob {
            _isLoading.value = true
            _errorState.value = null

            when (val result = repository.delete(dailySent)) {
                is Result.Success -> {
                    _errorState.value = null
                    // Success - StateFlow will auto-update from repository
                }
                is Result.Error -> {
                    _errorState.value = result.message ?: "Göndərilən pul silinərkən xəta"
                }
                is Result.Loading -> {
                    // Already handled above
                }
            }

            _isLoading.value = false
        }
    }

    fun clearError() {
        _errorState.value = null
    }
}