package com.example.zepay.utils

data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null
)

object ValidationUtils {

    private var stringManager: StringManager? = null

    fun init(stringManager: StringManager) {
        this.stringManager = stringManager
    }

    /**
     * Məbləğ validation-u - REMOVED decimal precision check
     */
    fun validateAmount(input: String): ValidationResult {
        val sm = stringManager ?: return ValidationResult(false, "StringManager not initialized")

        if (input.isBlank()) {
            return ValidationResult(false, sm.getAmountRequired())
        }

        val amount = FormatUtils.parseAmount(input)

        return when {
            amount == null -> ValidationResult(false, sm.getAmountInvalid())
            amount < 0 -> ValidationResult(false, sm.getAmountNegative())
            amount == 0.0 -> ValidationResult(false, sm.getAmountZero())
            amount > Constants.MAX_AMOUNT -> ValidationResult(false, sm.getAmountTooLarge())
            // REMOVED: !FormatUtils.isValidPrecision(amount) check
            // İstifadəçi istənilən sayda ondalık rəqəm yaza bilər
            else -> ValidationResult(true)
        }
    }

    /**
     * Açıqlama validation-u
     */
    fun validateDescription(description: String?): ValidationResult {
        val sm = stringManager ?: return ValidationResult(false, "StringManager not initialized")

        if (description.isNullOrBlank()) {
            return ValidationResult(true)
        }

        val trimmed = description.trim()

        return when {
            trimmed.isEmpty() -> ValidationResult(true)
            trimmed.length > Constants.MAX_DESCRIPTION_LENGTH ->
                ValidationResult(false, sm.getDescriptionTooLong())
            containsSuspiciousContent(trimmed) ->
                ValidationResult(false, sm.getDescriptionInvalid())
            else -> ValidationResult(true)
        }
    }

    /**
     * Suspicious content detection
     */
    private fun containsSuspiciousContent(text: String): Boolean {
        val suspiciousPatterns = listOf(
            "<script", "</script>", "javascript:", "onload=", "onerror=",
            "SELECT ", "DROP ", "INSERT ", "UPDATE ", "DELETE "
        )
        val lowerText = text.lowercase()
        return suspiciousPatterns.any { lowerText.contains(it) }
    }

    /**
     * Tarix validation-u
     */
    fun validateDate(dateInput: String): ValidationResult {
        val sm = stringManager ?: return ValidationResult(false, "StringManager not initialized")

        if (dateInput.isBlank()) {
            return ValidationResult(false, sm.getDateRequired())
        }

        val date = DateUtils.parseInputDate(dateInput)

        return when {
            date == null -> ValidationResult(false, sm.getDateInvalid())
            date.after(DateUtils.getTomorrowStart()) ->
                ValidationResult(false, sm.getDateFuture())
            date.before(DateUtils.getMinAllowedDate()) ->
                ValidationResult(false, sm.getDateTooOld())
            else -> ValidationResult(true)
        }
    }

    /**
     * Tam form validation-u
     */
    fun validateForm(amount: String, description: String?, date: String): List<ValidationResult> {
        return listOf(
            validateAmount(amount),
            validateDescription(description),
            validateDate(date)
        )
    }

    /**
     * Cross-field validation - Simplified
     */
    fun validateCrossFields(amount: String, description: String?): ValidationResult {
        val parsedAmount = FormatUtils.parseAmount(amount)

        return when {
            parsedAmount != null && parsedAmount > Constants.VERY_LARGE_AMOUNT_THRESHOLD ->
                ValidationResult(false, "Çox böyük məbləğ - düzgün olduğuna əmin olun")
            else -> ValidationResult(true)
        }
    }

    /**
     * Simple amount validation - no decimal restrictions
     */
    fun validateAmountOnly(input: String): ValidationResult {
        if (input.isBlank()) {
            return ValidationResult(false, "Məbləğ daxil edin")
        }

        val amount = FormatUtils.parseAmount(input)
        return when {
            amount == null -> ValidationResult(false, "Düzgün məbləğ daxil edin")
            amount < 0 -> ValidationResult(false, "Mənfi məbləğ daxil edilə bilməz")
            amount == 0.0 -> ValidationResult(false, "Məbləğ sıfırdan böyük olmalıdır")
            amount > Constants.MAX_AMOUNT -> ValidationResult(false, "Məbləğ çox böyükdür")
            else -> ValidationResult(true)
        }
    }

    /**
     * Validation result-lar arasından ilk error-u qaytarır
     */
    fun getFirstError(validationResults: List<ValidationResult>): String? {
        return validationResults.firstOrNull { !it.isValid }?.errorMessage
    }

    /**
     * Bütün validation-lar keçilib-keçmədiyini yoxlayır
     */
    fun isFormValid(validationResults: List<ValidationResult>): Boolean {
        return validationResults.all { it.isValid }
    }

    /**
     * Batch validation
     */
    fun validateAmountBatch(amounts: List<String>): List<Pair<String, ValidationResult>> {
        return amounts.map { amount ->
            amount to validateAmount(amount)
        }
    }
}