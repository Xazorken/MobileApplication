package com.tokobangunan.buildcraft.domain.ar

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.tan

/**
 * Pelacak orientasi perangkat berbasis Sensor Fusion (Rotation Vector / Accelerometer)
 * untuk menghitung garis horizon fisik dan batas bidang Tembok vs Lantai secara real-time.
 */
class AROrientationTracker(
    context: Context,
    private val onOrientationChanged: (horizonYNorm: Float, rollDegrees: Float) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val rotationMatrix = FloatArray(9)

    // EMA smoothing state untuk mencegah jitter pada sensor
    private var smoothedHorizonY = 0.44f
    private var smoothedRollDeg = 0f
    private val alpha = 0.18f

    // Perkiraan Vertical Field-of-View kamera smartphone portrait (~58 derajat)
    private val halfVerticalFovRad = Math.toRadians(29.0)
    private val tanHalfFov = tan(halfVerticalFovRad).toFloat()

    @Volatile
    var latestHorizonYNorm: Float = 0.44f
        private set

    @Volatile
    var latestRollDegrees: Float = 0f
        private set

    fun start() {
        if (rotationSensor != null) {
            sensorManager.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_GAME)
        } else if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val rawPitchRad: Float
        val rawRollDeg: Float

        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                // Sumbu kamera belakang (-Z pada koordinat perangkat):
                // R[2], R[5], R[8] adalah komponen vektor dunia Z terhadap sumbu perangkat,
                // sedangkan baris ke-2 (R[6], R[7], R[8]) adalah vektor gravitasi dunia di koordinat perangkat.
                // Untuk kamera belakang yang mengarah ke -Z perangkat:
                // Komponen Z kamera pada sumbu vertikal dunia = -R[8]
                val camZWorldVertical = -rotationMatrix[8]
                rawPitchRad = asin(camZWorldVertical.coerceIn(-0.98f, 0.98f))

                // Kemiringan lateral (roll) pada mode portrait
                val rollRad = atan2(rotationMatrix[6].toDouble(), rotationMatrix[7].toDouble())
                rawRollDeg = Math.toDegrees(rollRad).toFloat().coerceIn(-25f, 25f)
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val ax = event.values[0]
                val ay = event.values[1]
                val az = event.values[2]
                val norm = kotlin.math.sqrt((ax * ax + ay * ay + az * az).toDouble()).toFloat().coerceAtLeast(0.01f)
                // Saat HP tegak melihat dinding: ay ~ +g, az ~ 0 -> pitch ~ 0
                // Saat HP menunduk ke lantai: az ~ +g -> pitch negatif
                rawPitchRad = asin((-az / norm).coerceIn(-0.98f, 0.98f))
                rawRollDeg = Math.toDegrees(atan2(ax.toDouble(), ay.toDouble())).toFloat().coerceIn(-25f, 25f)
            }
            else -> return
        }

        // Proyeksi garis horizon ke koordinat Y ternormalisasi layar (0.0 = atas, 1.0 = bawah)
        // Jika kamera menunduk (rawPitchRad < 0), horizon naik ke atas layar (Y < 0.5).
        // Jika kamera mendongak (rawPitchRad > 0), horizon turun ke bawah layar (Y > 0.5).
        val projectedOffset = (tan(rawPitchRad.toDouble()).toFloat() / tanHalfFov) * 0.5f
        val targetHorizonY = (0.5f + projectedOffset).coerceIn(0.10f, 0.90f)

        // Low-pass filter (EMA) untuk pergerakan halus 60fps
        smoothedHorizonY += alpha * (targetHorizonY - smoothedHorizonY)
        smoothedRollDeg += alpha * (-rawRollDeg - smoothedRollDeg)

        latestHorizonYNorm = smoothedHorizonY
        latestRollDegrees = smoothedRollDeg

        onOrientationChanged(smoothedHorizonY, smoothedRollDeg)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Tidak perlu aksi khusus
    }
}
