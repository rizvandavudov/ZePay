package com.example.zepay.viewmodel

import com.example.zepay.data.entities.DailyTaken
import com.example.zepay.repository.DailyTakenRepository
import com.example.zepay.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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
                is Result.Success -> result.data
                is Result.Error -> emptyList()
                is Result.Loading -> emptyList()
            }
        }
        .asStateFlow(initialValue = emptyList())

    val totalTakenAmount: StateFlow<Double> = repository
        .getTotalTakenAmount()
        .map { result ->
            when (result) {
                is Result.Success -> result.data
                is Result.Error -> 0.0
                is Result.Loading -> 0.0
            }
        }
        .asStateFlow(initialValue = 0.0)

    private val _errorState = MutableStateFlow<String?>(null)
    val errorState: StateFlow<String?> = _errorState.asStateFlow(initialValue = null)

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow(initialValue = false)

    fun insert(dailyTaken: DailyTaken) {
        launchJob {
            _isLoading.value = true
            _errorState.value = null

            when (val result = repository.insert(dailyTaken)) {
                is Result.Success -> { /* Success */ }
                is Result.Error -> {
                    _errorState.value = result.message ?: "Götürülən pul əlavə edilərkən xəta"
                }
                is Result.Loading -> { /* Loading */ }
            }

            _isLoading.value = false
        }
    }

    fun delete(dailyTaken: DailyTaken) {
        launchJob {
            _isLoading.value = true
            _errorState.value = null

            when (val result = repository.delete(dailyTaken)) {
                is Result.Success -> { /* Success */ }
                is Result.Error -> {
                    _errorState.value = result.message ?: "Götürülən pul silinərkən xəta"
                }
                is Result.Loading -> { /* Loading */ }
            }

            _isLoading.value = false
        }
    }

    fun clearError() {
        _errorState.value = null
    }
}