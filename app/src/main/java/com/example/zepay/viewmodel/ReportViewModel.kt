package com.example.zepay.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zepay.data.dao.DailyExpenseDao
import com.example.zepay.data.dao.DailySentDao
import com.example.zepay.data.dao.DailyTakenDao
import com.example.zepay.data.dao.IncomingGoodsDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar
import java.util.Date
import javax.inject.Inject

data class ReportUiState(
    val startDate: Date,
    val endDate: Date,
    val incomingSum: Double = 0.0,
    val takenSum: Double = 0.0,
    val expenseSum: Double = 0.0,
    val sentSum: Double = 0.0
) {
    // YENİ FORMUL: yalnız götürülən - xərclər - göndərilən
    val balance: Double get() = takenSum - expenseSum - sentSum
    val totalAbs: Double get() = incomingSum + takenSum + expenseSum + sentSum
}

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val incomingDao: IncomingGoodsDao,
    private val takenDao: DailyTakenDao,
    private val expenseDao: DailyExpenseDao,
    private val sentDao: DailySentDao
) : ViewModel() {

    private val _range = MutableStateFlow(defaultRange())
    val range: StateFlow<Pair<Date, Date>> = _range.asStateFlow()

    private fun millisRange() = _range.value.let { (s, e) -> s.time to e.time }

    val uiState: StateFlow<ReportUiState> =
        range.flatMapLatest { (start, end) ->
            val (s, e) = start.time to end.time
            combine(
                incomingDao.sumIncomingBetween(s, e),
                takenDao.sumTakenBetween(s, e),
                expenseDao.sumExpenseBetween(s, e),
                sentDao.sumSentBetween(s, e)
            ) { incoming, taken, expense, sent ->
                ReportUiState(
                    startDate = start,
                    endDate = end,
                    incomingSum = incoming,
                    takenSum = taken,
                    expenseSum = expense,
                    sentSum = sent
                )
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            ReportUiState(startDate = _range.value.first, endDate = _range.value.second)
        )

    fun setStart(date: Date) {
        val (_, end) = _range.value
        _range.value = if (date.time <= end.time) date to end else date to date
    }

    fun setEnd(date: Date) {
        val (start, _) = _range.value
        _range.value = if (date.time >= start.time) start to date else date to date
    }

    private fun defaultRange(): Pair<Date, Date> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.time
        cal.add(Calendar.MONTH, 1)
        cal.add(Calendar.MILLISECOND, -1)
        val end = cal.time
        return start to end
    }
}
