package com.example.customersdatabasejunit.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.customersdatabasejunit.model.Customer

/**
 * Room Entity mapping the Customers table in SQLite.
 */
@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val location: String,
    val balance: Double
) {
    fun toCustomer(): Customer = Customer(
        id = id,
        name = name,
        location = location,
        balance = balance
    )

    companion object {
        fun fromCustomer(customer: Customer): CustomerEntity = CustomerEntity(
            id = customer.id,
            name = customer.name,
            location = customer.location,
            balance = customer.balance
        )
    }
}
