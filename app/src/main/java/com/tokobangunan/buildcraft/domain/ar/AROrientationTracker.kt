package com.tokobangunan.buildcraft.domain.ar

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.tan

/**
 * Pelacak orientasi perangkat 3-DOF berbasis Sensor Fusion
 * (Game Rotation Vector / Rotation Vector / Accelerometer) untuk menghitung:
 * - Garis horizon fisik (pitch)
 * - Kemiringan lateral (roll)
 * - Rotasi arah hadap kamera (yaw relatif)
 * sehingga titik penggaris AR dan furnitur 3D tetap menempel di dunia nyata saat HP digerakkan.
 */
class AROrientationTracker(
    context: Context,
    private val onOrientationChanged: (horizonYNorm: Float, rollDegrees: Float, yawRad: Float, pitchRad: Float) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val gameRotationSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
    private val rotationSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val rotationMatrix = FloatArray(9)

    // EMA smoothing state untuk mencegah jitter pada sensor
    private var smoothedHorizonY = 0.44f
    private var smoothedRollDeg = 0f
    private var smoothedPitchRad = -0.15f
    private var smoothedYawRad = 0f
    private var baseYawRad: Float? = null
    private val alpha = 0.22f

    // Perkiraan Vertical Field-of-View kamera smartphone portrait (~58 derajat)
    private val halfVerticalFovRad = Math.toRadians(29.0)
    private val tanHalfFov = tan(halfVerticalFovRad).toFloat()

    @Volatile
    var latestHorizonYNorm: Float = 0.44f
        private set

    @Volatile
    var latestRollDegrees: Float = 0f
        private set

    @Volatile
    var latestYawRad: Float = 0f
        private set

    @Volatile
    var latestPitchRad: Float = -0.15f
        private set

    fun start() {
        val activeRotationSensor = gameRotationSensor ?: rotationSensor
        if (activeRotationSensor != null) {
            sensorManager.registerListener(this, activeRotationSensor, SensorManager.SENSOR_DELAY_GAME)
        } else if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    fun resetYawOrigin() {
        baseYawRad = null
        smoothedYawRad = 0f
        latestYawRad = 0f
    }

    override fun onSensorChanged(event: SensorEvent) {
        val rawPitchRad: Float
        val rawRollDeg: Float
        val rawRelYawRad: Float?

        when (event.sensor.type) {
            Sensor.TYPE_GAME_ROTATION_VECTOR,
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                // Sumbu kamera belakang (-Z perangkat) dalam koordinat dunia:
                // fwdWorld = (-R[2], -R[5], -R[8])
                val camXWorld = -rotationMatrix[2]
                val camYWorld = -rotationMatrix[5]
                val camZWorldVertical = -rotationMatrix[8]

                rawPitchRad = asin(camZWorldVertical.coerceIn(-0.98f, 0.98f))
                val rollRad = atan2(rotationMatrix[6].toDouble(), rotationMatrix[7].toDouble())
                rawRollDeg = Math.toDegrees(rollRad).toFloat().coerceIn(-25f, 25f)

                val rawHeading = atan2(camXWorld.toDouble(), camYWorld.toDouble()).toFloat()
                if (baseYawRad == null) {
                    baseYawRad = rawHeading
                }
                rawRelYawRad = wrapAngleRad(rawHeading - (baseYawRad ?: rawHeading))
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val ax = event.values[0]
                val ay = event.values[1]
                val az = event.values[2]
                val norm = kotlin.math.sqrt((ax * ax + ay * ay + az * az).toDouble()).toFloat().coerceAtLeast(0.01f)
                rawPitchRad = asin((-az / norm).coerceIn(-0.98f, 0.98f))
                rawRollDeg = Math.toDegrees(atan2(ax.toDouble(), ay.toDouble())).toFloat().coerceIn(-25f, 25f)
                rawRelYawRad = null
            }
            else -> return
        }

        val projectedOffset = (tan(rawPitchRad.toDouble()).toFloat() / tanHalfFov) * 0.5f
        val targetHorizonY = (0.5f + projectedOffset).coerceIn(0.10f, 0.90f)

        smoothedHorizonY += alpha * (targetHorizonY - smoothedHorizonY)
        smoothedRollDeg += alpha * (-rawRollDeg - smoothedRollDeg)
        smoothedPitchRad += alpha * (rawPitchRad - smoothedPitchRad)

        if (rawRelYawRad != null) {
            val yawDelta = wrapAngleRad(rawRelYawRad - smoothedYawRad)
            smoothedYawRad = wrapAngleRad(smoothedYawRad + alpha * yawDelta)
        }

        latestHorizonYNorm = smoothedHorizonY
        latestRollDegrees = smoothedRollDeg
        latestPitchRad = smoothedPitchRad
        latestYawRad = smoothedYawRad

        onOrientationChanged(smoothedHorizonY, smoothedRollDeg, smoothedYawRad, smoothedPitchRad)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun wrapAngleRad(angle: Float): Float {
        var a = angle
        while (a > PI.toFloat()) a -= (2f * PI.toFloat())
        while (a < -PI.toFloat()) a += (2f * PI.toFloat())
        return a
    }
}
