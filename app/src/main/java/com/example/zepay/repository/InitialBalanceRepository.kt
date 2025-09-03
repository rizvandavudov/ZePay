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
                Result.Success(amount ?: 0.0)
            }
            .catch { e ->
                emit(Result.Error(e, "Ümumi ilkin qalıq hesablaarkən xəta"))
            }
    }

    suspend fun insert(balance: InitialBalance): Result<Unit> {
        return safeRepositoryCall(
            operation = { initialBalanceDao.insert(balance) },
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