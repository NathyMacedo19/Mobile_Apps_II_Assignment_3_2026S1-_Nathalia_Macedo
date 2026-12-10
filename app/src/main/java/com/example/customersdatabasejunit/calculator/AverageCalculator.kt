package com.example.customersdatabasejunit.calculator

/**
 * Calculates the average of the sensor values captured by the user.
 */
object AverageCalculator {

    /**
     * @return the arithmetic mean of [values], or null when the list is empty.
     */
    fun average(values: List<Float>): Double? {
        if (values.isEmpty()) return null
        return values.sumOf { it.toDouble() } / values.size
    }
}
