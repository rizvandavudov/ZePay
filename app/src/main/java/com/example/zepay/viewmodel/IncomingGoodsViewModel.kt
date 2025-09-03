// viewmodel/IncomingGoodsViewModel.kt - FIXED
package com.example.zepay.viewmodel

import com.example.zepay.data.entities.IncomingGood
import com.example.zepay.repository.IncomingGoodsRepository
import com.example.zepay.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class IncomingGoodsViewModel @Inject constructor(
    private val repository: IncomingGoodsRepository
) : BaseViewModel() {

    // FIXED: Repository artıq Result<List<IncomingGood>> qaytarır
    val incomingGoods: StateFlow<List<IncomingGood>> = repository
        .getAllIncomingGoods()
        .map { result ->
            when (result) {
                is Result.Success -> result.data
                is Result.Error -> emptyList()
                is Result.Loading -> emptyList()
            }
        }
        .asStateFlow(initialValue = emptyList())

    // FIXED: Repository artıq Result<Double> qaytarır
    val totalIncomingAmount: StateFlow<Double> = repository
        .getTotalIncomingAmount()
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

    fun insert(incomingGood: IncomingGood) {
        launchJob {
            _isLoading.value = true
            _errorState.value = null

            when (val result = repository.insert(incomingGood)) {
                is Result.Success -> {
                    // Success - StateFlow will automatically update
                }
                is Result.Error -> {
                    _errorState.value = result.message ?: "Məlumat əlavə edilərkən xəta"
                }
                is Result.Loading -> {
                    // Handle loading if needed
                }
            }

            _isLoading.value = false
        }
    }

    fun delete(incomingGood: IncomingGood) {
        launchJob {
            _isLoading.value = true
            _errorState.value = null

            when (val result = repository.delete(incomingGood)) {
                is Result.Success -> {
                    // Success
                }
                is Result.Error -> {
                    _errorState.value = result.message ?: "Məlumat silinərkən xəta"
                }
                is Result.Loading -> {
                    // Handle loading
                }
            }

            _isLoading.value = false
        }
    }

    fun clearError() {
        _errorState.value = null
    }
}