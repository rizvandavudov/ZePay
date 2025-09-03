package com.example.zepay.utils

import android.database.sqlite.SQLiteException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun <T> safeCall(
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    operation: suspend () -> T
): Result<T> {
    return try {
        withContext(dispatcher) {
            val result = operation()
            Result.Success(result)
        }
    } catch (e: Exception) {
        ErrorHandler.logError(e, "SafeCall")
        Result.Error(e, ErrorHandler.handleError(e))
    }
}

// Repository-lər üçün extension
suspend fun <T> safeRepositoryCall(
    operation: suspend () -> T,
    errorContext: String = ""
): Result<T> {
    return try {
        val result = operation()
        Result.Success(result)
    } catch (e: Exception) {
        ErrorHandler.logError(e, "Repository: $errorContext")
        when (e) {
            is SQLiteException -> Result.Error(
                DatabaseException("Məlumat bazası əməliyyatında xəta", e),
                "Məlumat saxlanılarkən problem yarandı"
            )
            else -> Result.Error(e, ErrorHandler.handleError(e))
        }
    }
}