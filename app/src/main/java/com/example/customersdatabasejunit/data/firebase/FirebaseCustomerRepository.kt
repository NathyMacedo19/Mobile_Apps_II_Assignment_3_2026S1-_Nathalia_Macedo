package com.example.customersdatabasejunit.data.firebase

import android.content.Context
import android.util.Log
import com.example.customersdatabasejunit.model.Customer
import com.google.firebase.FirebaseApp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Repository implementation for Firebase Realtime Database.
 * Manages the "customers" node in Firebase.
 */
class FirebaseCustomerRepository(private val context: Context) {

    /**
     * Reference to the "customers" node. Firebase is configured by app/google-services.json
     * (read by the google-services Gradle plugin). Returns null if Firebase is not set up.
     */
    private val dbRef: DatabaseReference? by lazy {
        try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            FirebaseDatabase.getInstance().getReference("customers")
        } catch (e: Throwable) {
            Log.e("FirebaseRepo", "Firebase is not configured: ${e.message}")
            null
        }
    }

    // Local state mirror for fallback or immediate responsiveness
    private val localCache = mutableListOf<Customer>()

    /**
     * Observes real-time changes from Firebase "customers" table/node.
     */
    fun getCustomersFlow(): Flow<List<Customer>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val customerList = mutableListOf<Customer>()
                for (childSnapshot in snapshot.children) {
                    val customer = childSnapshot.getValue(Customer::class.java)
                    if (customer != null) {
                        customerList.add(customer)
                    }
                }
                localCache.clear()
                localCache.addAll(customerList)
                trySend(customerList.toList())
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w("FirebaseRepo", "Realtime DB cancelled: ${error.message}")
                trySend(localCache.toList())
            }
        }

        val ref = dbRef
        if (ref != null) {
            try {
                ref.addValueEventListener(listener)
            } catch (e: Throwable) {
                Log.e("FirebaseRepo", "Error adding listener to Firebase DB", e)
                trySend(localCache.toList())
            }
        } else {
            trySend(localCache.toList())
        }

        awaitClose {
            try {
                ref?.removeEventListener(listener)
            } catch (e: Throwable) {
                // Ignore cleanup errors
            }
        }
    }

    /**
     * Inserts or updates a customer in Firebase.
     */
    suspend fun insertCustomer(customer: Customer): Boolean {
        localCache.removeAll { it.id == customer.id }
        localCache.add(customer)

        val ref = dbRef ?: return false
        return try {
            val key = customer.id.toString()
            ref.child(key).setValue(customer)
                .addOnFailureListener { e -> Log.e("FirebaseRepo", "Firebase write failed", e) }
            true
        } catch (e: Throwable) {
            Log.e("FirebaseRepo", "Error inserting customer into Firebase", e)
            false
        }
    }

    /**
     * Populates initial customer records in Firebase only if the database is currently empty.
     */
    suspend fun populateInitialDataIfEmpty(customers: List<Customer>): Boolean {
        val ref = dbRef ?: run {
            if (localCache.isEmpty()) {
                localCache.addAll(customers)
            }
            return false
        }
        return try {
            val snapshot = ref.get().await()
            if (!snapshot.exists() || snapshot.childrenCount == 0L) {
                populateInitialData(customers)
            } else {
                true
            }
        } catch (e: Throwable) {
            Log.e("FirebaseRepo", "Error checking/populating initial data in Firebase", e)
            if (localCache.isEmpty()) {
                localCache.addAll(customers)
            }
            false
        }
    }

    /**
     * Populates initial customer records in Firebase.
     */
    suspend fun populateInitialData(customers: List<Customer>): Boolean {
        localCache.clear()
        localCache.addAll(customers)

        val ref = dbRef ?: return false
        return try {
            val updateMap = mutableMapOf<String, Any>()
            customers.forEach { customer ->
                updateMap[customer.id.toString()] = customer
            }
            ref.updateChildren(updateMap)
                .addOnFailureListener { e -> Log.e("FirebaseRepo", "Firebase write failed", e) }
            true
        } catch (e: Throwable) {
            Log.e("FirebaseRepo", "Error populating initial data in Firebase", e)
            false
        }
    }

    /**
     * Clears all customers in Firebase.
     */
    suspend fun clearAll(): Boolean {
        localCache.clear()
        val ref = dbRef ?: return false
        return try {
            ref.removeValue().await()
            true
        } catch (e: Throwable) {
            Log.e("FirebaseRepo", "Error clearing Firebase database", e)
            false
        }
    }

    /**
     * Calculates total customer balance.
     */
    fun getTotalBalance(): Double {
        return localCache.sumOf { it.balance }
    }
}
