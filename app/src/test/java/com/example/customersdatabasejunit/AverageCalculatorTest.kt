package com.example.customersdatabasejunit

import com.example.customersdatabasejunit.calculator.AverageCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * JUnit tests for the average of the captured sensor values (Section 2).
 */
class AverageCalculatorTest {

    @Test
    fun `average of several values is correct`() {
        val result = AverageCalculator.average(listOf(100f, 200f, 300f))
        assertEquals(200.0, result!!, 0.0001)
    }

    @Test
    fun `average of a single value is the value itself`() {
        val result = AverageCalculator.average(listOf(42.5f))
        assertEquals(42.5, result!!, 0.0001)
    }

    @Test
    fun `average of an empty list is null`() {
        assertNull(AverageCalculator.average(emptyList()))
    }
}
