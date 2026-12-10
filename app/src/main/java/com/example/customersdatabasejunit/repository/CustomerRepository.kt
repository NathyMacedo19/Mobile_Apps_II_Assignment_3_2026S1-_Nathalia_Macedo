package com.example.customersdatabasejunit.repository

import com.example.customersdatabasejunit.calculator.CustomerCalculator
import com.example.customersdatabasejunit.data.firebase.FirebaseCustomerRepository
import com.example.customersdatabasejunit.data.room.CustomerDao
import com.example.customersdatabasejunit.data.room.CustomerEntity
import com.example.customersdatabasejunit.model.Customer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class DatabaseMode {
    FIREBASE,
    ROOM
}

/**
 * Repository interface defining operations on Customer data.
 */
interface ICustomerRepository {
    fun getCustomers(): Flow<List<Customer>>
    suspend fun addCustomer(customer: Customer)
    suspend fun populateInitialData()
    suspend fun clearAll()
}

/**
 * Unified repository managing both Room database and Firebase database.
 */
class CustomerRepository(
    private val customerDao: CustomerDao,
    private val firebaseRepo: FirebaseCustomerRepository
) {

    /**
     * Initial 4 records required by the problem statement:
     * 1 | ABC | Dublin   | 100.00
     * 2 | XYZ | Dublin   | 200.00
     * 3 | DEF | Cork     | 50.00
     * 4 | HIJ | Limerick | 500.00
     */
    val initialCustomers = listOf(
        Customer(1, "ABC", "Dublin", 100.00),
        Customer(2, "XYZ", "Dublin", 200.00),
        Customer(3, "DEF", "Cork", 50.00),
        Customer(4, "HIJ", "Limerick", 500.00)
    )

    fun getCustomers(mode: DatabaseMode): Flow<List<Customer>> {
        return when (mode) {
            DatabaseMode.ROOM -> {
                customerDao.getAllCustomersFlow().map { list ->
                    list.map { it.toCustomer() }
                }
            }
            DatabaseMode.FIREBASE -> {
                firebaseRepo.getCustomersFlow()
            }
        }
    }

    suspend fun addCustomer(customer: Customer, mode: DatabaseMode) {
        when (mode) {
            DatabaseMode.ROOM -> {
                customerDao.insertCustomer(CustomerEntity.fromCustomer(customer))
            }
            DatabaseMode.FIREBASE -> {
                firebaseRepo.insertCustomer(customer)
            }
        }
    }

    /**
     * Populates initial dataset ONLY if the table/node is currently empty.
     */
    suspend fun populateInitialDataIfEmpty(mode: DatabaseMode) {
        when (mode) {
            DatabaseMode.ROOM -> {
                val existing = customerDao.getAllCustomers()
                if (existing.isEmpty()) {
                    customerDao.insertAll(initialCustomers.map { CustomerEntity.fromCustomer(it) })
                }
            }
            DatabaseMode.FIREBASE -> {
                firebaseRepo.populateInitialDataIfEmpty(initialCustomers)
            }
        }
    }

    suspend fun populateInitialData(mode: DatabaseMode) {
        when (mode) {
            DatabaseMode.ROOM -> {
                customerDao.deleteAll()
                customerDao.insertAll(initialCustomers.map { CustomerEntity.fromCustomer(it) })
            }
            DatabaseMode.FIREBASE -> {
                firebaseRepo.populateInitialData(initialCustomers)
            }
        }
    }

    suspend fun clearAll(mode: DatabaseMode) {
        when (mode) {
            DatabaseMode.ROOM -> customerDao.deleteAll()
            DatabaseMode.FIREBASE -> firebaseRepo.clearAll()
        }
    }

    /**
     * Calculates the total customer balance using [CustomerCalculator].
     */
    fun calculateTotalBalance(customers: List<Customer>): Double {
        return CustomerCalculator.calculateTotalBalance(customers)
    }
}
