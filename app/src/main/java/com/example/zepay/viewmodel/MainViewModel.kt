package com.example.zepay.viewmodel

import com.example.zepay.data.entities.InitialBalance
import com.example.zepay.repository.*
import com.example.zepay.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import java.util.Calendar
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val incomingGoodsRepository: IncomingGoodsRepository,
    private val initialBalanceRepository: InitialBalanceRepository,
    private val dailyTakenRepository: DailyTakenRepository,
    private val dailyExpenseRepository: DailyExpenseRepository,
    private val dailySentRepository: DailySentRepository
) : BaseViewModel() {

    val totalIncomingAmount: StateFlow<Double> = incomingGoodsRepository
        .getTotalIncomingAmount()
        .map { result ->
            when (result) {
                is Result.Success -> result.data
                is Result.Error -> 0.0
                is Result.Loading -> 0.0
            }
        }
        .asStateFlow(initialValue = 0.0)

    val totalDailyTaken: StateFlow<Double> = dailyTakenRepository
        .getTotalTakenAmount()
        .map { result ->
            when (result) {
                is Result.Success -> result.data
                is Result.Error -> 0.0
                is Result.Loading -> 0.0
            }
        }
        .asStateFlow(initialValue = 0.0)

    val totalDailySent: StateFlow<Double> = dailySentRepository
        .getTotalSentAmount()
        .map { result ->
            when (result) {
                is Result.Success -> result.data
                is Result.Error -> 0.0
                is Result.Loading -> 0.0
            }
        }
        .asStateFlow(initialValue = 0.0)

    val totalExpense: StateFlow<Double> = dailyExpenseRepository
        .getTotalExpenseAmount()
        .map { result ->
            when (result) {
                is Result.Success -> result.data
                is Result.Error -> 0.0
                is Result.Loading -> 0.0
            }
        }
        .asStateFlow(initialValue = 0.0)

    val totalInitialBalance: StateFlow<Double> = initialBalanceRepository
        .getTotalInitialBalance()
        .map { result ->
            when (result) {
                is Result.Success -> result.data
                is Result.Error -> 0.0
                is Result.Loading -> 0.0
            }
        }
        .asStateFlow(initialValue = 0.0)

    fun insertInitialBalance(amount: Double, date: Date) {
        launchJob {
            val balance = InitialBalance(amount = amount, date = date)
            initialBalanceRepository.insert(balance)
        }
    }

    fun deleteTodayInitialBalance() {
        launchJob {
            try {
                val today = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.time

                val balancesResult = initialBalanceRepository.getAllInitialBalances().first()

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
                            initialBalanceRepository.delete(item)
                        }
                    }
                    is Result.Error -> {
                        // Handle error - could emit to error state
                    }
                    is Result.Loading -> { /* Loading */ }
                }
            } catch (e: Exception) {
                // Handle exception
            }
        }
    }
}