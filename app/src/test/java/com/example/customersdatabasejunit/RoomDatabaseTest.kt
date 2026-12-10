package com.example.customersdatabasejunit

import com.example.customersdatabasejunit.data.room.CustomerEntity
import com.example.customersdatabasejunit.model.Customer
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit test for Customer entity mapping and model conversions.
 */
class RoomDatabaseTest {

    @Test
    fun `CustomerEntity mapping converts to and from Customer correctly`() {
        val originalCustomer = Customer(
            id = 1,
            name = "ABC",
            location = "Dublin",
            balance = 100.00
        )

        val entity = CustomerEntity.fromCustomer(originalCustomer)

        assertEquals(1, entity.id)
        assertEquals("ABC", entity.name)
        assertEquals("Dublin", entity.location)
        assertEquals(100.00, entity.balance, 0.0001)

        val convertedCustomer = entity.toCustomer()

        assertEquals(originalCustomer, convertedCustomer)
    }
}
