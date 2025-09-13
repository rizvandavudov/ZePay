package com.example.zepay.repository

import com.example.zepay.data.dao.InitialBalanceDao
import com.example.zepay.data.entities.InitialBalance
import com.example.zepay.utils.Result
import com.example.zepay.utils.safeRepositoryCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InitialBalanceRepository @Inject constructor(
    private val initialBalanceDao: InitialBalanceDao
) {

    fun getAllInitialBalances(): Flow<Result<List<InitialBalance>>> {
        return initialBalanceDao.getAllInitialBalances()
            .map<List<InitialBalance>, Result<List<InitialBalance>>> {
                Result.Success(it)
            }
            .catch { e ->
                emit(Result.Error(e, "İlkin qalıq siyahısını yükləyərkən xəta"))
            }
    }

    fun getTotalInitialBalance(): Flow<Result<Double>> {
        return initialBalanceDao.getTotalInitialBalance()
            .map<Double?, Result<Double>> { amount ->
                // Null safety və məntiqli default
                when {
                    amount == null -> Result.Success(0.0)
                    amount < 0 -> Result.Error(
                        IllegalStateException("İlkin qalıq mənfi ola bilməz"),
                        "Hesablamada xəta"
                    )
                    else -> Result.Success(amount)
                }
            }
            .catch { e ->
                emit(Result.Error(e, "Ümumi ilkin qalıq hesablayarkən xəta"))
            }
    }

    suspend fun insert(balance: InitialBalance): Result<Unit> {
        return safeRepositoryCall(
            operation = {
                // Additional validation before insert
                if (balance.amount < 0) {
                    throw IllegalArgumentException("İlkin qalıq mənfi ola bilməz")
                }
                initialBalanceDao.insert(balance)
            },
            errorContext = "Insert InitialBalance"
        )
    }

    suspend fun delete(balance: InitialBalance): Result<Unit> {
        return safeRepositoryCall(
            operation = { initialBalanceDao.delete(balance) },
            errorContext = "Delete InitialBalance"
        )
    }

    suspend fun clearAll(): Result<Unit> {
        return safeRepositoryCall(
            operation = { initialBalanceDao.clearAll() },
            errorContext = "Clear All InitialBalances"
        )
    }
}