package com.example.zepay.repository

import com.example.zepay.data.dao.IncomingGoodsDao
import com.example.zepay.data.entities.IncomingGood
import com.example.zepay.utils.Result
import com.example.zepay.utils.safeRepositoryCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IncomingGoodsRepository @Inject constructor(
    private val incomingGoodsDao: IncomingGoodsDao
) {

    fun getAllIncomingGoods(): Flow<Result<List<IncomingGood>>> {
        return incomingGoodsDao.getAllIncomingGoods()
            .map<List<IncomingGood>, Result<List<IncomingGood>>> {
                Result.Success(it)
            }
            .catch { e ->
                emit(Result.Error(e, "Gələn malların siyahısını yükləyərkən xəta"))
            }
    }

    fun getTotalIncomingAmount(): Flow<Result<Double>> {
        return incomingGoodsDao.getTotalIncomingAmount()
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
                emit(Result.Error(e, "Ümumi məbləği hesablayarkən xəta"))
            }
    }

    suspend fun insert(good: IncomingGood): Result<Unit> {
        return safeRepositoryCall(
            operation = { incomingGoodsDao.insert(good) },
            errorContext = "Insert IncomingGood"
        )
    }

    suspend fun delete(good: IncomingGood): Result<Unit> {
        return safeRepositoryCall(
            operation = { incomingGoodsDao.delete(good) },
            errorContext = "Delete IncomingGood"
        )
    }

    suspend fun clearAll(): Result<Unit> {
        return safeRepositoryCall(
            operation = { incomingGoodsDao.clearAll() },
            errorContext = "Clear All IncomingGoods"
        )
    }

    fun getIncomingBetween(startDate: Long, endDate: Long): Flow<Result<Double>> {
        return incomingGoodsDao.sumIncomingBetween(startDate, endDate)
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
                emit(Result.Error(e, "Tarix aralığında məbləği hesablayarkən xəta"))
            }
    }
}