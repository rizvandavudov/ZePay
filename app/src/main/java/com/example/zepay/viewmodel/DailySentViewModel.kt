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
                is Result.Success -> result.data
                is Result.Error -> emptyList()
                is Result.Loading -> emptyList()
            }
        }
        .asStateFlow(initialValue = emptyList())

    val totalSentAmount: StateFlow<Double> = repository
        .getTotalSentAmount()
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

    fun insert(dailySent: DailySent) {
        launchJob {
            _isLoading.value = true
            _errorState.value = null

            when (val result = repository.insert(dailySent)) {
                is Result.Success -> { /* Success */ }
                is Result.Error -> {
                    _errorState.value = result.message ?: "Göndərilən pul əlavə edilərkən xəta"
                }
                is Result.Loading -> { /* Loading */ }
            }

            _isLoading.value = false
        }
    }

    fun delete(dailySent: DailySent) {
        launchJob {
            _isLoading.value = true
            _errorState.value = null

            when (val result = repository.delete(dailySent)) {
                is Result.Success -> { /* Success */ }
                is Result.Error -> {
                    _errorState.value = result.message ?: "Göndərilən pul silinərkən xəta"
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