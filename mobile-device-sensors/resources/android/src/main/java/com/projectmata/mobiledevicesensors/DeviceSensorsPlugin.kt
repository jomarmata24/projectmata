package com.projectmata.mobiledevicesensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.fragment.app.FragmentActivity
import com.nativephp.mobile.bridge.BridgeFunction
import com.nativephp.mobile.bridge.BridgeResponse
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.math.sqrt

object DeviceSensorsPlugin {

    class RequestMotionPermission(private val activity: FragmentActivity) : BridgeFunction {
        override fun execute(parameters: Map<String, Any>): Map<String, Any> {
            return BridgeResponse.success(
                mapOf<String, Any>(
                    "granted" to true,
                    "message" to "Android motion sensors do not require a runtime permission."
                )
            )
        }
    }

    class IsProximityAvailable(private val activity: FragmentActivity) : BridgeFunction {
        override fun execute(parameters: Map<String, Any>): Map<String, Any> {
            val sensorManager = activity.getSystemService(Context.SENSOR_SERVICE) as SensorManager
            val proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)

            return BridgeResponse.success(
                mapOf<String, Any>(
                    "success" to true,
                    "available" to (proximitySensor != null),
                    "message" to if (proximitySensor != null) "Proximity sensor available" else "Proximity sensor unavailable"
                )
            )
        }
    }

    class GetSnapshot(private val activity: FragmentActivity) : BridgeFunction {
        override fun execute(parameters: Map<String, Any>): Map<String, Any> {
            val sensorManager = activity.getSystemService(Context.SENSOR_SERVICE) as SensorManager
            val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            val gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
            val proximity = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)

            val latch = CountDownLatch(1)
            var accelerationMagnitude = 0.0
            var gyroscopeMagnitude = 0.0
            var proximityDistance: Double? = null
            var proximityNear = false

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    when (event.sensor.type) {
                        Sensor.TYPE_ACCELEROMETER -> {
                            val x = event.values.getOrNull(0)?.toDouble() ?: 0.0
                            val y = event.values.getOrNull(1)?.toDouble() ?: 0.0
                            val z = event.values.getOrNull(2)?.toDouble() ?: 0.0
                            accelerationMagnitude = sqrt((x * x) + (y * y) + (z * z))
                        }

                        Sensor.TYPE_GYROSCOPE -> {
                            val x = event.values.getOrNull(0)?.toDouble() ?: 0.0
                            val y = event.values.getOrNull(1)?.toDouble() ?: 0.0
                            val z = event.values.getOrNull(2)?.toDouble() ?: 0.0
                            gyroscopeMagnitude = sqrt((x * x) + (y * y) + (z * z))
                        }

                        Sensor.TYPE_PROXIMITY -> {
                            proximityDistance = event.values.getOrNull(0)?.toDouble()
                            val maxRange = event.sensor.maximumRange.toDouble()
                            proximityNear = (proximityDistance ?: maxRange) < maxRange
                        }
                    }

                    latch.countDown()
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                    //
                }
            }

            accelerometer?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL) }
            gyroscope?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL) }
            proximity?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL) }

            latch.await(350, TimeUnit.MILLISECONDS)
            sensorManager.unregisterListener(listener)

            val moving = accelerationMagnitude > 10.8 || gyroscopeMagnitude > 0.12

            return BridgeResponse.success(
                mapOf<String, Any>(
                    "success" to true,
                    "moving" to moving,
                    "accelerometer_magnitude" to accelerationMagnitude,
                    "gyroscope_magnitude" to gyroscopeMagnitude,
                    "proximity_available" to (proximity != null),
                    "proximity_distance" to (proximityDistance ?: -1.0),
                    "proximity_near" to proximityNear,
                    "timestamp" to System.currentTimeMillis()
                )
            )
        }
    }
}
