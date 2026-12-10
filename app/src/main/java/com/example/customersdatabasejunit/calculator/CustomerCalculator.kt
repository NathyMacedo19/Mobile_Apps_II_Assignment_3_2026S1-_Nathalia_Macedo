package com.example.customersdatabasejunit.calculator

import com.example.customersdatabasejunit.model.Customer

/**
 * Calculator object for computing customer balance aggregates.
 */
object CustomerCalculator {

    /**
     * Calculates the total sum of balances across a list of customers.
     *
     * @param customers List of [Customer] objects.
     * @return Sum of all customer balances as a [Double].
     */
    fun calculateTotalBalance(customers: List<Customer>): Double {
        return customers.sumOf { it.balance }
    }
}
