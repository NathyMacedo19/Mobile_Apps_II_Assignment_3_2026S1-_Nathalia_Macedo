package com.example.customersdatabasejunit

import com.example.customersdatabasejunit.validation.CustomerValidator
import com.example.customersdatabasejunit.validation.ValidationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * JUnit unit tests verifying data validation rules for customer balance.
 *
 * Requirements tested:
 * a. Balance must be Numeric
 * b. Balance must be Positive (> 0)
 */
class CustomerValidatorTest {

    // -------------------------------------------------------------
    // Requirement 3a & 3b: Valid Positive Numeric Balances
    // -------------------------------------------------------------

    @Test
    fun `validateBalance with valid positive numeric strings returns Valid`() {
        val testCases = listOf(
            "100.00" to 100.0,
            "200.00" to 200.0,
            "50.00" to 50.0,
            "500.00" to 500.0,
            "0.01" to 0.01,
            " 150.75 " to 150.75
        )

        for ((input, expected) in testCases) {
            val result = CustomerValidator.validateBalance(input)
            assertTrue("Expected Valid for input '$input'", result is ValidationResult.Valid)
            val validResult = result as ValidationResult.Valid
            assertEquals(expected, validResult.value, 0.0001)
        }
    }

    // -------------------------------------------------------------
    // Requirement 3a: Non-Numeric Validation Tests (including NaN and Infinity)
    // -------------------------------------------------------------

    @Test
    fun `validateBalance with non-numeric input returns Invalid`() {
        val nonNumericInputs = listOf("ABC", "100a", "$50.00", "one hundred", "12.34.56", "NaN", "Infinity", "-Infinity")

        for (input in nonNumericInputs) {
            val result = CustomerValidator.validateBalance(input)
            assertTrue("Expected Invalid for non-numeric input '$input'", result is ValidationResult.Invalid)
            val invalidResult = result as ValidationResult.Invalid
            assertEquals("Balance must be a numeric value", invalidResult.message)
        }
    }

    @Test
    fun `validateBalance with empty or null input returns Invalid`() {
        val emptyInputs = listOf("", "   ", null)

        for (input in emptyInputs) {
            val result = CustomerValidator.validateBalance(input)
            assertTrue("Expected Invalid for empty input '$input'", result is ValidationResult.Invalid)
            val invalidResult = result as ValidationResult.Invalid
            assertEquals("Balance cannot be empty", invalidResult.message)
        }
    }

    // -------------------------------------------------------------
    // Requirement 3b: Positive Number Validation Tests
    // -------------------------------------------------------------

    @Test
    fun `validateBalance with zero balance returns Invalid`() {
        val zeroInputs = listOf("0", "0.0", "0.00", "-0.0")

        for (input in zeroInputs) {
            val result = CustomerValidator.validateBalance(input)
            assertTrue("Expected Invalid for zero input '$input'", result is ValidationResult.Invalid)
            val invalidResult = result as ValidationResult.Invalid
            assertEquals("Balance must be positive (greater than 0)", invalidResult.message)
        }
    }

    @Test
    fun `validateBalance with negative balance returns Invalid`() {
        val negativeInputs = listOf("-100.00", "-0.01", "-50", "-500.25")

        for (input in negativeInputs) {
            val result = CustomerValidator.validateBalance(input)
            assertTrue("Expected Invalid for negative input '$input'", result is ValidationResult.Invalid)
            val invalidResult = result as ValidationResult.Invalid
            assertEquals("Balance must be positive (greater than 0)", invalidResult.message)
        }
    }

    // -------------------------------------------------------------
    // Helper function tests: isNumeric and isPositive
    // -------------------------------------------------------------

    @Test
    fun `isNumeric returns correct boolean for various inputs`() {
        assertTrue(CustomerValidator.isNumeric("100.00"))
        assertTrue(CustomerValidator.isNumeric("50"))
        assertTrue(CustomerValidator.isNumeric("0.01"))
        assertFalse(CustomerValidator.isNumeric("ABC"))
        assertFalse(CustomerValidator.isNumeric("NaN"))
        assertFalse(CustomerValidator.isNumeric("Infinity"))
        assertFalse(CustomerValidator.isNumeric(""))
        assertFalse(CustomerValidator.isNumeric(null))
    }

    @Test
    fun `isPositive returns correct boolean for various inputs`() {
        assertTrue(CustomerValidator.isPositive("100.00"))
        assertTrue(CustomerValidator.isPositive("0.01"))
        assertFalse(CustomerValidator.isPositive("0"))
        assertFalse(CustomerValidator.isPositive("-10.00"))
        assertFalse(CustomerValidator.isPositive("ABC"))
        assertFalse(CustomerValidator.isPositive("NaN"))
        assertFalse(CustomerValidator.isPositive("Infinity"))
        assertFalse(CustomerValidator.isPositive(""))
    }
}
