package com.example.zepay.utils

import java.text.NumberFormat
import java.util.Locale

object FormatUtils {

    private val numberFormatter = NumberFormat.getNumberInstance(Locale.getDefault()).apply {
        minimumFractionDigits = 0  // Changed from 2 to 0
        maximumFractionDigits = 10 // Allow up to 10 decimal places
    }

    /**
     * Məbləği formatlaşdırır (Screen-lərdə göstərmək üçün)
     */
    fun formatCurrency(amount: Double): String {
        val formattedAmount = numberFormatter.format(amount)
        return "$formattedAmount ${Constants.DEFAULT_CURRENCY}"
    }

    /**
     * Number formatting without currency - Flexible decimals
     */
    fun formatNumber(amount: Double): String {
        return numberFormatter.format(amount)
    }

    /**
     * String input-u double-a çevirir - NO decimal restriction
     */
    fun parseAmount(input: String): Double? {
        if (input.isBlank()) return null

        return try {
            val normalized = input.trim()
                .replace(",", ".")
                .replace(" ", "")
                .replace(Constants.DEFAULT_CURRENCY, "")
                .replace("₼", "")

            val amount = normalized.toDoubleOrNull()

            when {
                amount == null -> null
                amount < 0 -> null
                amount > Constants.MAX_AMOUNT -> null
                else -> amount // NO rounding to 2 decimals - keep original precision
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Məbləğin valid olub olmadığını yoxlayır
     */
    fun isValidAmount(input: String): Boolean {
        val amount = parseAmount(input)
        return amount != null && amount >= 0.0 && amount <= Constants.MAX_AMOUNT
    }

    /**
     * Açıqlamanın valid olub olmadığını yoxlayır
     */
    fun isValidDescription(description: String?): Boolean {
        return description == null || description.length <= Constants.MAX_DESCRIPTION_LENGTH
    }

    /**
     * REMOVED: Decimal precision check - Allow any number of decimals
     */
    fun isValidPrecision(amount: Double): Boolean {
        return true // Always valid - no decimal restriction
    }

    /**
     * NEW: Format amount with flexible decimals (removes trailing zeros)
     */
    fun formatAmountFlexible(amount: Double): String {
        return if (amount == amount.toLong().toDouble()) {
            // If it's a whole number, show without decimals
            amount.toLong().toString()
        } else {
            // Show with decimals, remove trailing zeros
            amount.toString().trimEnd('0').trimEnd('.')
        }
    }

    /**
     * NEW: Format currency with flexible decimals
     */
    fun formatCurrencyFlexible(amount: Double): String {
        val formattedAmount = formatAmountFlexible(amount)
        return "$formattedAmount ${Constants.DEFAULT_CURRENCY}"
    }
}