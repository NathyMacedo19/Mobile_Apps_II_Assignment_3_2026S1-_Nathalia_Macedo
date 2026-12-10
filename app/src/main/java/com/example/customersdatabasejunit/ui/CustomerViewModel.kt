package com.example.customersdatabasejunit.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.customersdatabasejunit.data.firebase.FirebaseCustomerRepository
import com.example.customersdatabasejunit.data.room.CustomerDatabase
import com.example.customersdatabasejunit.model.Customer
import com.example.customersdatabasejunit.repository.CustomerRepository
import com.example.customersdatabasejunit.repository.DatabaseMode
import com.example.customersdatabasejunit.validation.CustomerValidator
import com.example.customersdatabasejunit.validation.ValidationResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel managing UI state, database operations, validation, and total balance calculations.
 */
class CustomerViewModel(application: Application) : AndroidViewModel(application) {

    private val database = CustomerDatabase.getDatabase(application)
    private val repository = CustomerRepository(
        customerDao = database.customerDao(),
        firebaseRepo = FirebaseCustomerRepository(application)
    )

    // Selected Database Mode: Default to ROOM, toggleable to FIREBASE
    private val _databaseMode = MutableStateFlow(DatabaseMode.ROOM)
    val databaseMode: StateFlow<DatabaseMode> = _databaseMode.asStateFlow()

    // Form inputs
    private val _nameInput = MutableStateFlow("")
    val nameInput: StateFlow<String> = _nameInput.asStateFlow()

    private val _locationInput = MutableStateFlow("")
    val locationInput: StateFlow<String> = _locationInput.asStateFlow()

    private val _balanceInput = MutableStateFlow("")
    val balanceInput: StateFlow<String> = _balanceInput.asStateFlow()

    // Validation error state
    private val _balanceError = MutableStateFlow<String?>(null)
    val balanceError: StateFlow<String?> = _balanceError.asStateFlow()

    private val _nameError = MutableStateFlow<String?>(null)
    val nameError: StateFlow<String?> = _nameError.asStateFlow()

    private val _locationError = MutableStateFlow<String?>(null)
    val locationError: StateFlow<String?> = _locationError.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    // Total Customer Balance state
    private val _totalBalanceResult = MutableStateFlow<Double?>(null)
    val totalBalanceResult: StateFlow<Double?> = _totalBalanceResult.asStateFlow()

    // Observe customer list dynamically based on active DatabaseMode
    @OptIn(ExperimentalCoroutinesApi::class)
    val customerList: StateFlow<List<Customer>> = _databaseMode.flatMapLatest { mode ->
        repository.getCustomers(mode)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        // Populate initial data ONLY if database is currently empty
        viewModelScope.launch {
            repository.populateInitialDataIfEmpty(DatabaseMode.ROOM)
            repository.populateInitialDataIfEmpty(DatabaseMode.FIREBASE)
        }
    }

    fun setDatabaseMode(mode: DatabaseMode) {
        _databaseMode.value = mode
        _totalBalanceResult.value = null // Reset total calculation display on mode switch
        _statusMessage.value = "Switched to ${if (mode == DatabaseMode.FIREBASE) "Firebase Database" else "Room Database"}"
    }

    fun onNameChange(value: String) {
        _nameInput.value = value
        if (value.isNotBlank()) _nameError.value = null
    }

    fun onLocationChange(value: String) {
        _locationInput.value = value
        if (value.isNotBlank()) _locationError.value = null
    }

    fun onBalanceChange(value: String) {
        _balanceInput.value = value
        // Live validation check
        val result = CustomerValidator.validateBalance(value)
        if (result is ValidationResult.Invalid) {
            _balanceError.value = result.message
        } else {
            _balanceError.value = null
        }
    }

    /**
     * Requirement 2 & 3: Data Entry & Validation
     * Validates balance is numeric and positive before adding customer.
     */
    fun addCustomer() {
        val name = _nameInput.value.trim()
        val location = _locationInput.value.trim()
        val balanceStr = _balanceInput.value.trim()

        var hasError = false

        if (name.isBlank()) {
            _nameError.value = "Name cannot be empty"
            hasError = true
        }

        if (location.isBlank()) {
            _locationError.value = "Location cannot be empty"
            hasError = true
        }

        // Validate Balance: Must be Numeric and Positive
        val balanceValidation = CustomerValidator.validateBalance(balanceStr)
        val validBalance = when (balanceValidation) {
            is ValidationResult.Valid -> balanceValidation.value
            is ValidationResult.Invalid -> {
                _balanceError.value = balanceValidation.message
                hasError = true
                0.0
            }
        }

        if (hasError) return

        viewModelScope.launch {
            val currentList = customerList.value
            val nextId = (currentList.maxOfOrNull { it.id } ?: 0) + 1
            val newCustomer = Customer(
                id = nextId,
                name = name,
                location = location,
                balance = validBalance
            )

            repository.addCustomer(newCustomer, _databaseMode.value)

            // Reset inputs
            _nameInput.value = ""
            _locationInput.value = ""
            _balanceInput.value = ""
            _balanceError.value = null
            _statusMessage.value = "Customer '$name' added successfully (ID: $nextId)!"
        }
    }

    /**
     * Requirement 1: Populate database with initial required records
     */
    fun populateInitialData() {
        viewModelScope.launch {
            repository.populateInitialData(_databaseMode.value)
            _statusMessage.value = "Initial 4 customer records populated!"
        }
    }

    /**
     * Requirement 4: Produce total customer balance of all customers upon button click.
     */
    fun calculateTotalBalance() {
        val currentList = customerList.value
        val total = repository.calculateTotalBalance(currentList)
        _totalBalanceResult.value = total
        _statusMessage.value = "Total customer balance calculated!"
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
