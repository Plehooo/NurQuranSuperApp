package com.adit.nurquran.presentation.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.lang.Math.toDegrees
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

@Composable
fun QiblaCompass(latitude: Double, longitude: Double) {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val rotationSensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) }
    var azimuth by remember { mutableFloatStateOf(0f) }
    val qiblaBearing = remember(latitude, longitude) { bearingToKaaba(latitude, longitude) }

    DisposableEffect(rotationSensor) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val rotation = FloatArray(9)
                val orientation = FloatArray(3)
                SensorManager.getRotationMatrixFromVector(rotation, event.values)
                SensorManager.getOrientation(rotation, orientation)
                azimuth = ((toDegrees(orientation[0].toDouble()).toFloat() % 360f) + 360f) % 360f
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (rotationSensor != null) sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sensorManager.unregisterListener(listener) }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Canvas(Modifier.size(270.dp)) {
            val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * 0.43f
            drawCircle(Color(0xFF38675C), radius, center, style = Stroke(width = 3.dp.toPx()))
            drawCircle(Color(0xFF173D36), radius * 0.83f, center, style = Stroke(width = 1.dp.toPx()))
            rotate(qiblaBearing - azimuth, pivot = center) {
                drawLine(Color(0xFFD5B56A), center, androidx.compose.ui.geometry.Offset(center.x, center.y - radius * 0.82f), strokeWidth = 7.dp.toPx())
                drawCircle(Color(0xFFD5B56A), radius = 10.dp.toPx(), center = androidx.compose.ui.geometry.Offset(center.x, center.y - radius * 0.82f))
            }
            drawCircle(Color(0xFFF6E9C8), radius = 5.dp.toPx(), center = center)
        }
        Text("Arah Ka'bah ${qiblaBearing.toInt()}° dari utara", color = Color(0xFFF6E9C8))
        Text("Orientasi perangkat: ${azimuth.toInt()}°", color = Color(0xFF9BD0B2))
        if (rotationSensor == null) Text("Sensor rotasi tidak tersedia pada perangkat ini.", color = Color(0xFFFFCF8A))
    }
}

private fun bearingToKaaba(latitude: Double, longitude: Double): Float {
    val lat1 = Math.toRadians(latitude)
    val lat2 = Math.toRadians(21.4225)
    val deltaLon = Math.toRadians(39.8262 - longitude)
    val y = sin(deltaLon)
    val x = cos(lat1) * tan(lat2) - sin(lat1) * cos(deltaLon)
    return ((toDegrees(atan2(y, x)) + 360.0) % 360.0).toFloat()
}
