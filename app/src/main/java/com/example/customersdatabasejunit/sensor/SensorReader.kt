package com.example.customersdatabasejunit.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

/**
 * Reads real-time values from the device's light sensor (lux).
 * If the device has no light sensor, it uses the accelerometer instead
 * and reports the magnitude of the acceleration (m/s²).
 */
class SensorReader(context: Context) {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val sensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    val isAvailable: Boolean get() = sensor != null

    val sensorName: String
        get() = when (sensor?.type) {
            Sensor.TYPE_LIGHT -> "Light sensor"
            Sensor.TYPE_ACCELEROMETER -> "Accelerometer"
            else -> "No sensor available"
        }

    val unit: String
        get() = when (sensor?.type) {
            Sensor.TYPE_LIGHT -> "lx"
            Sensor.TYPE_ACCELEROMETER -> "m/s²"
            else -> ""
        }

    private var listener: SensorEventListener? = null

    /** Starts listening; [onValue] is called every time the sensor reports a new value. */
    fun start(onValue: (Float) -> Unit) {
        val s = sensor ?: return
        stop()
        val l = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val value = if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    val (x, y, z) = Triple(event.values[0], event.values[1], event.values[2])
                    sqrt(x * x + y * y + z * z)
                } else {
                    event.values[0]
                }
                onValue(value)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        sensorManager.registerListener(l, s, SensorManager.SENSOR_DELAY_UI)
        listener = l
    }

    fun stop() {
        listener?.let { sensorManager.unregisterListener(it) }
        listener = null
    }
}
