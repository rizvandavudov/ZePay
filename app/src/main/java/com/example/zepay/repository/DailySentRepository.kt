package com.example.zepay.repository

import com.example.zepay.data.dao.DailySentDao
import com.example.zepay.data.entities.DailySent
import com.example.zepay.utils.Result
import com.example.zepay.utils.safeRepositoryCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DailySentRepository @Inject constructor(
    private val dailySentDao: DailySentDao
) {

    fun getAllDailySent(): Flow<Result<List<DailySent>>> {
        return dailySentDao.getAllDailySent()
            .map<List<DailySent>, Result<List<DailySent>>> {
                Result.Success(it)
            }
            .catch { e ->
                emit(Result.Error(e, "Göndərilən pullar siyahısını yükləyərkən xəta"))
            }
    }

    fun getTotalSentAmount(): Flow<Result<Double>> {
        return dailySentDao.getTotalSentAmount()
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
                emit(Result.Error(e, "Ümumi göndərilən məbləği hesablayarkən xəta"))
            }
    }

    suspend fun insert(sent: DailySent): Result<Unit> {
        return safeRepositoryCall(
            operation = { dailySentDao.insert(sent) },
            errorContext = "Insert DailySent"
        )
    }

    suspend fun delete(sent: DailySent): Result<Unit> {
        return safeRepositoryCall(
            operation = { dailySentDao.delete(sent) },
            errorContext = "Delete DailySent"
        )
    }

    suspend fun clearAll(): Result<Unit> {
        return safeRepositoryCall(
            operation = { dailySentDao.clearAll() },
            errorContext = "Clear All DailySent"
        )
    }

    fun getSentBetween(startDate: Long, endDate: Long): Flow<Result<Double>> {
        return dailySentDao.sumSentBetween(startDate, endDate)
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
                emit(Result.Error(e, "Tarix aralığında göndərilən məbləği hesablayarkən xəta"))
            }
    }
}