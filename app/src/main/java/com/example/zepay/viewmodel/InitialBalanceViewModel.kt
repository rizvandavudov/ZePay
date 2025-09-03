package com.example.zepay.viewmodel

import com.example.zepay.data.entities.InitialBalance
import com.example.zepay.repository.InitialBalanceRepository
import com.example.zepay.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class InitialBalanceViewModel @Inject constructor(
    private val repository: InitialBalanceRepository
) : BaseViewModel() {

    val initialBalances: StateFlow<List<InitialBalance>> = repository
        .getAllInitialBalances()
        .map { result ->
            when (result) {
                is Result.Success -> result.data
                is Result.Error -> emptyList()
                is Result.Loading -> emptyList()
            }
        }
        .asStateFlow(initialValue = emptyList())

    val totalInitialBalance: StateFlow<Double> = repository
        .getTotalInitialBalance()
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

    fun insert(balance: InitialBalance) {
        launchJob {
            _isLoading.value = true
            _errorState.value = null

            when (val result = repository.insert(balance)) {
                is Result.Success -> { /* Success */ }
                is Result.Error -> {
                    _errorState.value = result.message ?: "İlkin qalıq əlavə edilərkən xəta"
                }
                is Result.Loading -> { /* Loading */ }
            }

            _isLoading.value = false
        }
    }

    fun delete(balance: InitialBalance) {
        launchJob {
            _isLoading.value = true
            _errorState.value = null

            when (val result = repository.delete(balance)) {
                is Result.Success -> { /* Success */ }
                is Result.Error -> {
                    _errorState.value = result.message ?: "İlkin qalıq silinərkən xəta"
                }
                is Result.Loading -> { /* Loading */ }
            }

            _isLoading.value = false
        }
    }

    fun deleteTodayInitialBalance() {
        launchJob {
            _isLoading.value = true
            _errorState.value = null

            try {
                val today = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.time

                // Get current balances first
                val balancesResult = repository.getAllInitialBalances().first()

                when (balancesResult) {
                    is Result.Success -> {
                        val todayItem = balancesResult.data.find { balance ->
                            val cal = Calendar.getInstance().apply { time = balance.date }
                            val todayCal = Calendar.getInstance().apply { time = today }

                            cal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
                                    cal.get(Calendar.MONTH) == todayCal.get(Calendar.MONTH) &&
                                    cal.get(Calendar.DAY_OF_MONTH) == todayCal.get(Calendar.DAY_OF_MONTH)
                        }

                        todayItem?.let { item ->
                            when (val deleteResult = repository.delete(item)) {
                                is Result.Error -> {
                                    _errorState.value = deleteResult.message ?: "Bugünkü qalıq silinərkən xəta"
                                }
                                else -> { /* Success */ }
                            }
                        }
                    }
                    is Result.Error -> {
                        _errorState.value = balancesResult.message ?: "Qalıqlar yüklənərkən xəta"
                    }
                    is Result.Loading -> { /* Loading */ }
                }
            } catch (e: Exception) {
                _errorState.value = "Bugünkü qalıq silinərkən gözlənilməz xəta"
            }

            _isLoading.value = false
        }
    }

    fun clearError() {
        _errorState.value = null
    }
}
