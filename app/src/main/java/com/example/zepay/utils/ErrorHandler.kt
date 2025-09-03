package com.example.zepay.utils

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteException
import kotlinx.coroutines.CancellationException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object ErrorHandler {

    fun handleError(throwable: Throwable): String {
        return when (throwable) {
            is CancellationException -> throw throwable // Don't handle cancellation

            // Database errors
            is SQLiteConstraintException -> "Məlumat bazası məhdudiyyəti: Dublikat məlumat"
            is SQLiteException -> "Məlumat bazası xətası: ${throwable.message}"

            // Network errors
            is UnknownHostException -> "İnternet bağlantısı problemi"
            is SocketTimeoutException -> "Bağlantı vaxtı bitdi"
            is ConnectException -> "Server ilə əlaqə qurula bilmədi"
            is IOException -> "Fayl əməliyyatında xəta"

            // Validation errors
            is ValidationException -> throwable.message ?: "Validasiya xətası"

            // Business logic errors
            is BusinessException -> throwable.message ?: "Biznes məntiqi xətası"

            // Generic errors
            is IllegalArgumentException -> "Yanlış parametr: ${throwable.message}"
            is IllegalStateException -> "Yanlış vəziyyət: ${throwable.message}"

            else -> "Gözlənilməz xəta: ${throwable.message ?: "Naməlum səbəb"}"
        }
    }

    fun logError(throwable: Throwable, context: String = "") {
        // Production-da Firebase Crashlytics istifadə edilə bilər
        println("ERROR [$context]: ${throwable.javaClass.simpleName} - ${throwable.message}")
        throwable.printStackTrace()
    }
}

// Custom Exception Classes
class ValidationException(message: String) : Exception(message)
class BusinessException(message: String) : Exception(message)
class DatabaseException(message: String, cause: Throwable? = null) : Exception(message, cause)
