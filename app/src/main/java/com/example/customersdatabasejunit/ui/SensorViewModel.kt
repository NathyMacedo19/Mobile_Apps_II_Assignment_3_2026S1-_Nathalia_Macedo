package com.example.customersdatabasejunit.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.customersdatabasejunit.calculator.AverageCalculator
import com.example.customersdatabasejunit.sensor.SensorReader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Section 2: reads real-time sensor values, captures them into a collection
 * when the user presses the button, and exposes the average of the captured values.
 */
class SensorViewModel(application: Application) : AndroidViewModel(application) {

    private val reader = SensorReader(application)

    val sensorName: String = reader.sensorName
    val unit: String = reader.unit
    val isSensorAvailable: Boolean = reader.isAvailable

    private val _currentValue = MutableStateFlow<Float?>(null)
    val currentValue: StateFlow<Float?> = _currentValue.asStateFlow()

    // Collection holding the values captured by the user
    private val _capturedValues = MutableStateFlow<List<Float>>(emptyList())
    val capturedValues: StateFlow<List<Float>> = _capturedValues.asStateFlow()

    private val _average = MutableStateFlow<Double?>(null)
    val average: StateFlow<Double?> = _average.asStateFlow()

    init {
        reader.start { value -> _currentValue.value = value }
    }

    /** Adds the current sensor value to the collection and recalculates the average. */
    fun captureValue() {
        val value = _currentValue.value ?: return
        val updated = _capturedValues.value + value
        _capturedValues.value = updated
        _average.value = AverageCalculator.average(updated)
    }

    fun clearValues() {
        _capturedValues.value = emptyList()
        _average.value = null
    }

    override fun onCleared() {
        reader.stop()
        super.onCleared()
    }
}
