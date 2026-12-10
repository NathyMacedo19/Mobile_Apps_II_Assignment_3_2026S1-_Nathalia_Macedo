package com.example.customersdatabasejunit

import com.example.customersdatabasejunit.calculator.CustomerCalculator
import com.example.customersdatabasejunit.model.Customer
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * JUnit unit tests verifying the total customer balance calculation requirement using [CustomerCalculator].
 *
 * Problem statement required initial dataset:
 * 1 | ABC | Dublin   | 100.00
 * 2 | XYZ | Dublin   | 200.00
 * 3 | DEF | Cork     | 50.00
 * 4 | HIJ | Limerick | 500.00
 *
 * Expected Total Balance = 100 + 200 + 50 + 500 = 850.00
 */
class CustomerCalculatorTest {

    @Test
    fun `calculate total customer balance for initial customers produces 850`() {
        val initialCustomers = listOf(
            Customer(1, "ABC", "Dublin", 100.00),
            Customer(2, "XYZ", "Dublin", 200.00),
            Customer(3, "DEF", "Cork", 50.00),
            Customer(4, "HIJ", "Limerick", 500.00)
        )

        val totalBalance = CustomerCalculator.calculateTotalBalance(initialCustomers)

        assertEquals(850.00, totalBalance, 0.0001)
    }

    @Test
    fun `calculate total customer balance for empty list returns 0`() {
        val emptyList = emptyList<Customer>()
        val totalBalance = CustomerCalculator.calculateTotalBalance(emptyList)

        assertEquals(0.0, totalBalance, 0.0001)
    }

    @Test
    fun `calculate total customer balance after adding new customer`() {
        val customers = listOf(
            Customer(1, "ABC", "Dublin", 100.00),
            Customer(2, "XYZ", "Dublin", 200.00),
            Customer(3, "DEF", "Cork", 50.00),
            Customer(4, "HIJ", "Limerick", 500.00),
            Customer(5, "NEW", "Galway", 250.50)
        )

        val totalBalance = CustomerCalculator.calculateTotalBalance(customers)

        assertEquals(1100.50, totalBalance, 0.0001)
    }
}
