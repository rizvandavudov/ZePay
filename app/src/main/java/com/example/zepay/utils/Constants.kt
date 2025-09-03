// utils/Constants.kt - UPDATED
package com.example.zepay.utils

object Constants {
    // App Config
    const val DATABASE_VERSION = 2 // Updated for indices
    const val DATABASE_NAME = "zepay_database"

    // Validation
    const val MAX_AMOUNT = 999_999_999.99
    const val MIN_AMOUNT = 0.01
    const val MAX_DESCRIPTION_LENGTH = 255

    // UI
    const val SEARCH_DEBOUNCE_MS = 300L
    const val ANIMATION_DURATION_SHORT = 300
    const val ANIMATION_DURATION_MEDIUM = 600
    const val PAGINATION_PAGE_SIZE = 50
    const val LOAD_MORE_THRESHOLD = 5

    // Date Formats
    const val DATE_FORMAT_DISPLAY = "dd MMM yyyy"
    const val DATE_FORMAT_INPUT = "dd.MM.yyyy"

    // Preferences Keys
    const val PREF_USER_NAME = "user_name"
    const val PREF_PROFILE_IMAGE = "profile_image_path"
    const val PREF_THEME_MODE = "theme_mode"
    const val PREF_LANGUAGE = "app_language"

    // Currency
    const val DEFAULT_CURRENCY = "₼"
    const val DEFAULT_LOCALE = "az_AZ"

    // File Operations
    const val BACKUP_FILE_PREFIX = "zepay_backup_"
    const val BACKUP_FILE_EXTENSION = ".json"
    const val MAX_BACKUP_FILE_SIZE = 50_000_000L // 50MB

    // Network (future use)
    const val CONNECT_TIMEOUT = 30_000L
    const val READ_TIMEOUT = 30_000L
    const val WRITE_TIMEOUT = 30_000L

    // Logging
    const val LOG_TAG = "ZePay"
    const val LOG_MAX_LENGTH = 4000

    // Business Rules
    const val LARGE_AMOUNT_THRESHOLD = 10_000.0
    const val VERY_LARGE_AMOUNT_THRESHOLD = 50_000.0
    const val MIN_BUSINESS_HOUR = 9
    const val MAX_BUSINESS_HOUR = 18

    // Error Messages Keys (for future localization)
    const val ERROR_AMOUNT_REQUIRED = "amount_required"
    const val ERROR_AMOUNT_INVALID = "amount_invalid"
    const val ERROR_AMOUNT_NEGATIVE = "amount_negative"
    const val ERROR_AMOUNT_ZERO = "amount_zero"
    const val ERROR_AMOUNT_TOO_LARGE = "amount_too_large"
    const val ERROR_DATE_REQUIRED = "date_required"
    const val ERROR_DATE_INVALID = "date_invalid"
    const val ERROR_DATE_FUTURE = "date_future"
    const val ERROR_DATE_TOO_OLD = "date_too_old"
    const val ERROR_DESCRIPTION_TOO_LONG = "description_too_long"
    const val ERROR_DESCRIPTION_INVALID = "description_invalid"

    // Success Messages Keys
    const val SUCCESS_SAVED = "success_saved"
    const val SUCCESS_DELETED = "success_deleted"
    const val SUCCESS_BACKUP = "success_backup"
    const val SUCCESS_RESTORE = "success_restore"

    // Loading Messages Keys
    const val LOADING_DATA = "loading_data"
    const val SAVING_DATA = "saving_data"
    const val DELETING_DATA = "deleting_data"
    const val LOADING_GENERAL = "loading"
}