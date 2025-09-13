package com.example.zepay.utils

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteException
import com.example.zepay.BuildConfig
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
            is SQLiteException -> "Məlumat bazası xətası"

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
            is IllegalArgumentException -> "Yanlış parametr"
            is IllegalStateException -> "Yanlış vəziyyət"

            else -> "Gözlənilməz xəta baş verdi"
        }
    }

    fun logError(throwable: Throwable, context: String = "") {
        // PRODUCTION: Debug loqları söndürüldü
        // Əgər production-da log lazımsa, yalnız kritik xətalar üçün
        if (BuildConfig.DEBUG) {
            println("ERROR [$context]: ${throwable.javaClass.simpleName}")
        }
        // Production-da Crashlytics və ya başqa logging sistemi istifadə edilə bilər
        // FirebaseCrashlytics.getInstance().recordException(throwable)
    }
}

// Custom Exception Classes
class ValidationException(message: String) : Exception(message)
class BusinessException(message: String) : Exception(message)
class DatabaseException(message: String, cause: Throwable? = null) : Exception(message, cause)