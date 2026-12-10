package com.example.customersdatabasejunit.validation

/**
 * Result of validating an input field.
 */
sealed class ValidationResult {
    data class Valid(val value: Double) : ValidationResult()
    data class Invalid(val message: String) : ValidationResult()
}

/**
 * Validator class providing data validation for Customer fields.
 */
object CustomerValidator {

    /**
     * Validates if the customer balance string is:
     * 1. Numeric (can be converted to a finite Double)
     * 2. Positive (value > 0.0)
     *
     * @param balanceStr The balance string input from user interface.
     * @return [ValidationResult.Valid] containing parsed balance if valid,
     *         or [ValidationResult.Invalid] with error message if invalid.
     */
    fun validateBalance(balanceStr: String?): ValidationResult {
        if (balanceStr.isNullOrBlank()) {
            return ValidationResult.Invalid("Balance cannot be empty")
        }

        val trimmed = balanceStr.trim()

        // 1. Check if numeric and finite (rejects NaN and Infinity)
        val numericValue = trimmed.toDoubleOrNull()
            ?: return ValidationResult.Invalid("Balance must be a numeric value")

        if (!numericValue.isFinite()) {
            return ValidationResult.Invalid("Balance must be a numeric value")
        }

        // 2. Check if positive (> 0.0)
        if (numericValue <= 0.0) {
            return ValidationResult.Invalid("Balance must be positive (greater than 0)")
        }

        return ValidationResult.Valid(numericValue)
    }

    /**
     * Helper check for numeric validation.
     */
    fun isNumeric(input: String?): Boolean {
        if (input.isNullOrBlank()) return false
        val value = input.trim().toDoubleOrNull() ?: return false
        return value.isFinite()
    }

    /**
     * Helper check for positive balance validation.
     */
    fun isPositive(input: String?): Boolean {
        if (input.isNullOrBlank()) return false
        val value = input.trim().toDoubleOrNull() ?: return false
        return value.isFinite() && value > 0.0
    }
}
