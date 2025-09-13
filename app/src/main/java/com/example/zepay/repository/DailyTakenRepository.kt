package com.example.zepay.repository

import com.example.zepay.data.dao.DailyTakenDao
import com.example.zepay.data.entities.DailyTaken
import com.example.zepay.utils.Result
import com.example.zepay.utils.safeRepositoryCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DailyTakenRepository @Inject constructor(
    private val dailyTakenDao: DailyTakenDao
) {

    fun getAllDailyTaken(): Flow<Result<List<DailyTaken>>> {
        return dailyTakenDao.getAllDailyTaken()
            .map<List<DailyTaken>, Result<List<DailyTaken>>> {
                Result.Success(it)
            }
            .catch { e ->
                emit(Result.Error(e, "Götürülən pullar siyahısını yükləyərkən xəta"))
            }
    }

    fun getTotalTakenAmount(): Flow<Result<Double>> {
        return dailyTakenDao.getTotalTakenAmount()
            .map<Double, Result<Double>> { amount ->
                // DAO artıq Double return edir (null deyil)
                when {
                    amount < 0 -> Result.Error(
                        IllegalStateException("Məbləğ mənfi ola bilməz"),
                        "Hesablamada xəta"
                    )
                    else -> Result.Success(amount)
                }
            }
            .catch { e ->
                emit(Result.Error(e, "Ümumi götürülən məbləği hesablayarkən xəta"))
            }
    }

    suspend fun insert(taken: DailyTaken): Result<Unit> {
        return safeRepositoryCall(
            operation = { dailyTakenDao.insert(taken) },
            errorContext = "Insert DailyTaken"
        )
    }

    suspend fun delete(taken: DailyTaken): Result<Unit> {
        return safeRepositoryCall(
            operation = { dailyTakenDao.delete(taken) },
            errorContext = "Delete DailyTaken"
        )
    }

    suspend fun clearAll(): Result<Unit> {
        return safeRepositoryCall(
            operation = { dailyTakenDao.clearAll() },
            errorContext = "Clear All DailyTaken"
        )
    }

    fun getTakenBetween(startDate: Long, endDate: Long): Flow<Result<Double>> {
        return dailyTakenDao.sumTakenBetween(startDate, endDate)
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
                emit(Result.Error(e, "Tarix aralığında götürülən məbləği hesablayarkən xəta"))
            }
    }
}