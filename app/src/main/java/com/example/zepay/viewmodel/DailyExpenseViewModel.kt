package com.example.zepay.viewmodel

import com.example.zepay.data.entities.DailyExpense
import com.example.zepay.repository.DailyExpenseRepository
import com.example.zepay.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class DailyExpenseViewModel @Inject constructor(
    private val repository: DailyExpenseRepository
) : BaseViewModel() {

    // Fixed: Repository artıq Result<List<DailyExpense>> qaytarır
    val dailyExpenseList: StateFlow<List<DailyExpense>> = repository
        .getAllDailyExpenses()
        .map { result ->
            when (result) {
                is Result.Success -> result.data
                is Result.Error -> emptyList()
                is Result.Loading -> emptyList()
            }
        }
        .asStateFlow(initialValue = emptyList())

    // Fixed: Repository artıq Result<Double> qaytarır
    val totalExpenseAmount: StateFlow<Double> = repository
        .getTotalExpenseAmount()
        .map { result ->
            when (result) {
                is Result.Success -> result.data
                is Result.Error -> 0.0
                is Result.Loading -> 0.0
            }
        }
        .asStateFlow(initialValue = 0.0)

    // Error state management
    private val _errorState = MutableStateFlow<String?>(null)
    val errorState: StateFlow<String?> = _errorState.asStateFlow(initialValue = null)

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow(initialValue = false)

    fun insert(expense: DailyExpense) {
        launchJob {
            _isLoading.value = true
            _errorState.value = null

            when (val result = repository.insert(expense)) {
                is Result.Success -> { /* Success */ }
                is Result.Error -> {
                    _errorState.value = result.message ?: "Xərc əlavə edilərkən xəta"
                }
                is Result.Loading -> { /* Loading handled above */ }
            }

            _isLoading.value = false
        }
    }

    fun delete(expense: DailyExpense) {
        launchJob {
            _isLoading.value = true
            _errorState.value = null

            when (val result = repository.delete(expense)) {
                is Result.Success -> { /* Success */ }
                is Result.Error -> {
                    _errorState.value = result.message ?: "Xərc silinərkən xəta"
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
