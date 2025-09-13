package com.example.zepay.repository

import com.example.zepay.data.dao.DailyExpenseDao
import com.example.zepay.data.entities.DailyExpense
import com.example.zepay.utils.Result
import com.example.zepay.utils.safeRepositoryCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DailyExpenseRepository @Inject constructor(
    private val dailyExpenseDao: DailyExpenseDao
) {

    fun getAllDailyExpenses(): Flow<Result<List<DailyExpense>>> {
        return dailyExpenseDao.getAllDailyExpenses()
            .map<List<DailyExpense>, Result<List<DailyExpense>>> {
                Result.Success(it)
            }
            .catch { e ->
                emit(Result.Error(e, "Xərclər siyahısını yükləyərkən xəta"))
            }
    }

    fun getTotalExpenseAmount(): Flow<Result<Double>> {
        return dailyExpenseDao.getTotalExpenseAmount()
            .map<Double?, Result<Double>> { amount ->
                // Null safety və məntiqli default
                when {
                    amount == null -> Result.Success(0.0)
                    amount < 0 -> Result.Error(
                        IllegalStateException("Məbləğ mənfi ola bilməz"),
                        "Hesablamada xəta"
                    )
                    else -> Result.Success(amount)
                }
            }
            .catch { e ->
                emit(Result.Error(e, "Ümumi xərc məbləğini hesablayarkən xəta"))
            }
    }

    suspend fun insert(expense: DailyExpense): Result<Unit> {
        return safeRepositoryCall(
            operation = { dailyExpenseDao.insert(expense) },
            errorContext = "Insert DailyExpense"
        )
    }

    suspend fun delete(expense: DailyExpense): Result<Unit> {
        return safeRepositoryCall(
            operation = { dailyExpenseDao.delete(expense) },
            errorContext = "Delete DailyExpense"
        )
    }

    suspend fun clearAll(): Result<Unit> {
        return safeRepositoryCall(
            operation = { dailyExpenseDao.clearAll() },
            errorContext = "Clear All DailyExpenses"
        )
    }

    fun getExpensesBetween(startDate: Long, endDate: Long): Flow<Result<Double>> {
        return dailyExpenseDao.sumExpenseBetween(startDate, endDate)
            .map<Double, Result<Double>> { amount ->
                when {
                    amount < 0 -> Result.Error(
                        IllegalStateException("Hesablama nəticəsi mənfi ola bilməz"),
                        "Tarix aralığında hesablamada xəta"
                    )
                    else -> Result.Success(amount)
                }
            }
            .catch { e ->
                emit(Result.Error(e, "Tarix aralığında xərc hesablayarkən xəta"))
            }
    }
}