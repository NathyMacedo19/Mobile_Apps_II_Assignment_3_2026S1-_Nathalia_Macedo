package com.example.customersdatabasejunit.model

/**
 * Customer data model representing the Customers table record.
 *
 * Fields:
 * - [id]: Unique identifier for the customer
 * - [name]: Customer name
 * - [location]: Customer location/city
 * - [balance]: Customer balance amount
 */
data class Customer(
    val id: Int = 0,
    val name: String = "",
    val location: String = "",
    val balance: Double = 0.0
)
