package com.example.zepay.utils

import java.text.NumberFormat
import java.util.Locale

object FormatUtils {

    private val numberFormatter = NumberFormat.getNumberInstance(Locale.getDefault()).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 10
    }

    /**
     * Məbləği formatlaşdırır (Screen-lərdə göstərmək üçün)
     */
    fun formatCurrency(amount: Double): String {
        val formattedAmount = numberFormatter.format(amount)
        return "$formattedAmount ${Constants.DEFAULT_CURRENCY}" // Constants-dan istifadə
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
                .replace(Constants.DEFAULT_CURRENCY, "") // Constants-dan istifadə
                .replace("₼", "") // Fallback

            val amount = normalized.toDoubleOrNull()

            when {
                amount == null -> null
                amount < 0 -> null
                amount > Constants.MAX_AMOUNT -> null
                else -> amount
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
     * Format amount with flexible decimals (removes trailing zeros)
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
     * Format currency with flexible decimals - Constants-dan currency symbol
     */
    fun formatCurrencyFlexible(amount: Double): String {
        val formattedAmount = formatAmountFlexible(amount)
        return "$formattedAmount ${Constants.DEFAULT_CURRENCY}" // Constants-dan istifadə
    }
}