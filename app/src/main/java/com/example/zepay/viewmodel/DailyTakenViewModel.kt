package com.example.zepay.viewmodel

import com.example.zepay.data.entities.DailyTaken
import com.example.zepay.repository.DailyTakenRepository
import com.example.zepay.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class DailyTakenViewModel @Inject constructor(
    private val repository: DailyTakenRepository
) : BaseViewModel() {

    val dailyTakenList: StateFlow<List<DailyTaken>> = repository
        .getAllDailyTaken()
        .map { result ->
            when (result) {
                is Result.Success -> {
                    _errorState.value = null // Clear error on success
                    _isLoading.value = false
                    result.data
                }
                is Result.Error -> {
                    _errorState.value = result.message ?: "Götürülən pullar yüklənərkən xəta"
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

    val totalTakenAmount: StateFlow<Double> = repository
        .getTotalTakenAmount()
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

    fun insert(dailyTaken: DailyTaken) {
        launchJob {
            _isLoading.value = true
            _errorState.value = null

            when (val result = repository.insert(dailyTaken)) {
                is Result.Success -> {
                    _errorState.value = null
                    // Success - StateFlow will auto-update from repository
                }
                is Result.Error -> {
                    _errorState.value = result.message ?: "Götürülən pul əlavə edilərkən xəta"
                }
                is Result.Loading -> {
                    // Already handled above
                }
            }

            _isLoading.value = false
        }
    }

    fun delete(dailyTaken: DailyTaken) {
        launchJob {
            _isLoading.value = true
            _errorState.value = null

            when (val result = repository.delete(dailyTaken)) {
                is Result.Success -> {
                    _errorState.value = null
                    // Success - StateFlow will auto-update from repository
                }
                is Result.Error -> {
                    _errorState.value = result.message ?: "Götürülən pul silinərkən xəta"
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